package com.example.clientcom.model;

public class ClientResponse {
    public ResponseType type; // "OK" ou "ERROR"
    public String data;   // payload JSON ou message

    public ClientResponse() {
    }

    public ClientResponse(ResponseType type, String data) {
        this.type = type;
        this.data = data;
    }

    public ResponseType getType() { return type; }
    public String getData() { return data; }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public void setData(String data) {
        this.data = data;
    }


}
