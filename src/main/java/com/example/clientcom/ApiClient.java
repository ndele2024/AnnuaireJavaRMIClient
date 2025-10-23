package com.example.clientcom;

import com.example.clientcom.dto.ClientRequest;
import com.example.clientcom.dto.ClientResponse;
import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;

public class ApiClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final Gson gson = new Gson();

    public void connect(String hostAndPort) throws IOException {
        String host = null;
        int port = 0;
        if (hostAndPort != null && hostAndPort.contains(":")) {
            String[] parts = hostAndPort.split(":");
            host = parts[0].trim();
            port = Integer.parseInt(parts[1].trim());
        } else if (hostAndPort != null && !hostAndPort.isBlank()) {
            host = hostAndPort.trim();
        }
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        // Lis la réponse de bienvenue envoyée par ton serveur
        String welcome = in.readLine();
        System.out.println("WELCOME: " + welcome);
    }

    /** Envoi synchrone (protégé) */
    public synchronized ClientResponse send(ClientRequest req) throws IOException {
        System.out.println("convesion en JSON de la requete "+req.getType() + " ; "+ req.getData());
        String reqString = gson.toJson(req);
        System.out.println("requete : " + reqString);
        out.println(reqString);
        String line = in.readLine();
        System.out.println("reponse : "+ line);
        return gson.fromJson(line, ClientResponse.class);

    }


    public void close() throws IOException {
        socket.close();
    }
}
