package com.example.clientcom.dto;

public class ClientResponse {
    public String type; // "OK" ou "ERROR"
    public String data;   // payload JSON ou message

    public ClientResponse() {
    }

    public ClientResponse(String type, String data) {
        this.type = type;
        this.data = data;
    }

    public String getType() { return type; }
    public String getData() { return data; }

    public void setType(String type) {
        this.type = type;
    }

    public void setData(String data) {
        this.data = data;
    }


}
