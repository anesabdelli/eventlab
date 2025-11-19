package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.payment.Payment;
import com.eventlab.util.payment.PaymentStatus;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Handles all database operations for payments.
 */
public class PaymentDAO {

    public Payment create(Payment payment) throws SQLException {
        String sql = "INSERT INTO Payment (reservation_id, amount, payment_status) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, payment.getReservationId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getPaymentStatus().name());

            int rows = ps.executeUpdate();
            if (rows == 0) throw new SQLException("Failed to create payment");

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    payment.setId(rs.getLong(1));
                }
            }

            payment.setPaymentDate(LocalDateTime.now());
            return payment;
        }
    }

    public Payment findLatestByReservationId(long reservationId) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE reservation_id = ? ORDER BY payment_date DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getLong("id"));
                    p.setReservationId(rs.getLong("reservation_id"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    Timestamp ts = rs.getTimestamp("payment_date");
                    if (ts != null) p.setPaymentDate(ts.toLocalDateTime());
                    p.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));
                    return p;
                }
            }
        }
        return null;
    }

    public void updateStatus(long reservationId, String status) throws SQLException {
        String sql = "UPDATE Reservation SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, reservationId);
            ps.executeUpdate();
        }
    }
}