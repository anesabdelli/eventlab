package com.eventlab.util.ui;

import com.eventlab.model.booking.Booking;
import com.eventlab.model.booking.Status;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.model.event.Event;
import com.eventlab.model.event.IEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

import java.time.format.DateTimeFormatter;
import java.util.function.BiConsumer;

/**
 * Builder class for creating reservation/booking card UI components
 * Separates UI construction logic from controller
 */
public class ReservationCardBuilder {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    private BiConsumer<Booking, IEvent> onCancel;

    public void setOnCancel(BiConsumer<Booking, IEvent> onCancel) {
        this.onCancel = onCancel;
    }

    /**
     * Creates a full booking card with event info, details, and actions
     */
    public VBox buildBookingCard(Booking booking, IEvent event, TicketCategory category) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("event-card");
        VBox.setMargin(card, new Insets(0, 0, 15, 0));

        card.getChildren().addAll(
            createHeader(booking),
            createEventInfo(event),
            new Separator(),
            createDetailsGrid(booking, category),
            new Separator(),
            createActions(booking, event)
        );

        return card;
    }

    /**
     * Creates header with booking ID and status badge
     */
    private HBox createHeader(Booking booking) {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        Label bookingIdLabel = new Label("Booking #" + booking.getBookingId());
        bookingIdLabel.getStyleClass().add("event-id-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = createStatusBadge(booking.getStatus());

        header.getChildren().addAll(bookingIdLabel, spacer, statusBadge);
        return header;
    }

    /**
     * Creates status badge with color based on status
     */
    private Label createStatusBadge(Status status) {
        Label badge = new Label(status.name());
        badge.getStyleClass().add("type-badge");
        badge.setStyle("-fx-padding: 6 14;");

        String color = switch (status) {
            case CONFIRMED -> "#27ae60";
            case PENDING -> "#f39c12";
            case CANCELLED -> "#e74c3c";
            case FAILED -> "#c0392b";
        };

        badge.setStyle(badge.getStyle() + "-fx-background-color: " + color + ";");
        return badge;
    }

    /**
     * Creates event information section
     */
    private VBox createEventInfo(IEvent event) {
        VBox eventInfo = new VBox(8);

        Label eventTitle = new Label(event.getTitle());
        eventTitle.setFont(new Font("System Bold", 20));
        eventTitle.getStyleClass().add("event-title");

        Label eventArtist = new Label("🎤 " + event.getArtist());
        eventArtist.getStyleClass().add("event-artist");

        Label eventDateTime = new Label("📅 " + event.getEventDate().format(DATE_FORMATTER) +
                " at " + event.getEventTime().format(TIME_FORMATTER));
        eventDateTime.getStyleClass().add("event-info-label");

        Label eventLocation = new Label("📍 " + event.getCity() + " - " + event.getAddress());
        eventLocation.getStyleClass().add("event-info-label");

        eventInfo.getChildren().addAll(eventTitle, eventArtist, eventDateTime, eventLocation);
        return eventInfo;
    }

    /**
     * Creates booking details grid
     */
    private GridPane createDetailsGrid(Booking booking, TicketCategory category) {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);

        // Row 0
        addGridRow(grid, 0, 0, "Category:", category.getTitle(), false);
        addGridRow(grid, 0, 2, "Tickets:", String.valueOf(booking.getQuantity()), false);

        // Row 1
        addGridRow(grid, 1, 0, "Participants:", String.valueOf(booking.getParticipants()), false);
        addGridRow(grid, 1, 2, "Unit Price:", "€" + String.format("%.2f", (double) booking.getUnitPrice()), true);

        // Row 2
        addGridRow(grid, 2, 0, "Booked On:", booking.getBookingDate().format(DATETIME_FORMATTER), false);
        addGridRow(grid, 2, 2, "Total Paid:", "€" + String.format("%.2f", booking.getTotalAmount()), true);

        // Row 3 - Cancelled date if applicable
        if (booking.getCancelledDate() != null) {
            Label cancelledLabel = new Label("Cancelled On:");
            cancelledLabel.getStyleClass().add("field-label");
            cancelledLabel.setStyle("-fx-text-fill: #e74c3c;");

            Label cancelledValue = new Label(booking.getCancelledDate().format(DATETIME_FORMATTER));
            cancelledValue.setStyle("-fx-text-fill: #e74c3c;");

            grid.add(cancelledLabel, 0, 3);
            grid.add(cancelledValue, 1, 3);
        }

        return grid;
    }

    /**
     * Helper to add a labeled row to grid
     */
    private void addGridRow(GridPane grid, int row, int col, String label, String value, boolean isPrice) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");

        Label valueNode = new Label(value);
        if (isPrice) {
            valueNode.getStyleClass().add("price-value");
            if (label.equals("Total Paid:")) {
                valueNode.setFont(new Font("System Bold", 16));
            }
        } else {
            valueNode.getStyleClass().add("event-info-label");
        }

        grid.add(labelNode, col, row);
        grid.add(valueNode, col + 1, row);
    }

    /**
     * Creates action buttons section
     */
    private HBox createActions(Booking booking, IEvent event) {
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);

        // Only show cancel button if booking is confirmed
        if (booking.getStatus() == Status.CONFIRMED && onCancel != null) {
            Button cancelButton = new Button("Cancel Reservation");
            cancelButton.getStyleClass().add("danger-button");
            cancelButton.setOnAction(e -> onCancel.accept(booking, event));
            actions.getChildren().add(cancelButton);
        }

        return actions;
    }

    /**
     * Creates empty state view when no reservations
     */
    public VBox buildEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(60));
        emptyBox.getStyleClass().add("empty-events-box");

        Label icon = new Label("🎫");
        icon.getStyleClass().add("empty-icon");

        Label emptyLabel = new Label("No Reservations Yet");
        emptyLabel.getStyleClass().add("empty-label");

        Label emptySubLabel = new Label("Your booked events will appear here");
        emptySubLabel.getStyleClass().add("empty-sublabel");

        emptyBox.getChildren().addAll(icon, emptyLabel, emptySubLabel);
        return emptyBox;
    }
}
