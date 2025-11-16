package com.eventlab.handler;

import com.eventlab.dao.UserDAO;
import com.eventlab.dto.AuthResponse;
import com.eventlab.dto.RegisterRequest;
import com.eventlab.model.User;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class RegisterHandler implements HttpHandler {

    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        // Handle OPTIONS (preflight)
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }

        // Handle POST
        if ("POST".equals(exchange.getRequestMethod())) {
            try {
                // Read request body
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                // Parse JSON
                RegisterRequest request = gson.fromJson(body, RegisterRequest.class);

                // Register user
                User user = userDAO.register(
                        request.getUsername(),
                        request.getEmail(),
                        request.getPassword(),
                        request.getAccountType()
                );

                // Create response
                AuthResponse response = new AuthResponse(
                        "User registered successfully",
                        user.getUserId(),
                        user.getAccountType()
                );

                String jsonResponse = gson.toJson(response);

                // Send response
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);

                OutputStream os = exchange.getResponseBody();
                os.write(jsonResponse.getBytes());
                os.close();

            } catch (Exception e) {
                String errorResponse = "{\"error\": \"" + e.getMessage() + "\"}";
                exchange.sendResponseHeaders(400, errorResponse.getBytes().length);

                OutputStream os = exchange.getResponseBody();
                os.write(errorResponse.getBytes());
                os.close();
            }
        } else {
            exchange.sendResponseHeaders(405, -1); // Method not allowed
        }
    }
}