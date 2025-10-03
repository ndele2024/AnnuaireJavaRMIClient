package com.example.clientcom.dto;

public class ClientRequest {
    private String type; // "GET", "POST", "PUT", "DELETE"
    private String data; // JSON stringifié (ton protocole)

    public ClientRequest(String type, String data) {
        this.type = type;
        this.data = data;
    }
}
