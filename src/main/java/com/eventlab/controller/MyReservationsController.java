package com.eventlab.controller;

import com.eventlab.exception.ReservationException;
import com.eventlab.model.booking.Booking;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.model.event.IEvent;
import com.eventlab.model.user.Client;
import com.eventlab.service.BookingService;
import com.eventlab.service.EventService;
import com.eventlab.util.BookingValidator;
import com.eventlab.util.SessionManager;
import com.eventlab.util.ui.ReservationCardBuilder;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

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
    private final ReservationCardBuilder cardBuilder;

    public MyReservationsController() {
        this.sessionManager = SessionManager.getInstance();
        this.bookingService = new BookingService();
        this.eventService = new EventService();
        this.cardBuilder = new ReservationCardBuilder();
    }

    @FXML
    public void initialize() {
        cardBuilder.setOnCancel(this::handleCancelBooking);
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
        reservationsContainer.getChildren().add(cardBuilder.buildEmptyState());
    }

    private void displayReservations(List<Booking> bookings) {
        reservationsContainer.getChildren().clear();

        for (Booking booking : bookings) {
            try {
                IEvent event = eventService.getEventById(booking.getEventId());
                TicketCategory category = eventService.getCategoryById(booking.getCategoryId());
                
                if (event != null && category != null) {
                    VBox bookingCard = cardBuilder.buildBookingCard(booking, event, category);
                    reservationsContainer.getChildren().add(bookingCard);
                }
            } catch (Exception e) {
                System.err.println("Error creating booking card: " + e.getMessage());
            }
        }
    }



    private void handleCancelBooking(Booking booking, IEvent event) {
        try {
            // Check if cancellation is allowed
            if (!BookingValidator.canCancelBooking(event)) {
                long hoursUntilEvent = BookingValidator.getHoursUntilEvent(event);
                showError(BookingValidator.getCancellationErrorMessage(hoursUntilEvent));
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
