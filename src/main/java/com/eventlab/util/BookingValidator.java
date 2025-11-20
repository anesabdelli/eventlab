package com.eventlab.util;

import com.eventlab.model.event.IEvent;

import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Utility class for booking validation logic
 * Centralizes business rules for cancellation and booking constraints
 */
public class BookingValidator {

    private static final long CANCELLATION_DEADLINE_HOURS = 24;

    private BookingValidator() {
        // Utility class
    }

    /**
     * Checks if a booking can be cancelled based on event timing
     * @param event The event to check
     * @return true if cancellation is allowed, false otherwise
     */
    public static boolean canCancelBooking(IEvent event) {
        LocalDateTime eventDateTime = LocalDateTime.of(event.getEventDate(), event.getEventTime());
        LocalDateTime now = LocalDateTime.now();
        long hoursUntilEvent = Duration.between(now, eventDateTime).toHours();
        
        return hoursUntilEvent >= CANCELLATION_DEADLINE_HOURS;
    }

    /**
     * Gets the hours remaining until the event
     * @param event The event to check
     * @return hours until event starts
     */
    public static long getHoursUntilEvent(IEvent event) {
        LocalDateTime eventDateTime = LocalDateTime.of(event.getEventDate(), event.getEventTime());
        LocalDateTime now = LocalDateTime.now();
        return Duration.between(now, eventDateTime).toHours();
    }

    /**
     * Gets the cancellation deadline in hours
     * @return cancellation deadline hours
     */
    public static long getCancellationDeadlineHours() {
        return CANCELLATION_DEADLINE_HOURS;
    }

    /**
     * Checks if an event has already occurred
     * @param event The event to check
     * @return true if event is in the past
     */
    public static boolean hasEventPassed(IEvent event) {
        LocalDateTime eventDateTime = LocalDateTime.of(event.getEventDate(), event.getEventTime());
        return LocalDateTime.now().isAfter(eventDateTime);
    }

    /**
     * Gets a user-friendly cancellation error message
     * @param hoursUntilEvent Hours remaining until event
     * @return Error message explaining why cancellation is not allowed
     */
    public static String getCancellationErrorMessage(long hoursUntilEvent) {
        if (hoursUntilEvent < 0) {
            return "Cannot cancel: Event has already occurred.";
        }
        return String.format(
            "Cannot cancel: Event is within %d hours. Cancellation deadline has passed.",
            CANCELLATION_DEADLINE_HOURS
        );
    }
}
