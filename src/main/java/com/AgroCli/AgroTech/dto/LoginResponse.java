package com.AgroCli.AgroTech.dto;

public class LoginResponse {
    private String token;
    private String message;
    private String role;
    private Long userId;

    public LoginResponse() {}
    public LoginResponse(String token, String role, Long userId, String message) {
        this.token = token;
        this.role = role;
        this.userId = userId;
        this.message = message;
    }
    public LoginResponse(String token, String message) {
        this.token = token;
        this.message = message;
    }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}