package com.AgroCli.AgroTech.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.AgroCli.AgroTech.dto.chatRequest;
import com.AgroCli.AgroTech.dto.chatResponse;

@Service
public class ChatbotService {

    @Autowired
    private WebClient pythonServiceClient;

    // A helper record for the Python API's expected JSON
    private record PythonChatRequest(String prompt) {}
    private record PythonChatResponse(String response) {}

    public chatResponse getChatbotReply(chatRequest request) {
        
        // 1. Build the prompt for Gemini
        // You know about AgroCli, so you can add context here!
        String finalPrompt = "You are AgroCli, a friendly agricultural assistant. " +
                             "A farmer asked: '" + request.getMessage() + "'";

        // 2. Create the request for the Python service
        PythonChatRequest pythonRequest = new PythonChatRequest(finalPrompt);

        try {
            // 3. Call the Python API and get a response
            // We use .block() to wait for the response, making it simple
            // for a standard Spring MVC (non-reactive) controller.
            PythonChatResponse pythonResponse = pythonServiceClient
                    .post()
                    .uri("/api/chatbot/ask") // This is the endpoint from your main.py
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(pythonRequest)
                    .retrieve()
                    .bodyToMono(PythonChatResponse.class)
                    .block(); // Waits for the call to complete

            if (pythonResponse != null && pythonResponse.response() != null) {
                return new chatResponse(pythonResponse.response());
            } else {
                return new chatResponse("Sorry, the AI service returned an empty response.");
            }

        } catch (Exception e) {
            // Handle errors (e.g., Python service is down)
            return new chatResponse("Sorry, I'm unable to connect to the AI service right now.");
        }
    }
}
