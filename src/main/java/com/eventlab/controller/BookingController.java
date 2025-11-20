package com.eventlab.controller;

import com.eventlab.model.booking.Booking;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.model.event.IEvent;
import com.eventlab.service.BookingService;
import com.eventlab.service.EventService;
import com.eventlab.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class BookingController {

    @FXML private Label titleLabel;
    @FXML private ComboBox<TicketCategory> categoryCombo;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private Label unitPriceLabel;
    @FXML private Label totalLabel;
    @FXML private Label errorLabel;

    private final EventService eventService = new EventService();
    private final BookingService bookingService = new BookingService();
    private final SessionManager sessionManager = SessionManager.getInstance();

    private IEvent event;

    @FXML
    public void initialize() {
        errorLabel.setText("");

        SpinnerValueFactory.IntegerSpinnerValueFactory valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1);
        quantitySpinner.setValueFactory(valueFactory);

        quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotal());

        categoryCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateTotal());

        categoryCombo.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(TicketCategory item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitle() + " - " + String.format("%.2f €", item.getPrice()));
                }
            }
        });
        categoryCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(TicketCategory item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select category");
                } else {
                    setText(item.getTitle() + " - " + String.format("%.2f €", item.getPrice()));
                }
            }
        });
    }

    /**
     * Sets the event to book
     */
    public void setEvent(IEvent event) {
        this.event = event;
        this.titleLabel.setText(event.getTitle());

        try {
            List<TicketCategory> categories =
                    eventService.getCategoriesByEvent(event.getEventId());
            categoryCombo.setItems(FXCollections.observableArrayList(categories));
            if (!categories.isEmpty()) {
                categoryCombo.getSelectionModel().selectFirst();
            }
            updateTotal();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to load ticket categories: " + e.getMessage());
        }
    }

    private void updateTotal() {
        TicketCategory cat = categoryCombo.getValue();
        Integer qty = quantitySpinner.getValue();

        if (cat == null || qty == null) {
            unitPriceLabel.setText("-");
            totalLabel.setText("-");
            return;
        }

        double unitPrice = cat.getPrice();
        double total = unitPrice * qty;

        unitPriceLabel.setText(String.format("%.2f €", unitPrice));
        totalLabel.setText(String.format("%.2f €", total));
    }

    @FXML
    private void handleBookAndPay() {
        errorLabel.setText("");

        TicketCategory selectedCategory = categoryCombo.getValue();
        if (selectedCategory == null) {
            showError("Please select a ticket category.");
            return;
        }

        int quantity = quantitySpinner.getValue();
        if (quantity <= 0) {
            showError("Quantity must be at least 1.");
            return;
        }

        int participants = quantity;

        Long userId = sessionManager.getCurrentUserId();
        if (userId == null) {
            showError("You must be logged in to book.");
            return;
        }

        if (event == null || event.getEventId() == null) {
            showError("No event selected.");
            return;
        }

        try {
            Booking booking = bookingService.createBooking(
                    userId,
                    event.getEventId(),
                    selectedCategory,
                    participants,
                    quantity
            );

            openPaymentWindow(booking);

            ((Stage) titleLabel.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to create booking: " + e.getMessage());
        }
    }

    private void openPaymentWindow(Booking booking) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/payment.fxml"));
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Payment");

            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);

            PaymentController paymentController = loader.getController();
            paymentController.setupPayment(
                    booking.getBookingId(),
                    BigDecimal.valueOf(booking.getTotalAmount())
            );

            paymentController.setOnClose(stage::close);

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to open payment window: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }
}
