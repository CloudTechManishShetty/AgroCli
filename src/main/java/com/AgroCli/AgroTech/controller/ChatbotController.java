package com.AgroCli.AgroTech.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AgroCli.AgroTech.dto.chatRequest;
import com.AgroCli.AgroTech.dto.chatResponse;
import com.AgroCli.AgroTech.service.ChatbotService;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "https://agrotech-y6s1.onrender.com")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    @PostMapping("/ask")
    public ResponseEntity<chatResponse> ask(@RequestBody chatRequest request) {
        chatResponse response = chatbotService.getChatbotReply(request);
        return ResponseEntity.ok(response);
    }
}
