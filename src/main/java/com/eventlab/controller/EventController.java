package com.eventlab.controller;

import com.eventlab.exception.EventException;
import com.eventlab.model.event.Event;
import com.eventlab.service.EventService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Date;
import java.time.LocalDate;

public class EventController {

    // Event fields
    @FXML private TextField title;
    @FXML private TextField artist;
    @FXML private DatePicker eventDate;
    @FXML private TextField time;
    @FXML private TextField address;
    @FXML private TextField city;
    @FXML private TextField type;

    @FXML private TextArea description;
    @FXML private Label EventErrorLabel;
    @FXML private Button createEventButton;

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @FXML
    public void initialize() {
        // Associer l’action du bouton
        createEventButton.setOnAction(event -> handleCreateEvent());
    }

    private void handleCreateEvent() {
        try {


            // retreive the date of  DatePicker
            LocalDate localDate = eventDate.getValue();
            if (localDate == null) {
                EventErrorLabel.setText("La date de l'événement est obligatoire.");
                return;
            }

            Date sqlDate = Date.valueOf(localDate);

            // Appeler le service
            Event newEvent = eventService.createEvent(
                    title.getText(),
                    artist.getText(),
                    sqlDate,
                    time.getText(),
                    address.getText(),
                    city.getText(),
                    description.getText(),
                    type.getText()
            );

            // Message succès
            EventErrorLabel.setText("Événement créé avec succès : " + newEvent.getTitle());

            // Optionnel : vider les champs après création
            clearFields();

        } catch (EventException e) {
            EventErrorLabel.setText("Erreur création : " + e.getMessage());
        }
    }

    private void clearFields() {
        title.clear();
        artist.clear();
        eventDate.setValue(null);
        time.clear();
        address.clear();
        city.clear();
        type.clear();
        description.clear();
    }
}
