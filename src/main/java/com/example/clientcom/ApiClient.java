package com.example.clientcom;

import com.google.gson.Gson;
import com.example.clientcom.dto.ClientRequest;
import com.example.clientcom.dto.ClientResponse;

import java.io.*;
import java.net.Socket;

public class ApiClient {
    private static ApiClient instance;

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Gson gson = new Gson();

    private ApiClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

        // Lis la réponse de bienvenue envoyée par ton serveur
        String welcome = in.readLine();
        System.out.println("WELCOME: " + welcome);
    }

    public static synchronized ApiClient connect(String hostAndPort) throws IOException {
        if (instance != null) return instance;

        String host = "localhost";
        int port = 5000;
        if (hostAndPort != null && hostAndPort.contains(":")) {
            String[] parts = hostAndPort.split(":");
            host = parts[0].trim();
            port = Integer.parseInt(parts[1].trim());
        } else if (hostAndPort != null && !hostAndPort.isBlank()) {
            host = hostAndPort.trim();
        }
        instance = new ApiClient(host, port);
        return instance;
    }

    public static ApiClient get() {
        if (instance == null) throw new IllegalStateException("ApiClient non connecté");
        return instance;
    }

    /** Envoi synchrone (protégé) */
    public synchronized ClientResponse send(ClientRequest req) throws IOException {
        out.println(gson.toJson(req));
        String line = in.readLine();
        return gson.fromJson(line, ClientResponse.class);
    }

    public void close() throws IOException {
        socket.close();
        instance = null;
    }
}
