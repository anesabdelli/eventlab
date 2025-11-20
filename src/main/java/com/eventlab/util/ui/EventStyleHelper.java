package com.eventlab.util.ui;

/**
 * Utility class for event styling and visual elements
 * Centralizes colors, emojis, and style classes for events
 */
public class EventStyleHelper {

    private EventStyleHelper() {
        // Utility class
    }

    /**
     * Returns emoji for event type
     */
    public static String getTypeEmoji(String type) {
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
     * Returns color for event type
     */
    public static String getTypeColor(String type) {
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

    /**
     * Returns CSS class for type badge
     */
    public static String getTypeBadgeClass(String type) {
        return "type-badge-" + type.toLowerCase();
    }

    /**
     * Returns availability status based on seats
     */
    public static String getAvailabilityClass(int availableSeats) {
        if (availableSeats > 50) {
            return "seats-box-available";
        } else if (availableSeats > 0) {
            return "seats-box-limited";
        } else {
            return "seats-box-sold-out";
        }
    }

    /**
     * Returns availability label class
     */
    public static String getAvailabilityLabelClass(int availableSeats) {
        if (availableSeats > 50) {
            return "seats-label-available";
        } else if (availableSeats > 0) {
            return "seats-label-limited";
        } else {
            return "seats-label-sold-out";
        }
    }

    /**
     * Returns progress bar class for category occupancy
     */
    public static String getProgressBarClass(int availableSeats) {
        return availableSeats > 20 ? "category-progress-available" : "category-progress-limited";
    }

    /**
     * Formats price with currency
     */
    public static String formatPrice(double price) {
        return String.format("%.2f €", price);
    }

    /**
     * Creates gradient style for header
     */
    public static String createHeaderGradient(String baseColor) {
        return String.format(
            "-fx-background-color: linear-gradient(to right, %s, %s);",
            baseColor,
            adjustBrightness(baseColor, 1.2)
        );
    }

    /**
     * Adjusts color brightness (simplified version)
     */
    private static String adjustBrightness(String hex, double factor) {
        // For now, just return the same color
        // Could be enhanced with actual color manipulation
        return hex;
    }
}
