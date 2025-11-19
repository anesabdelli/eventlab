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
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for browsing events (Client view)
 * Displays events as full-width cards with modern design
 */
public class BrowseEventsController {

    @FXML private VBox eventsContainer;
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
     * Displays events as full-width cards
     */
    private void displayEventsAsCards(List<Event> events) {
        eventsContainer.getChildren().clear();

        if (events.isEmpty()) {
            VBox emptyBox = new VBox(15);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(60));
            emptyBox.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12;");

            Label emptyIcon = new Label("🎭");
            emptyIcon.setStyle("-fx-font-size: 48px;");

            Label emptyLabel = new Label("No events found");
            emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #7f8c8d; -fx-font-weight: bold;");

            Label emptySubLabel = new Label("Try adjusting your filters or search criteria");
            emptySubLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #95a5a6;");

            emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptySubLabel);
            eventsContainer.getChildren().add(emptyBox);
            return;
        }

        for (Event event : events) {
            HBox card = createEventCard(event);
            eventsContainer.getChildren().add(card);
        }
    }

    /**
     * Creates a full-width card for an event
     */
    private HBox createEventCard(Event event) {
        HBox card = new HBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);" +
                        "-fx-cursor: hand;"
        );

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                card.getStyle() + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 4);"
        ));
        card.setOnMouseExited(e -> card.setStyle(
                card.getStyle().replace("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 4);",
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);")
        ));

        // Left section - Main info
        VBox leftSection = new VBox(10);
        HBox.setHgrow(leftSection, Priority.ALWAYS);

        // Type badge and title row
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label typeBadge = new Label(getEventTypeEmoji(event.getType()) + " " + event.getType());
        typeBadge.setStyle(
                "-fx-background-color: " + getEventTypeColor(event.getType()) + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 6 14;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;"
        );

        Label title = new Label(event.getTitle());
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #2c3e50;");
        title.setWrapText(true);

        headerRow.getChildren().addAll(typeBadge, title);

        // Artist
        Label artist = new Label("🎤 " + event.getArtist());
        artist.setStyle("-fx-text-fill: #555; -fx-font-size: 15px;");

        // Info row (date, time, location)
        HBox infoRow = new HBox(25);
        infoRow.setAlignment(Pos.CENTER_LEFT);

        String dateStr = event.getEventDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        Label dateLabel = new Label("📅 " + dateStr);
        dateLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        String timeStr = event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        Label timeLabel = new Label("⏰ " + timeStr);
        timeLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        Label locationLabel = new Label("📍 " + event.getCity());
        locationLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        infoRow.getChildren().addAll(dateLabel, timeLabel, locationLabel);

        leftSection.getChildren().addAll(headerRow, artist, infoRow);

        // Right section - Price and availability
        VBox rightSection = new VBox(12);
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setPrefWidth(250);
        rightSection.setStyle("-fx-padding: 0 0 0 20;");

        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            if (!categories.isEmpty()) {
                // Price
                double minPrice = categories.stream()
                        .mapToDouble(TicketCategory::getPrice)
                        .min().orElse(0);
                double maxPrice = categories.stream()
                        .mapToDouble(TicketCategory::getPrice)
                        .max().orElse(0);

                VBox priceBox = new VBox(5);
                priceBox.setAlignment(Pos.CENTER_RIGHT);

                Label priceLabel = new Label("Starting from");
                priceLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

                Label priceValue = new Label(String.format("%.2f €", minPrice));
                priceValue.setFont(Font.font("System", FontWeight.BOLD, 24));
                priceValue.setStyle("-fx-text-fill: #27ae60;");

                if (minPrice != maxPrice) {
                    Label maxPriceLabel = new Label(String.format("up to %.2f €", maxPrice));
                    maxPriceLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");
                    priceBox.getChildren().addAll(priceLabel, priceValue, maxPriceLabel);
                } else {
                    priceBox.getChildren().addAll(priceLabel, priceValue);
                }

                // Seats available
                int totalSeats = categories.stream()
                        .mapToInt(TicketCategory::getAvailableSeats)
                        .sum();

                HBox seatsBox = new HBox(8);
                seatsBox.setAlignment(Pos.CENTER_RIGHT);
                seatsBox.setStyle(
                        "-fx-background-color: " + (totalSeats > 50 ? "#d5f4e6" : "#ffeaa7") + ";" +
                                "-fx-padding: 8 12;" +
                                "-fx-background-radius: 8;"
                );

                Label seatsIcon = new Label("🎫");
                seatsIcon.setStyle("-fx-font-size: 16px;");

                Label seatsLabel = new Label(totalSeats + " seats left");
                seatsLabel.setStyle(
                        "-fx-text-fill: " + (totalSeats > 50 ? "#27ae60" : "#e67e22") + ";" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 13px;"
                );

                seatsBox.getChildren().addAll(seatsIcon, seatsLabel);

                rightSection.getChildren().addAll(priceBox, seatsBox);
            }

        } catch (ValidationException e) {
            // Silent fail - just don't show price/seats
        }

        // View Details Button
        Button detailsBtn = new Button("View Details →");
        detailsBtn.setStyle(
                "-fx-background-color: #667eea;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 12 24;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;"
        );
        detailsBtn.setOnAction(e -> showModernEventDetails(event));

        // Button hover effect
        detailsBtn.setOnMouseEntered(e -> detailsBtn.setStyle(
                detailsBtn.getStyle().replace("#667eea", "#5568d3")
        ));
        detailsBtn.setOnMouseExited(e -> detailsBtn.setStyle(
                detailsBtn.getStyle().replace("#5568d3", "#667eea")
        ));

        rightSection.getChildren().add(detailsBtn);

        card.getChildren().addAll(leftSection, rightSection);

        // Make card clickable
        card.setOnMouseClicked(e -> {
            if (e.getTarget() != detailsBtn) {
                showModernEventDetails(event);
            }
        });

        return card;
    }

    /**
     * Shows a modern, beautiful event details dialog
     */
    private void showModernEventDetails(Event event) {
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Event Details");

            // Create custom dialog content
            VBox content = new VBox(0);
            content.setPrefWidth(700);
            content.setStyle("-fx-background-color: white;");

            // Header section with gradient
            VBox header = new VBox(15);
            header.setPadding(new Insets(30, 40, 30, 40));
            header.setStyle(
                    "-fx-background-color: linear-gradient(to right, " +
                            getEventTypeColor(event.getType()) + ", " +
                            adjustColorBrightness(getEventTypeColor(event.getType()), 1.2) + ");"
            );

            // Type badge
            Label typeBadge = new Label(getEventTypeEmoji(event.getType()) + " " + event.getType());
            typeBadge.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.3);" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 6 14;" +
                            "-fx-background-radius: 15;" +
                            "-fx-font-size: 12px;" +
                            "-fx-font-weight: bold;"
            );

            // Title
            Label title = new Label(event.getTitle());
            title.setFont(Font.font("System", FontWeight.BOLD, 28));
            title.setStyle("-fx-text-fill: white;");
            title.setWrapText(true);

            // Artist
            Label artist = new Label("with " + event.getArtist());
            artist.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 16px;");

            header.getChildren().addAll(typeBadge, title, artist);

            // Body section
            VBox body = new VBox(25);
            body.setPadding(new Insets(30, 40, 30, 40));

            // Event info grid
            GridPane infoGrid = new GridPane();
            infoGrid.setHgap(30);
            infoGrid.setVgap(18);

            int row = 0;

            // Date
            addInfoRow(infoGrid, row++, "📅", "Date",
                    event.getEventDate().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));

            // Time
            addInfoRow(infoGrid, row++, "⏰", "Time",
                    event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm")));

            // Location
            addInfoRow(infoGrid, row++, "📍", "Location",
                    event.getAddress() + ", " + event.getCity());

            body.getChildren().add(infoGrid);

            // Description if available
            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                VBox descBox = new VBox(10);
                descBox.setStyle(
                        "-fx-background-color: #f8f9fa;" +
                                "-fx-padding: 20;" +
                                "-fx-background-radius: 10;"
                );

                Label descTitle = new Label("📝 About this event");
                descTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
                descTitle.setStyle("-fx-text-fill: #2c3e50;");

                Label descText = new Label(event.getDescription());
                descText.setWrapText(true);
                descText.setStyle("-fx-text-fill: #555; -fx-font-size: 13px; -fx-line-spacing: 2px;");

                descBox.getChildren().addAll(descTitle, descText);
                body.getChildren().add(descBox);
            }

            // Ticket categories section
            if (!categories.isEmpty()) {
                VBox categoriesBox = new VBox(15);

                Label catTitle = new Label("🎫 Available Tickets");
                catTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
                catTitle.setStyle("-fx-text-fill: #2c3e50;");

                categoriesBox.getChildren().add(catTitle);

                for (TicketCategory cat : categories) {
                    HBox catCard = createCategoryCard(cat);
                    categoriesBox.getChildren().add(catCard);
                }

                body.getChildren().add(categoriesBox);
            }

            content.getChildren().addAll(header, body);

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");

            dialog.getDialogPane().setContent(scrollPane);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            // Style the close button
            Button closeButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
            closeButton.setStyle(
                    "-fx-background-color: #667eea;" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 10 30;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 8;" +
                            "-fx-cursor: hand;"
            );

            dialog.showAndWait();

        } catch (ValidationException e) {
            showError("Failed to load event details: " + e.getMessage());
        }
    }

    /**
     * Creates a modern card for a ticket category
     */
    private HBox createCategoryCard(TicketCategory cat) {
        HBox card = new HBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        // Left - Category info
        VBox leftBox = new VBox(6);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        Label catName = new Label(cat.getTitle());
        catName.setFont(Font.font("System", FontWeight.BOLD, 16));
        catName.setStyle("-fx-text-fill: #2c3e50;");

        int soldSeats = cat.getTotalSeats() - cat.getAvailableSeats();
        double occupancy = cat.getTotalSeats() > 0 ?
                (double) soldSeats / cat.getTotalSeats() * 100 : 0;

        Label seatsInfo = new Label(
                String.format("%d / %d seats available", cat.getAvailableSeats(), cat.getTotalSeats())
        );
        seatsInfo.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");

        // Progress bar
        ProgressBar progressBar = new ProgressBar(occupancy / 100.0);
        progressBar.setPrefWidth(200);
        progressBar.setPrefHeight(6);
        progressBar.setStyle(
                "-fx-accent: " + (cat.getAvailableSeats() > 20 ? "#27ae60" : "#e67e22") + ";"
        );

        leftBox.getChildren().addAll(catName, seatsInfo, progressBar);

        // Right - Price
        VBox rightBox = new VBox(5);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        Label priceLabel = new Label(String.format("%.2f €", cat.getPrice()));
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        priceLabel.setStyle("-fx-text-fill: #27ae60;");

        Label perTicket = new Label("per ticket");
        perTicket.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");

        rightBox.getChildren().addAll(priceLabel, perTicket);

        card.getChildren().addAll(leftBox, rightBox);

        return card;
    }

    /**
     * Adds an info row to the grid
     */
    private void addInfoRow(GridPane grid, int row, String icon, String label, String value) {
        HBox iconBox = new HBox();
        iconBox.setAlignment(Pos.CENTER_LEFT);
        iconBox.setPrefWidth(40);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 20px;");
        iconBox.getChildren().add(iconLabel);

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px; -fx-font-weight: bold;");
        labelText.setPrefWidth(80);

        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 14px;");
        valueText.setWrapText(true);

        grid.add(iconBox, 0, row);
        grid.add(labelText, 1, row);
        grid.add(valueText, 2, row);
    }

    /**
     * Adjusts color brightness
     */
    private String adjustColorBrightness(String hex, double factor) {
        // Simple brightness adjustment - just for gradient effect
        return hex; // Keep same color for now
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
     * Returns color for event type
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

    private void updateStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #555;");
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }
}