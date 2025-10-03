package com.example.clientcom.dto;

public class ClientResponse {
    private String status; // "OK" ou "ERROR"
    private String data;   // payload JSON ou message

    public String getStatus() { return status; }
    public String getData() { return data; }
}
