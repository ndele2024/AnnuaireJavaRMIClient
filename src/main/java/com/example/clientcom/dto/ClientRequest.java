package com.example.clientcom.dto;

public class ClientRequest {
    public String type; // "GET", "POST", "PUT", "DELETE"
    public String data; // JSON stringifié (ton protocole)

    public ClientRequest(String type, String data) {
        this.type = type;
        this.data = data;
    }

    public ClientRequest(){}

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
