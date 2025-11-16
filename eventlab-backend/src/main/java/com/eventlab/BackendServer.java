package com.eventlab;

import com.eventlab.handler.LoginHandler;
import com.eventlab.handler.RegisterHandler;
import com.eventlab.handler.EventHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class BackendServer {

    public static void main(String[] args) throws IOException {
        // Créer le serveur HTTP sur le port 8088
        HttpServer server = HttpServer.create(new InetSocketAddress(8088), 0);

        // Enregistrer les routes
        server.createContext("/api/auth/register", new RegisterHandler());
        server.createContext("/api/auth/login", new LoginHandler());
        server.createContext("/api/events", new  EventHandler());

        // Démarrer le serveur
        server.setExecutor(null); // Utilise le thread par défaut
        server.start();

        System.out.println("Serveur démarré sur http://localhost:8088");
    }
}
