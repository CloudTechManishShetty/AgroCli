package com.AgroCli.AgroTech.dto;

public class chatResponse {

    private String reply;

    public chatResponse(String reply) {
        this.reply = reply;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
