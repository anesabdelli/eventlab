package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.booking.Booking;
import com.eventlab.model.booking.Status;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

/**
 * Data Access Object (DAO) for the {@link Booking} entity.
 * <p>
 * This class is responsible for all CRUD operations related to bookings
 * in the underlying relational database. It uses JDBC connections
 * provided by {@link DBConnection}.
 */
public class BookingDAO {

    /**
     * Persists a new {@link Booking} into the database.
     * <p>
     * This method inserts a booking row, then retrieves the generated
     * primary key and sets it back on the given {@code Booking} instance.
     *
     * @param booking the booking to be created; must contain all required fields
     *                such as booking date, status, amount, user, event and category identifiers.
     * @return the same {@link Booking} instance with its {@code bookingId} populated
     * @throws SQLException if any SQL or connection error occurs during insertion
     */
    public Booking createBooking(Booking booking) throws SQLException {
        String sql = "INSERT INTO Booking (booking_date, total_amount, status, cancelled_date, " +
                "participants, quantity, unit_price, user_id, event_id, category_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setTimestamp(1, Timestamp.valueOf(booking.getBookingDate()));
            stmt.setFloat(2, booking.getTotalAmount());
            stmt.setString(3, booking.getStatus().name());

            if (booking.getCancelledDate() != null) {
                stmt.setTimestamp(4, Timestamp.valueOf(booking.getCancelledDate()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }

            stmt.setInt(5, booking.getParticipants());
            stmt.setInt(6, booking.getQuantity());
            stmt.setInt(7, booking.getUnitPrice());
            stmt.setLong(8, booking.getUserId());
            stmt.setLong(9, booking.getEventId());
            stmt.setLong(10, booking.getCategoryId());

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Creating booking failed, no rows affected.");
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    booking.setBookingId(rs.getLong(1));
                } else {
                    throw new SQLException("Creating booking failed, no generated ID returned.");
                }
            }
        }
        return booking;
    }

    /**
     * Updates the status of a booking to {@link Status#CONFIRMED}.
     * <p>
     * This method does not perform any business validation by itself;
     * it simply executes the SQL update based on the given booking identifier.
     *
     * @param bookingId the identifier of the booking to confirm
     * @return {@code true} if at least one row was updated, {@code false} otherwise
     * @throws SQLException if any SQL or connection error occurs
     */
    public boolean confirmBooking(long bookingId) throws SQLException {
        String sql = "UPDATE Booking SET status = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Status.CONFIRMED.name());
            stmt.setLong(2, bookingId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    /**
     * Cancels an existing booking for a given user.
     * <p>
     * The booking status is set to {@link Status#CANCELLED} and the
     * {@code cancelled_date} column is updated with the current date.
     *
     * @param bookingId the identifier of the booking to cancel
     * @param userId    the identifier of the user owning the booking.
     *                  This is used as an additional guard to ensure that only
     *                  the owner of the booking can cancel it.
     * @return {@code true} if at least one row was updated, {@code false} otherwise
     * @throws SQLException if any SQL or connection error occurs
     */
    public boolean cancelBooking(long bookingId, long userId) throws SQLException {
        String sql = "UPDATE Booking " +
                "SET status = ?, cancelled_date = ? " +
                "WHERE booking_id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Status.CANCELLED.name());
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDate.now().atStartOfDay()));
            stmt.setLong(3, bookingId);
            stmt.setLong(4, userId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    /**
     * Retrieves all bookings associated with a given user, ordered by booking date descending.
     *
     * @param userId the identifier of the user whose bookings should be fetched
     * @return a {@link List} of {@link Booking} objects; an empty list if no bookings are found
     * @throws SQLException if any SQL or connection error occurs while executing the query
     */
    public List<Booking> findBookingsByUser(long userId) throws SQLException {
        String sql = "SELECT booking_id, booking_date, total_amount, status, " +
                "cancelled_date, participants, quantity, unit_price, " +
                "event_id, category_id, user_id " +
                "FROM Booking " +
                "WHERE user_id = ? " +
                "ORDER BY booking_date DESC";

        List<Booking> bookings = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Booking booking = mapRowToBooking(rs);
                    bookings.add(booking);
                }
            }
        }
        return bookings;
    }

    /**
     * Maps the current row of the given {@link ResultSet} to a {@link Booking} instance.
     * <p>
     * This method assumes that all required columns are present in the result set,
     * as defined in the {@code findBookingsByUser} query.
     *
     * @param rs the {@link ResultSet} positioned on a valid row
     * @return a fully populated {@link Booking} object
     * @throws SQLException if any column access error occurs
     */
    private Booking mapRowToBooking(ResultSet rs) throws SQLException {
        long bookingId = rs.getLong("booking_id");
        Timestamp bookingTs = rs.getTimestamp("booking_date");
        Timestamp cancelledTs = rs.getTimestamp("cancelled_date");

        Booking booking = new Booking(
                bookingId,
                bookingTs != null ? bookingTs.toLocalDateTime() : null,
                rs.getFloat("total_amount"),
                Status.valueOf(rs.getString("status")),
                cancelledTs != null ? cancelledTs.toLocalDateTime() : null,
                rs.getInt("participants"),
                rs.getInt("quantity"),
                rs.getInt("unit_price")
        );

        long userId = rs.getLong("user_id");
        long eventId = rs.getLong("event_id");
        long categoryId = rs.getLong("category_id");

        booking.setEventId(eventId);
        booking.setCategoryId(categoryId);
        booking.setUserId(userId);

        return booking;
    }
}
