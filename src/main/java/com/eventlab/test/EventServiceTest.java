package com.eventlab.test; // ou com.eventlab.service si tu testes EventService

import com.eventlab.exception.EventException;
import com.eventlab.model.event.Event;
import com.eventlab.service.EventService;
import org.junit.Test;


import java.sql.Date;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


public class EventServiceTest {

    @Test
    public void testCreateEvent() throws EventException {
        EventService service = new EventService();
        LocalDate date = LocalDate.of(2025, 11, 17);
        Event event = service.createEvent(
                "Titre Test",
                "Artiste Test",
                Date.valueOf(date),
                "20:00",
                "123 Rue Test",
                "Paris",
                "Description test",
                "Concert"
        );

        assertNotNull(event);
        assertEquals("Titre Test", event.getTitle());
    }
}
