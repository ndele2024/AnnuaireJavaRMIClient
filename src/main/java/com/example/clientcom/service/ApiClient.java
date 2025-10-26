package com.example.clientcom.service;

import com.example.clientcom.model.Membre;
import com.example.clientcom.model.ClientRequest;
import com.example.clientcom.model.ClientResponse;
import com.example.clientcom.model.RequestType;
import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ApiClient {

    //singleton unique et partagé pa tous les controleur
    private static ApiClient instance;
    private static boolean isConnect = false;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final Gson gson = new Gson();

    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    public static boolean getIsConnect() {
        return isConnect;
    }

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
        isConnect = true;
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
        isConnect = false;
    }

    public ClientRequest getFind(String q) {
        Map<String,Object> data = Map.of("op","FIND","q", q);
        return make(RequestType.GET, data);
    }

    public ClientRequest getCat(String categorieLower) {
        Map<String,Object> data = Map.of("op","CAT","categorie", categorieLower);
        return make(RequestType.GET, data);
    }

    public ClientRequest getDomain(String q) {
        Map<String,Object> data = Map.of("op","DOMAIN","q", q);
        return make(RequestType.GET, data);
    }

    public ClientRequest getRedList() {
        Map<String,Object> data = Map.of("op","REDLIST","q", "Red");
        return make(RequestType.GET, data);
    }

    public ClientRequest postAuth(String pwd) {
        Map<String,Object> data = Map.of("op","AUTH","password", pwd);
        return make(RequestType.POST, data);
    }

    public ClientRequest postQuit() {
        Map<String,Object> data = Map.of("op","QUIT");
        return make(RequestType.DISCONNECT, data);
    }

    public ClientRequest postAdd(Membre m) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("op","ADD");
        data.put("prenom", m.prenomProperty().get());
        data.put("nom", m.nomProperty().get());
        data.put("categorie", m.categorieProperty().get().toUpperCase(Locale.ROOT)); // ex: PROFESSEUR / ETUDIANT / AUXILLIAIRE
        data.put("email", m.emailProperty().get());
        data.put("matricule", m.matriculeProperty().get());
        data.put("phone", m.phoneProperty().get());
        data.put("domaine", m.domaineProperty().get());
        return make(RequestType.POST, data);
    }

    public ClientRequest putUpdate(Membre m) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("op","UPDATE");
        data.put("id", m.idProperty().get());
        data.put("prenom", m.prenomProperty().get());
        data.put("nom", m.nomProperty().get());
        data.put("categorie", m.categorieProperty().get());
        data.put("email", m.emailProperty().get());
        data.put("phone", m.phoneProperty().get());
        data.put("domaine", m.domaineProperty().get());
        return make(RequestType.PUT, data);
    }

    public ClientRequest delDelete(String id) {
        Map<String,Object> data = Map.of("op","DELETE","id", id);
        return make(RequestType.DELETE, data);
    }

    public ClientRequest delRedRemove(String id) {
        Map<String,Object> data = Map.of("op","RED_REMOVE","id", id);
        return make(RequestType.DELETE, data);
    }

    public ClientRequest postRedAdd(String id) {
        Map<String,Object> data = Map.of("op","RED_ADD","id", id);
        return make(RequestType.POST, data);
    }

    public ClientRequest make(RequestType type, Map<String, Object> dataMap) {
        ClientRequest r = new ClientRequest();
        r.setType(type);
        r.setData(gson.toJson(dataMap)); // le serveur s'attend à un JSON encodé dans 'data'
        return r;
    }
}
