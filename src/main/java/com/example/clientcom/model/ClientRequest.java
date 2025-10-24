package com.example.clientcom.model;

public class ClientRequest {
    public RequestType type; // "GET", "POST", "PUT", "DELETE"
    public String data; // JSON stringifié (ton protocole)

    public ClientRequest(RequestType type, String data) {
        this.type = type;
        this.data = data;
    }

    public ClientRequest(){}

    public RequestType getType() {
        return type;
    }

    public void setType(RequestType type) {
        this.type = type;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
