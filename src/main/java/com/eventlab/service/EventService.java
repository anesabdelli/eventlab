package com.eventlab.service;

import com.eventlab.dao.EventDAO;
import com.eventlab.exception.AuthenticationException;
import com.eventlab.exception.EventException;
import com.eventlab.model.event.Event;
import com.eventlab.util.SessionManager;
import com.mysql.cj.protocol.x.XMessage;

import java.sql.Date;
import java.sql.SQLException;

public class EventService {

    private final EventDAO eventDAO;

    public EventService() {
        this.eventDAO = new EventDAO();
    }

    /**
     * Creates a new event and saves it to the database.
     * Validates the input data before saving.
     */
    public Event createEvent(String title,
                             String artist,
                             Date eventDate,
                             String timeStr,
                             String address,
                             String city,
                             String description,
                             String type) throws EventException {



        if (title == null || title.isBlank()) {
            throw new EventException("Title is required");
        }

        if (artist == null || artist.isBlank()) {
            throw new EventException("artist is required");
        }

        if (eventDate == null) {
            throw new EventException("date is required");
        }

        if (timeStr == null || timeStr.isBlank()) {
            throw new EventException("Hour is required");
        }

        if (address == null || address.isBlank()) {
            throw new EventException("adress is required");
        }

        if (city == null || city.isBlank()) {
            throw new EventException("city is required");
        }

        SessionManager session = SessionManager.getInstance();

        // verify connected user
        if (!session.isLoggedIn()){
            System.out.println("user not connected");
            return null;
        }

        // wait for session interface
        System.out.println(session);

        //  geocode call api

        double latitude = 48.8566;
        double longitude = 2.3522;


        //  organizer (mock)
        int organizerId = 1;


        //  save db
        try {
            Event event = eventDAO.createEvent(
                    title,
                    artist,
                    eventDate,
                    timeStr,
                    address,
                    city,
                    latitude,
                    longitude,
                    description,
                    type,
                    organizerId
            );

            System.out.println("Event created successfully: " + title);
            return event;

        } catch (SQLException e) {
            System.err.println("SQLException: " + e.getMessage());
        }
        return null;
    }
}
