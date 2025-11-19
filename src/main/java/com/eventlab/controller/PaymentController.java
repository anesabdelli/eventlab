package com.eventlab.controller;

import com.eventlab.exception.PaymentException;
import com.eventlab.model.payment.Payment;
import com.eventlab.service.PaymentService;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;

import java.math.BigDecimal;

/**
 * Controller for the payment screen.
 * Handles UI and payment processing logic.
 * Ready to be used as a child node in the main application.
 */
public class PaymentController {

    @FXML private Label amountLabel;
    @FXML private Label errorLabel;

    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private TextField cvvField;

    @FXML private Label previewNumber;
    @FXML private Label previewExpiry;
    @FXML private Label previewCvv;

    @FXML private Button payButton;
    @FXML private Button cancelButton;

    @FXML private Pane cardPreview;

    private final PaymentService paymentService = new PaymentService();

    private long reservationId;
    private BigDecimal total_amount;

    /** Callback called when payment screen should close. */
    private Runnable onClose;

    /**
     * Sets a callback to be called when closing the payment view.
     * @param onClose callback
     */
    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    /**
     * Initialize UI components on load.
     */
    @FXML
    public void initialize() {
        errorLabel.setText("");
        previewNumber.setText("•••• •••• •••• ••••");
        previewExpiry.setText("MM/YY");
        previewCvv.setText("•••");
    }

    /**
     * Sets up payment details for the given reservation.
     * @param reservationId the ID of the reservation
     * @param total_amount the total amount from the reservation
     */
    public void setupPayment(long reservationId, BigDecimal total_amount) {
        this.reservationId = reservationId;
        this.total_amount = total_amount;
        amountLabel.setText(total_amount + " €"); // display dynamic amount
    }

    /**
     * Handles typing in the card number field.
     * Formats as XXXX XXXX XXXX XXXX and updates preview.
     */
    @FXML
    private void onCardNumberTyped() {
        String digits = cardNumberField.getText().replaceAll("[^0-9]", "");
        if (digits.length() > 16) digits = digits.substring(0, 16);

        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && i % 4 == 0) formatted.append(" ");
            formatted.append(digits.charAt(i));
        }

        cardNumberField.setText(formatted.toString());
        cardNumberField.positionCaret(formatted.length());

        if (digits.isEmpty()) {
            previewNumber.setText("•••• •••• •••• ••••");
        } else {
            String masked = digits + "•".repeat(16 - digits.length());
            previewNumber.setText(maskMasked(masked));
        }
    }

    private String maskMasked(String digits) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && i % 4 == 0) out.append(" ");
            out.append(digits.charAt(i));
        }
        return out.toString();
    }

    @FXML
    private void onExpiryTyped() {
        String text = expiryField.getText().replaceAll("[^0-9]", "");
        if (text.length() > 4) text = text.substring(0, 4);
        if (text.length() >= 3) text = text.substring(0, 2) + "/" + text.substring(2);

        expiryField.setText(text);
        expiryField.positionCaret(text.length());
        previewExpiry.setText(text.isEmpty() ? "MM/YY" : text);
    }

    @FXML
    private void onCvvTyped() {
        String digits = cvvField.getText().replaceAll("[^0-9]", "");
        if (digits.length() > 3) digits = digits.substring(0, 3);
        cvvField.setText(digits);
        cvvField.positionCaret(digits.length());

        previewCvv.setText(digits.isEmpty() ? "•••" : "•".repeat(digits.length()));
    }

    private boolean validateForm() {
        errorLabel.setText("");
        String number = cardNumberField.getText().replaceAll(" ", "");
        String expiry = expiryField.getText();
        String cvv = cvvField.getText();

        if (number.length() != 16) { showError("Card number must contain exactly 16 digits."); cardNumberField.getStyleClass().add("error"); return false; }
        cardNumberField.getStyleClass().remove("error");

        if (!expiry.matches("\\d{2}/\\d{2}")) { showError("Expiry format must be MM/YY."); expiryField.getStyleClass().add("error"); return false; }
        expiryField.getStyleClass().remove("error");

        int month = Integer.parseInt(expiry.substring(0, 2));
        if (month < 1 || month > 12) { showError("Invalid month in expiry date."); expiryField.getStyleClass().add("error"); return false; }

        if (cvv.length() != 3) { showError("CVV must be exactly 3 digits."); cvvField.getStyleClass().add("error"); return false; }
        cvvField.getStyleClass().remove("error");

        return true;
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    @FXML
    private void handlePay() {
        if (!validateForm()) return;
        try {
            Payment p = paymentService.processPayment(reservationId, total_amount, cardNumberField.getText());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setTitle("Payment Successful");
            alert.setContentText("Your payment was completed!");
            alert.showAndWait();

            closeWindow(); // returns to previous page (via callback)

        } catch (PaymentException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow(); // returns to previous page (via callback)
    }

    /** Calls the onClose callback to return to previous page. */
    private void closeWindow() {
        if (onClose != null) {
            onClose.run();
        }
    }
}
