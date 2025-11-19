package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import com.eventlab.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.event.ActionEvent;


import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller for managing organizer's events
 */
public class ManageEventsController {

    @FXML private TableView<Event> eventsTable;
    @FXML private TableColumn<Event, Long> idColumn;
    @FXML private TableColumn<Event, String> titleColumn;
    @FXML private TableColumn<Event, String> artistColumn;
    @FXML private TableColumn<Event, LocalDate> dateColumn;
    @FXML private TableColumn<Event, String> cityColumn;
    @FXML private TableColumn<Event, String> typeColumn;

    @FXML private Button viewCategoriesButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button refreshButton;
    @FXML private Label statusLabel;
    @FXML private TextField searchField;

    private final EventService eventService;
    private final SessionManager sessionManager;
    private ObservableList<Event> eventsList;

    public ManageEventsController() {
        this.eventService = new EventService();
        this.sessionManager = SessionManager.getInstance();
        this.eventsList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        System.out.println("🎯 ManageEventsController initialized");

        setupTableColumns();
        loadEvents();

        // Disable buttons until selection
        viewCategoriesButton.setDisable(true);
        editButton.setDisable(true);
        deleteButton.setDisable(true);

        // Enable buttons on selection
        eventsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    boolean hasSelection = newSelection != null;
                    viewCategoriesButton.setDisable(!hasSelection);
                    editButton.setDisable(!hasSelection);
                    deleteButton.setDisable(!hasSelection);
                }
        );

        // Search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("eventId"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        artistColumn.setCellValueFactory(new PropertyValueFactory<>("artist"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("eventDate"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Format date
        dateColumn.setCellFactory(col -> new TableCell<Event, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }
            }
        });
    }

    private void loadEvents() {
        try {
            Long organizerId = sessionManager.getCurrentUserId();
            if (organizerId == null) {
                showError("You must be logged in");
                return;
            }

            List<Event> events = eventService.getEventsByOrganizer(organizerId);
            eventsList.setAll(events);
            eventsTable.setItems(eventsList);

            statusLabel.setText(events.size() + " event(s) found");
            statusLabel.setStyle("-fx-text-fill: #555;");

            System.out.println("✅ Loaded " + events.size() + " events");

        } catch (ValidationException e) {
            showError("Failed to load events: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditEvent(ActionEvent event) {

        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showError("Please select an event");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/edit-event.fxml")
            );
            Parent root = loader.load();
            EditEventController controller = loader.getController();
            controller.setEvent(selectedEvent);
            controller.setOnSaveCallback(this::handleRefresh);

            Stage stage = new Stage();
            stage.setTitle("Edit Event");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);

        }


    }

    @FXML
    private void handleViewCategories() {
        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showError("Please select an event");
            return;
        }

        showCategoriesDialog(selectedEvent);
    }

    @FXML
    private void handleDelete() {
        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showError("Please select an event to delete");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Event");
        alert.setHeaderText("Delete \"" + selectedEvent.getTitle() + "\"?");
        alert.setContentText("This will also delete all ticket categories and reservations. This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                eventService.deleteEvent(selectedEvent.getEventId());
                showSuccess("Event deleted successfully");
                loadEvents();
            } catch (ValidationException e) {
                showError("Failed to delete event: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadEvents();
        searchField.clear();
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadEvents();
            return;
        }

        try {
            Long organizerId = sessionManager.getCurrentUserId();
            List<Event> allEvents = eventService.getEventsByOrganizer(organizerId);

            List<Event> filtered = allEvents.stream()
                    .filter(event ->
                            event.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                                    event.getArtist().toLowerCase().contains(keyword.toLowerCase()) ||
                                    event.getCity().toLowerCase().contains(keyword.toLowerCase())
                    )
                    .toList();

            eventsList.setAll(filtered);
            statusLabel.setText(filtered.size() + " event(s) found");

        } catch (ValidationException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private void showCategoriesDialog(Event event) {
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Ticket Categories");
            alert.setHeaderText(event.getTitle() + " - Categories");

            if (categories.isEmpty()) {
                alert.setContentText("No categories found for this event.");
            } else {
                StringBuilder content = new StringBuilder();
                int totalSeats = 0;
                int availableSeats = 0;
                double totalRevenue = 0;

                for (TicketCategory cat : categories) {
                    content.append("📌 ").append(cat.getTitle()).append("\n");
                    content.append("   Price: ").append(String.format("%.2f €", cat.getPrice())).append("\n");
                    content.append("   Seats: ").append(cat.getAvailableSeats())
                            .append(" / ").append(cat.getTotalSeats()).append("\n");

                    int sold = cat.getTotalSeats() - cat.getAvailableSeats();
                    content.append("   Sold: ").append(sold).append("\n");
                    content.append("   Revenue: ").append(String.format("%.2f €", sold * cat.getPrice())).append("\n\n");

                    totalSeats += cat.getTotalSeats();
                    availableSeats += cat.getAvailableSeats();
                    totalRevenue += sold * cat.getPrice();
                }

                content.append("━━━━━━━━━━━━━━━━━━━━━\n");
                content.append("📊 Total Seats: ").append(availableSeats).append(" / ").append(totalSeats).append("\n");
                content.append("💰 Total Revenue: ").append(String.format("%.2f €", totalRevenue));

                alert.setContentText(content.toString());
            }

            alert.showAndWait();

        } catch (ValidationException e) {
            showError("Failed to load categories: " + e.getMessage());
        }
    }

    private void showError(String message) {
        statusLabel.setText("❌ " + message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void showSuccess(String message) {
        statusLabel.setText("✅ " + message);
        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }


}