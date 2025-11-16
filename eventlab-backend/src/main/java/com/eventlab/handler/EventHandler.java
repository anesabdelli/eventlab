package com.eventlab.handler;

import com.eventlab.dao.EventDAO;
import com.eventlab.dto.EventRequest;
import com.eventlab.dto.EventResponse;
import com.eventlab.model.Event;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class EventHandler implements HttpHandler {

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
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                // Parse JSON into EventRequest
                EventRequest eventRequest = gson.fromJson(body, EventRequest.class);

                // Create Event using DAO
                Event createdEvent = EventDAO.createEvent(
                        eventRequest.getTitle(),
                        eventRequest.getArtist(),
                        eventRequest.getEvent_date(),
                        eventRequest.getTime(),
                        eventRequest.getAddress(),
                        eventRequest.getCity(),
                        eventRequest.getLatitude(),
                        eventRequest.getLongitude(),
                        eventRequest.getDescription(),
                        eventRequest.getType(),
                        eventRequest.getUser_id()
                );

                if (createdEvent == null) {
                    throw new RuntimeException("Failed to create event in database.");
                }

                // Create response including eventTime
                EventResponse response = new EventResponse(
                        "Event created successfully",
                        createdEvent.getTitle(),
                        createdEvent.getDescription(),
                        createdEvent.getAddress(),
                        createdEvent.getEvent_date()
                );

                // Optional: add eventTime if tu modifies EventResponse pour inclure String eventTime
                // response.setEventTime(createdEvent.getTime());

                String jsonResponse = gson.toJson(response);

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
