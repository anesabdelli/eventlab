package com.eventlab.util.ui;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.event.IEvent;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/**
 * Builder class for creating event card UI components
 * Separates UI construction logic from controller
 */
public class EventCardBuilder {

    private final EventService eventService;
    private Consumer<IEvent> onBookAction;
    private Consumer<IEvent> onDetailsAction;

    public EventCardBuilder(EventService eventService) {
        this.eventService = eventService;
    }

    public void setOnBookAction(Consumer<IEvent> onBookAction) {
        this.onBookAction = onBookAction;
    }

    public void setOnDetailsAction(Consumer<IEvent> onDetailsAction) {
        this.onDetailsAction = onDetailsAction;
    }

    /**
     * Creates a full-width card for an event
     */
    public HBox buildEventCard(IEvent event) {
        HBox card = new HBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("event-card");

        VBox leftSection = createLeftSection(event);
        VBox rightSection = createRightSection(event);

        card.getChildren().addAll(leftSection, rightSection);

        // Make card clickable (but not when clicking buttons)
        card.setOnMouseClicked(e -> {
            if (onDetailsAction != null && !(e.getTarget() instanceof Button)) {
                onDetailsAction.accept(event);
            }
        });

        return card;
    }

    /**
     * Creates left section with event info
     */
    private VBox createLeftSection(IEvent event) {
        VBox leftSection = new VBox(10);
        HBox.setHgrow(leftSection, Priority.ALWAYS);

        leftSection.getChildren().addAll(
            createHeaderRow(event),
            createArtistLabel(event),
            createInfoRow(event)
        );

        return leftSection;
    }

    /**
     * Creates header row with type badge and title
     */
    private HBox createHeaderRow(IEvent event) {
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label typeBadge = new Label(EventStyleHelper.getTypeEmoji(event.getType()) + " " + event.getType());
        typeBadge.getStyleClass().addAll("type-badge", EventStyleHelper.getTypeBadgeClass(event.getType()));

        Label title = new Label(event.getTitle());
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.getStyleClass().add("event-title");
        title.setWrapText(true);

        headerRow.getChildren().addAll(typeBadge, title);
        return headerRow;
    }

    /**
     * Creates artist label
     */
    private Label createArtistLabel(IEvent event) {
        Label artist = new Label("🎤 " + event.getArtist());
        artist.getStyleClass().add("event-artist");
        return artist;
    }

    /**
     * Creates info row with date, time, location
     */
    private HBox createInfoRow(IEvent event) {
        HBox infoRow = new HBox(25);
        infoRow.setAlignment(Pos.CENTER_LEFT);

        String dateStr = event.getEventDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        Label dateLabel = new Label("📅 " + dateStr);
        dateLabel.getStyleClass().add("event-info-label");

        String timeStr = event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        Label timeLabel = new Label("⏰ " + timeStr);
        timeLabel.getStyleClass().add("event-info-label");

        Label locationLabel = new Label("📍 " + event.getCity());
        locationLabel.getStyleClass().add("event-info-label");

        infoRow.getChildren().addAll(dateLabel, timeLabel, locationLabel);
        return infoRow;
    }

    /**
     * Creates right section with price, availability, and buttons
     */
    private VBox createRightSection(IEvent event) {
        VBox rightSection = new VBox(12);
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setPrefWidth(250);
        rightSection.setStyle("-fx-padding: 0 0 0 20;");

        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());
            if (!categories.isEmpty()) {
                rightSection.getChildren().addAll(
                    createPriceBox(categories),
                    createSeatsBox(categories)
                );
            }
        } catch (ValidationException e) {
            // Silent fail - don't show price/seats
        }

        rightSection.getChildren().addAll(
            createBookButton(event),
            createDetailsButton(event)
        );

        return rightSection;
    }

    /**
     * Creates price box
     */
    private VBox createPriceBox(List<TicketCategory> categories) {
        double minPrice = categories.stream()
                .mapToDouble(TicketCategory::getPrice)
                .min().orElse(0);
        double maxPrice = categories.stream()
                .mapToDouble(TicketCategory::getPrice)
                .max().orElse(0);

        VBox priceBox = new VBox(5);
        priceBox.setAlignment(Pos.CENTER_RIGHT);

        Label priceLabel = new Label("Starting from");
        priceLabel.getStyleClass().add("price-label-small");

        Label priceValue = new Label(EventStyleHelper.formatPrice(minPrice));
        priceValue.setFont(Font.font("System", FontWeight.BOLD, 24));
        priceValue.getStyleClass().add("price-value");

        priceBox.getChildren().addAll(priceLabel, priceValue);

        if (minPrice != maxPrice) {
            Label maxPriceLabel = new Label("up to " + EventStyleHelper.formatPrice(maxPrice));
            maxPriceLabel.getStyleClass().add("price-range-label");
            priceBox.getChildren().add(maxPriceLabel);
        }

        return priceBox;
    }

    /**
     * Creates seats availability box
     */
    private HBox createSeatsBox(List<TicketCategory> categories) {
        int totalSeats = categories.stream()
                .mapToInt(TicketCategory::getAvailableSeats)
                .sum();

        HBox seatsBox = new HBox(8);
        seatsBox.setAlignment(Pos.CENTER_RIGHT);
        seatsBox.getStyleClass().addAll(
            "seats-box",
            EventStyleHelper.getAvailabilityClass(totalSeats)
        );

        Label seatsIcon = new Label("🎫");
        seatsIcon.getStyleClass().add("seats-icon");

        Label seatsLabel = new Label(totalSeats + " seats left");
        seatsLabel.getStyleClass().addAll(
            "seats-label",
            EventStyleHelper.getAvailabilityLabelClass(totalSeats)
        );

        seatsBox.getChildren().addAll(seatsIcon, seatsLabel);
        return seatsBox;
    }

    /**
     * Creates book now button
     */
    private Button createBookButton(IEvent event) {
        Button bookBtn = new Button("🎫 Book Now");
        bookBtn.getStyleClass().add("book-now-button");
        bookBtn.setOnAction(e -> {
            if (onBookAction != null) {
                onBookAction.accept(event);
            }
        });
        return bookBtn;
    }

    /**
     * Creates view details button
     */
    private Button createDetailsButton(IEvent event) {
        Button detailsBtn = new Button("View Details →");
        detailsBtn.getStyleClass().add("view-details-button");
        detailsBtn.setOnAction(e -> {
            if (onDetailsAction != null) {
                onDetailsAction.accept(event);
            }
        });
        return detailsBtn;
    }

    /**
     * Creates empty state view when no events found
     */
    public VBox buildEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(60));
        emptyBox.getStyleClass().add("empty-events-box");

        Label emptyIcon = new Label("🎭");
        emptyIcon.getStyleClass().add("empty-icon");

        Label emptyLabel = new Label("No events found");
        emptyLabel.getStyleClass().add("empty-label");

        Label emptySubLabel = new Label("Try adjusting your filters or search criteria");
        emptySubLabel.getStyleClass().add("empty-sublabel");

        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptySubLabel);
        return emptyBox;
    }
}
