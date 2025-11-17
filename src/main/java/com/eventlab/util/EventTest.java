package com.eventlab.util;

import com.eventlab.exception.EventException;
import com.eventlab.model.event.Event;
import com.eventlab.service.EventService;

import java.sql.Date;
import java.time.LocalDate;

public class EventTest {
    public static void main(String... args) {
        EventService service = new EventService();

        try {
            Event event = service.createEvent(
                    "tile event",
                    "Artiste Test",
                    Date.valueOf(LocalDate.now()),
                    "20:00",
                    "123 Rue Test",
                    "Paris",
                    "Description test",
                    "Concert"
            );

            System.out.println("Événement créé : " + event.getTitle());
        } catch (EventException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
