package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for browsing events (Client view)
 * Displays events as interactive cards with key information
 */
public class BrowseEventsController {

    @FXML private FlowPane eventsContainer;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> cityFilterCombo;
    @FXML private ComboBox<String> typeFilterCombo;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label statusLabel;

    private final EventService eventService;
    private ObservableList<Event> eventsList;

    public BrowseEventsController() {
        this.eventService = new EventService();
        this.eventsList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        loadAllEvents();
        loadFilters();
    }

    private void loadAllEvents() {
        try {
            List<Event> events = eventService.getAllEvents();
            eventsList.setAll(events);
            displayEventsAsCards(events);
            updateStatus(events.size() + " event(s) available");
        } catch (ValidationException e) {
            showError("Failed to load events: " + e.getMessage());
        }
    }

    private void loadFilters() {
        try {
            // Load cities
            List<String> cities = eventService.getAllCities();
            cityFilterCombo.getItems().clear();
            cityFilterCombo.getItems().add("All Cities");
            cityFilterCombo.getItems().addAll(cities);
            cityFilterCombo.setValue("All Cities");

            // Load types
            typeFilterCombo.getItems().clear();
            typeFilterCombo.getItems().addAll(
                    "All Types", "Concert", "Conference", "Sport",
                    "Theater", "Festival", "Exhibition", "Workshop", "Other"
            );
            typeFilterCombo.setValue("All Types");

        } catch (ValidationException e) {
            showError("Failed to load filters: " + e.getMessage());
        }
    }

    /**
     * Displays events as interactive cards in the FlowPane
     */
    private void displayEventsAsCards(List<Event> events) {
        eventsContainer.getChildren().clear();

        if (events.isEmpty()) {
            Label emptyLabel = new Label("No events found");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #95a5a6; -fx-padding: 40;");
            eventsContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Event event : events) {
            VBox card = createEventCard(event);
            eventsContainer.getChildren().add(card);
        }
    }

    /**
     * Creates a visual card for an event with key information
     */
    private VBox createEventCard(Event event) {
        VBox card = new VBox(12);
        card.setPrefWidth(320);
        card.setMinHeight(280);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);" +
                        "-fx-cursor: hand;"
        );
        card.setPadding(new Insets(20));

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                card.getStyle() + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0, 0, 4);"
        ));
        card.setOnMouseExited(e -> card.setStyle(
                card.getStyle().replace("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0, 0, 4);",
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);")
        ));

        // Event Type Badge
        Label typeBadge = new Label(getEventTypeEmoji(event.getType()) + " " + event.getType());
        typeBadge.setStyle(
                "-fx-background-color: " + getEventTypeColor(event.getType()) + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 5 12;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );
        HBox badgeBox = new HBox(typeBadge);
        badgeBox.setAlignment(Pos.TOP_LEFT);

        // Title
        Label title = new Label(event.getTitle());
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #2c3e50;");
        title.setWrapText(true);
        title.setMaxWidth(280);

        // Artist
        Label artist = new Label("🎤 " + event.getArtist());
        artist.setStyle("-fx-text-fill: #555; -fx-font-size: 14px;");
        artist.setWrapText(true);

        // Date and Time
        String dateStr = event.getEventDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String timeStr = event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        Label dateTime = new Label("📅 " + dateStr + " • ⏰ " + timeStr);
        dateTime.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");

        // Location
        Label location = new Label("📍 " + event.getCity() + ", " + event.getAddress());
        location.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        location.setWrapText(true);
        location.setMaxWidth(280);

        // Get price range and seats info
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Separator separator = new Separator();
            separator.setPadding(new Insets(5, 0, 5, 0));

            VBox infoBox = new VBox(8);

            if (!categories.isEmpty()) {
                // Price range
                double minPrice = categories.stream()
                        .mapToDouble(TicketCategory::getPrice)
                        .min().orElse(0);
                double maxPrice = categories.stream()
                        .mapToDouble(TicketCategory::getPrice)
                        .max().orElse(0);

                String priceText = minPrice == maxPrice
                        ? String.format("💰 %.2f €", minPrice)
                        : String.format("💰 From %.2f € to %.2f €", minPrice, maxPrice);

                Label price = new Label(priceText);
                price.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 14px;");

                // Total available seats
                int totalSeats = categories.stream()
                        .mapToInt(TicketCategory::getAvailableSeats)
                        .sum();

                Label seats = new Label("🎫 " + totalSeats + " seats available");
                seats.setStyle("-fx-text-fill: " + (totalSeats > 50 ? "#27ae60" : "#e67e22") +
                        "; -fx-font-size: 13px;");

                infoBox.getChildren().addAll(separator, price, seats);
            }

            card.getChildren().addAll(badgeBox, title, artist, dateTime, location, infoBox);

        } catch (ValidationException e) {
            card.getChildren().addAll(badgeBox, title, artist, dateTime, location);
        }

        // Spacer to push button to bottom
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        card.getChildren().add(spacer);

        // View Details Button
        Button detailsBtn = new Button("View Details");
        detailsBtn.setStyle(
                "-fx-background-color: #667eea;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;"
        );
        detailsBtn.setMaxWidth(Double.MAX_VALUE);
        detailsBtn.setOnAction(e -> showEventDetailsDialog(event));

        // Hover effect for button
        detailsBtn.setOnMouseEntered(e -> detailsBtn.setStyle(
                detailsBtn.getStyle() + "-fx-background-color: #5568d3;"
        ));
        detailsBtn.setOnMouseExited(e -> detailsBtn.setStyle(
                detailsBtn.getStyle().replace("-fx-background-color: #5568d3;", "-fx-background-color: #667eea;")
        ));

        card.getChildren().add(detailsBtn);

        // Make entire card clickable
        card.setOnMouseClicked(e -> {
            if (e.getTarget() != detailsBtn) {
                showEventDetailsDialog(event);
            }
        });

        return card;
    }

    /**
     * Returns emoji for event type
     */
    private String getEventTypeEmoji(String type) {
        return switch (type.toLowerCase()) {
            case "concert" -> "🎵";
            case "conference" -> "🎤";
            case "sport" -> "⚽";
            case "theater" -> "🎭";
            case "festival" -> "🎉";
            case "exhibition" -> "🖼️";
            case "workshop" -> "🛠️";
            default -> "📌";
        };
    }

    /**
     * Returns color for event type badge
     */
    private String getEventTypeColor(String type) {
        return switch (type.toLowerCase()) {
            case "concert" -> "#e74c3c";
            case "conference" -> "#3498db";
            case "sport" -> "#f39c12";
            case "theater" -> "#9b59b6";
            case "festival" -> "#1abc9c";
            case "exhibition" -> "#34495e";
            case "workshop" -> "#16a085";
            default -> "#95a5a6";
        };
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadAllEvents();
            return;
        }

        try {
            List<Event> events = eventService.searchEvents(keyword);
            displayEventsAsCards(events);
            updateStatus(events.size() + " event(s) found for \"" + keyword + "\"");
        } catch (ValidationException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleFilter() {
        try {
            List<Event> events = eventService.getAllEvents();

            // Filter by city
            String selectedCity = cityFilterCombo.getValue();
            if (selectedCity != null && !selectedCity.equals("All Cities")) {
                events = eventService.filterByCity(selectedCity);
            }

            // Filter by type
            String selectedType = typeFilterCombo.getValue();
            if (selectedType != null && !selectedType.equals("All Types")) {
                final String filterType = selectedType;
                events = events.stream()
                        .filter(e -> e.getType().equals(filterType))
                        .toList();
            }

            // Filter by price range
            String minPriceStr = minPriceField.getText().trim();
            String maxPriceStr = maxPriceField.getText().trim();
            if (!minPriceStr.isEmpty() && !maxPriceStr.isEmpty()) {
                try {
                    Double minPrice = Double.parseDouble(minPriceStr);
                    Double maxPrice = Double.parseDouble(maxPriceStr);
                    events = eventService.filterByPriceRange(minPrice, maxPrice);
                } catch (NumberFormatException e) {
                    showError("Invalid price format");
                    return;
                }
            }

            // Filter by date range
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            if (startDate != null && endDate != null) {
                events = eventService.filterByDateRange(startDate, endDate);
            }

            displayEventsAsCards(events);
            updateStatus(events.size() + " event(s) match filters");

        } catch (ValidationException e) {
            showError("Filter failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearFilters() {
        searchField.clear();
        cityFilterCombo.setValue("All Cities");
        typeFilterCombo.setValue("All Types");
        minPriceField.clear();
        maxPriceField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        loadAllEvents();
    }

    /**
     * Shows detailed event information in a dialog
     */
    private void showEventDetailsDialog(Event event) {
        try {
            // Get categories for this event
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Event Details");
            alert.setHeaderText(event.getTitle());

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20));

            int row = 0;

            grid.add(new Label("Artist/Speaker:"), 0, row);
            Label artistLabel = new Label(event.getArtist());
            artistLabel.setStyle("-fx-font-weight: bold;");
            grid.add(artistLabel, 1, row++);

            grid.add(new Label("Date:"), 0, row);
            grid.add(new Label(event.getEventDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))), 1, row++);

            grid.add(new Label("Time:"), 0, row);
            grid.add(new Label(event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"))), 1, row++);

            grid.add(new Label("Type:"), 0, row);
            grid.add(new Label(event.getType()), 1, row++);

            grid.add(new Label("Address:"), 0, row);
            grid.add(new Label(event.getAddress()), 1, row++);

            grid.add(new Label("City:"), 0, row);
            grid.add(new Label(event.getCity()), 1, row++);

            // Show categories
            if (!categories.isEmpty()) {
                grid.add(new Label("Ticket Categories:"), 0, row++);

                for (TicketCategory cat : categories) {
                    String catInfo = String.format("%s: %.2f € (%d seats available)",
                            cat.getTitle(), cat.getPrice(), cat.getAvailableSeats());
                    Label catLabel = new Label("  • " + catInfo);
                    catLabel.setStyle("-fx-padding: 2 0 2 0;");
                    grid.add(catLabel, 0, row++, 2, 1);
                }
            }

            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                grid.add(new Label("Description:"), 0, row++);
                TextArea descArea = new TextArea(event.getDescription());
                descArea.setWrapText(true);
                descArea.setEditable(false);
                descArea.setPrefRowCount(3);
                descArea.setMaxWidth(400);
                grid.add(descArea, 0, row++, 2, 1);
            }

            alert.getDialogPane().setContent(grid);
            alert.getDialogPane().setMinWidth(500);
            alert.showAndWait();

        } catch (ValidationException e) {
            showError("Failed to load event details: " + e.getMessage());
        }
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #555;");
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }
}