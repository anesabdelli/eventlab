package com.eventlab.controller;

import com.eventlab.exception.ReservationException;
import com.eventlab.model.booking.Booking;
import com.eventlab.model.booking.Status;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.model.event.Event;
import com.eventlab.model.user.Client;
import com.eventlab.service.BookingService;
import com.eventlab.service.EventService;
import com.eventlab.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for My Reservations page
 * Displays user's bookings and allows cancellation
 */
public class MyReservationsController {

    @FXML private VBox reservationsContainer;
    @FXML private Label statusLabel;

    private final SessionManager sessionManager;
    private final BookingService bookingService;
    private final EventService eventService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    public MyReservationsController() {
        this.sessionManager = SessionManager.getInstance();
        this.bookingService = new BookingService();
        this.eventService = new EventService();
    }

    @FXML
    public void initialize() {
        loadReservations();
    }

    private void loadReservations() {
        Client client = sessionManager.getCurrentClient();
        if (client == null) {
            showError("User not logged in");
            return;
        }

        try {
            List<Booking> bookings = bookingService.getBookingsByUser(client.getUserId());
            
            if (bookings.isEmpty()) {
                showEmptyState();
            } else {
                displayReservations(bookings);
            }
            
        } catch (Exception e) {
            System.err.println("Error loading reservations: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to load reservations: " + e.getMessage());
        }
    }

    private void showEmptyState() {
        reservationsContainer.getChildren().clear();
        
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
        reservationsContainer.getChildren().add(emptyBox);
    }

    private void displayReservations(List<Booking> bookings) {
        reservationsContainer.getChildren().clear();

        for (Booking booking : bookings) {
            try {
                Event event = eventService.getEventById(booking.getEventId());
                TicketCategory category = eventService.getCategoryById(booking.getCategoryId());
                
                if (event != null && category != null) {
                    VBox bookingCard = createBookingCard(booking, event, category);
                    reservationsContainer.getChildren().add(bookingCard);
                }
            } catch (Exception e) {
                System.err.println("Error creating booking card: " + e.getMessage());
            }
        }
    }

    private VBox createBookingCard(Booking booking, Event event, TicketCategory category) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("event-card");
        VBox.setMargin(card, new Insets(0, 0, 15, 0));

        // Header with booking ID and status
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        Label bookingIdLabel = new Label("Booking #" + booking.getBookingId());
        bookingIdLabel.getStyleClass().add("event-id-label");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label statusBadge = createStatusBadge(booking.getStatus());
        
        header.getChildren().addAll(bookingIdLabel, spacer, statusBadge);

        // Event Information
        VBox eventInfo = new VBox(8);
        
        Label eventTitle = new Label(event.getTitle());
        eventTitle.setFont(new Font("System Bold", 20));
        eventTitle.getStyleClass().add("event-title");
        
        Label eventArtist = new Label("🎤 " + event.getArtist());
        eventArtist.getStyleClass().add("event-artist");
        
        Label eventDateTime = new Label("📅 " + event.getEventDate().format(dateFormatter) + 
                                       " at " + event.getEventTime().format(timeFormatter));
        eventDateTime.getStyleClass().add("event-info-label");
        
        Label eventLocation = new Label("📍 " + event.getCity() + " - " + event.getAddress());
        eventLocation.getStyleClass().add("event-info-label");
        
        eventInfo.getChildren().addAll(eventTitle, eventArtist, eventDateTime, eventLocation);

        Separator separator1 = new Separator();

        // Booking Details
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(20);
        detailsGrid.setVgap(10);

        Label categoryLabel = new Label("Category:");
        categoryLabel.getStyleClass().add("field-label");
        Label categoryValue = new Label(category.getTitle());
        categoryValue.getStyleClass().add("event-info-label");

        Label quantityLabel = new Label("Tickets:");
        quantityLabel.getStyleClass().add("field-label");
        Label quantityValue = new Label(String.valueOf(booking.getQuantity()));
        quantityValue.getStyleClass().add("event-info-label");

        Label participantsLabel = new Label("Participants:");
        participantsLabel.getStyleClass().add("field-label");
        Label participantsValue = new Label(String.valueOf(booking.getParticipants()));
        participantsValue.getStyleClass().add("event-info-label");

        Label unitPriceLabel = new Label("Unit Price:");
        unitPriceLabel.getStyleClass().add("field-label");
        Label unitPriceValue = new Label("€" + String.format("%.2f", (double)booking.getUnitPrice()));
        unitPriceValue.getStyleClass().add("price-value");

        Label totalLabel = new Label("Total Paid:");
        totalLabel.getStyleClass().add("field-label");
        Label totalValue = new Label("€" + String.format("%.2f", booking.getTotalAmount()));
        totalValue.setFont(new Font("System Bold", 16));
        totalValue.getStyleClass().add("price-value");

        Label bookingDateLabel = new Label("Booked On:");
        bookingDateLabel.getStyleClass().add("field-label");
        Label bookingDateValue = new Label(booking.getBookingDate().format(dateTimeFormatter));
        bookingDateValue.getStyleClass().add("event-info-label");

        detailsGrid.add(categoryLabel, 0, 0);
        detailsGrid.add(categoryValue, 1, 0);
        detailsGrid.add(quantityLabel, 2, 0);
        detailsGrid.add(quantityValue, 3, 0);
        
        detailsGrid.add(participantsLabel, 0, 1);
        detailsGrid.add(participantsValue, 1, 1);
        detailsGrid.add(unitPriceLabel, 2, 1);
        detailsGrid.add(unitPriceValue, 3, 1);
        
        detailsGrid.add(bookingDateLabel, 0, 2);
        detailsGrid.add(bookingDateValue, 1, 2);
        detailsGrid.add(totalLabel, 2, 2);
        detailsGrid.add(totalValue, 3, 2);

        // Cancelled date if applicable
        if (booking.getCancelledDate() != null) {
            Label cancelledLabel = new Label("Cancelled On:");
            cancelledLabel.getStyleClass().add("field-label");
            cancelledLabel.setStyle("-fx-text-fill: #e74c3c;");
            Label cancelledValue = new Label(booking.getCancelledDate().format(dateTimeFormatter));
            cancelledValue.setStyle("-fx-text-fill: #e74c3c;");
            
            detailsGrid.add(cancelledLabel, 0, 3);
            detailsGrid.add(cancelledValue, 1, 3);
        }

        // Action buttons
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);

        // Only show cancel button if booking is confirmed and event hasn't happened yet
        if (booking.getStatus() == Status.CONFIRMED) {
            Button cancelButton = new Button("Cancel Reservation");
            cancelButton.getStyleClass().add("danger-button");
            cancelButton.setOnAction(e -> handleCancelBooking(booking, event));
            actions.getChildren().add(cancelButton);
        }

        card.getChildren().addAll(header, eventInfo, separator1, detailsGrid);
        
        if (!actions.getChildren().isEmpty()) {
            Separator separator2 = new Separator();
            card.getChildren().addAll(separator2, actions);
        }

        return card;
    }

    private Label createStatusBadge(Status status) {
        Label badge = new Label(status.name());
        badge.getStyleClass().add("type-badge");
        badge.setStyle("-fx-padding: 6 14;");
        
        switch (status) {
            case CONFIRMED:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #27ae60;");
                break;
            case PENDING:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #f39c12;");
                break;
            case CANCELLED:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #e74c3c;");
                break;
        }
        
        return badge;
    }

    private void handleCancelBooking(Booking booking, Event event) {
        try {
            // Check if event is within 48 hours
            LocalDateTime eventDateTime = LocalDateTime.of(event.getEventDate(), event.getEventTime());
            LocalDateTime now = LocalDateTime.now();
            long hoursUntilEvent = java.time.Duration.between(now, eventDateTime).toHours();

            if (hoursUntilEvent < 48) {
                showError("Cannot cancel: Event is within 48 hours. Cancellation deadline has passed.");
                return;
            }

            // Confirm cancellation
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Cancel Reservation");
            confirmAlert.setHeaderText("Are you sure you want to cancel this reservation?");
            confirmAlert.setContentText("This action cannot be undone.\n\n" +
                    "Event: " + event.getTitle() + "\n" +
                    "Tickets: " + booking.getQuantity() + "\n" +
                    "Total: €" + String.format("%.2f", booking.getTotalAmount()));

            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        Client client = sessionManager.getCurrentClient();
                        boolean cancelled = bookingService.cancelBookingWithRefund(
                                booking.getBookingId(), 
                                client.getUserId(),
                                booking.getCategoryId(),
                                booking.getQuantity()
                        );

                        if (cancelled) {
                            showSuccess("Reservation cancelled successfully! Seats have been restored.");
                            loadReservations(); // Refresh the list
                        } else {
                            showError("Failed to cancel reservation");
                        }
                    } catch (ReservationException re) {
                        showError(re.getMessage());
                    } catch (Exception e) {
                        System.err.println("Error cancelling booking: " + e.getMessage());
                        e.printStackTrace();
                        showError("Failed to cancel reservation: " + e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            System.err.println("Error in cancel handler: " + e.getMessage());
            e.printStackTrace();
            showError("An error occurred: " + e.getMessage());
        }
    }

    private void showSuccess(String message) {
        statusLabel.setText("✓ " + message);
        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }

    private void showError(String message) {
        statusLabel.setText("✗ " + message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
