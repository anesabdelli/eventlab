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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller for managing organizer's events
 * Displays events as interactive cards with management options
 */
public class ManageEventsController {

    @FXML private FlowPane eventsContainer;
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
        loadEvents();

        // Search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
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
            displayEventsAsCards(events);

            statusLabel.setText(events.size() + " event(s) found");
            statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error");
            statusLabel.getStyleClass().add("info-label");

            System.out.println("Loaded " + events.size() + " events");

        } catch (ValidationException e) {
            showError("Failed to load events: " + e.getMessage());
        }
    }

    /**
     * Displays events as interactive cards in the FlowPane
     */
    private void displayEventsAsCards(List<Event> events) {
        eventsContainer.getChildren().clear();

        if (events.isEmpty()) {
            VBox emptyBox = new VBox(15);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(60));
            emptyBox.getStyleClass().add("manage-empty-box");

            Label emptyIcon = new Label("📋");
            emptyIcon.getStyleClass().add("empty-icon");

            Label emptyLabel = new Label("No events yet");
            emptyLabel.getStyleClass().add("empty-label");

            Label emptySubLabel = new Label("Create your first event to get started!");
            emptySubLabel.getStyleClass().add("empty-sublabel");

            emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptySubLabel);
            eventsContainer.getChildren().add(emptyBox);
            return;
        }

        for (Event event : events) {
            VBox card = createEventCard(event);
            eventsContainer.getChildren().add(card);
        }
    }

    /**
     * Creates a management card for an event with statistics and actions
     */
    private VBox createEventCard(Event event) {
        VBox card = new VBox(12);
        card.setPrefWidth(340);
        card.setMinHeight(320);
        card.getStyleClass().add("manage-event-card");
        card.setPadding(new Insets(20));

        // Header with Event ID and Type Badge
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("#" + event.getEventId());
        idLabel.getStyleClass().add("event-id-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label typeBadge = new Label(getEventTypeEmoji(event.getType()) + " " + event.getType());
        typeBadge.getStyleClass().addAll("manage-type-badge", "manage-type-badge-" + event.getType().toLowerCase());

        header.getChildren().addAll(idLabel, spacer, typeBadge);

        // Title
        Label title = new Label(event.getTitle());
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.getStyleClass().add("manage-event-title");
        title.setWrapText(true);
        title.setMaxWidth(300);

        // Artist
        Label artist = new Label("🎤 " + event.getArtist());
        artist.getStyleClass().add("manage-event-artist");
        artist.setWrapText(true);

        // Date and Time
        String dateStr = event.getEventDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String timeStr = event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        Label dateTime = new Label("📅 " + dateStr + " • ⏰ " + timeStr);
        dateTime.getStyleClass().add("manage-event-datetime");

        // Location
        Label location = new Label("📍 " + event.getCity());
        location.getStyleClass().add("manage-event-location");

        // Statistics Section
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Separator separator = new Separator();
            separator.setPadding(new Insets(8, 0, 8, 0));

            VBox statsBox = new VBox(8);
            statsBox.getStyleClass().add("manage-stats-box");

            if (!categories.isEmpty()) {
                // Calculate statistics
                int totalSeats = categories.stream()
                        .mapToInt(TicketCategory::getTotalSeats)
                        .sum();
                int availableSeats = categories.stream()
                        .mapToInt(TicketCategory::getAvailableSeats)
                        .sum();
                int soldSeats = totalSeats - availableSeats;
                double totalRevenue = categories.stream()
                        .mapToDouble(cat -> (cat.getTotalSeats() - cat.getAvailableSeats()) * cat.getPrice())
                        .sum();

                // Sold tickets
                Label soldLabel = new Label(String.format("🎫 Sold: %d / %d tickets", soldSeats, totalSeats));
                soldLabel.getStyleClass().add("manage-sold-label");

                // Progress bar
                ProgressBar progressBar = new ProgressBar();
                progressBar.setProgress(totalSeats > 0 ? (double) soldSeats / totalSeats : 0);
                progressBar.setPrefWidth(280);
                progressBar.getStyleClass().add("manage-progress-bar");

                // Revenue
                Label revenueLabel = new Label(String.format("💰 Revenue: %.2f €", totalRevenue));
                revenueLabel.getStyleClass().add("manage-revenue-label");

                // Categories count
                Label categoriesLabel = new Label("📂 " + categories.size() + " categories");
                categoriesLabel.getStyleClass().add("manage-categories-label");

                statsBox.getChildren().addAll(soldLabel, progressBar, revenueLabel, categoriesLabel);
            } else {
                Label noCatLabel = new Label("⚠️ No categories defined");
                noCatLabel.getStyleClass().add("manage-no-categories-label");
                statsBox.getChildren().add(noCatLabel);
            }

            card.getChildren().addAll(header, title, artist, dateTime, location, separator, statsBox);

        } catch (ValidationException e) {
            card.getChildren().addAll(header, title, artist, dateTime, location);
        }

        // Action Buttons
        HBox actionButtons = new HBox(8);
        actionButtons.setAlignment(Pos.CENTER);

        // View Categories Button
        Button viewCatBtn = new Button("📊");
        viewCatBtn.setTooltip(new Tooltip("View Categories"));
        viewCatBtn.getStyleClass().addAll("manage-action-button", "manage-view-categories-button");
        viewCatBtn.setOnAction(e -> showCategoriesDialog(event));

        // Edit Button
        Button editBtn = new Button("✏️");
        editBtn.setTooltip(new Tooltip("Edit Event"));
        editBtn.getStyleClass().addAll("manage-action-button", "manage-edit-button");
        editBtn.setOnAction(e -> handleEditEvent(event));

        // Delete Button
        Button deleteBtn = new Button("🗑️");
        deleteBtn.setTooltip(new Tooltip("Delete Event"));
        deleteBtn.getStyleClass().addAll("manage-action-button", "manage-delete-button");
        deleteBtn.setOnAction(e -> handleDelete(event));

        actionButtons.getChildren().addAll(viewCatBtn, editBtn, deleteBtn);

        // Spacer
        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        card.getChildren().addAll(bottomSpacer, actionButtons);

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

    private void handleEditEvent(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/edit-event.fxml")
            );
            Parent root = loader.load();
            EditEventController controller = loader.getController();
            controller.setEvent(event);
            controller.setOnSaveCallback(this::handleRefresh);

            Stage stage = new Stage();
            stage.setTitle("Edit Event - " + event.getTitle());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showError("Failed to open edit window: " + e.getMessage());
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

                content.append("═══════════════════\n");
                content.append("📊 Total Seats: ").append(availableSeats).append(" / ").append(totalSeats).append("\n");
                content.append("💰 Total Revenue: ").append(String.format("%.2f €", totalRevenue));

                alert.setContentText(content.toString());
            }

            alert.showAndWait();

        } catch (ValidationException e) {
            showError("Failed to load categories: " + e.getMessage());
        }
    }

    private void handleDelete(Event event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Event");
        alert.setHeaderText("Delete \"" + event.getTitle() + "\"?");
        alert.setContentText("This will also delete all ticket categories and reservations. This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                eventService.deleteEvent(event.getEventId());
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
        if (searchField != null) {
            searchField.clear();
        }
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

            displayEventsAsCards(filtered);
            statusLabel.setText(filtered.size() + " event(s) found");

        } catch (ValidationException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error", "info-label");
        statusLabel.getStyleClass().add("status-label-error");
    }

    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error", "info-label");
        statusLabel.getStyleClass().add("status-label-success");
    }
}