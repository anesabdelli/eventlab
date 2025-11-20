package com.eventlab.util;

import com.eventlab.model.category.TicketCategory;

import java.util.List;

/**
 * Utility class for calculating event statistics
 * Centralizes business logic for seats, revenue, and occupancy calculations
 */
public class EventStatsCalculator {

    private EventStatsCalculator() {
        // Utility class
    }

    /**
     * Calculates total seats across all categories
     */
    public static int calculateTotalSeats(List<TicketCategory> categories) {
        return categories.stream()
                .mapToInt(TicketCategory::getTotalSeats)
                .sum();
    }

    /**
     * Calculates available seats across all categories
     */
    public static int calculateAvailableSeats(List<TicketCategory> categories) {
        return categories.stream()
                .mapToInt(TicketCategory::getAvailableSeats)
                .sum();
    }

    /**
     * Calculates sold seats across all categories
     */
    public static int calculateSoldSeats(List<TicketCategory> categories) {
        return categories.stream()
                .mapToInt(cat -> cat.getTotalSeats() - cat.getAvailableSeats())
                .sum();
    }

    /**
     * Calculates total revenue from sold tickets
     */
    public static double calculateTotalRevenue(List<TicketCategory> categories) {
        return categories.stream()
                .mapToDouble(cat -> (cat.getTotalSeats() - cat.getAvailableSeats()) * cat.getPrice())
                .sum();
    }

    /**
     * Calculates revenue for a specific category
     */
    public static double calculateCategoryRevenue(TicketCategory category) {
        int soldSeats = category.getTotalSeats() - category.getAvailableSeats();
        return soldSeats * category.getPrice();
    }

    /**
     * Calculates occupancy rate as a percentage (0.0 to 1.0)
     */
    public static double calculateOccupancyRate(List<TicketCategory> categories) {
        int totalSeats = calculateTotalSeats(categories);
        if (totalSeats == 0) {
            return 0.0;
        }
        int soldSeats = calculateSoldSeats(categories);
        return (double) soldSeats / totalSeats;
    }

    /**
     * Calculates minimum price across all categories
     */
    public static double calculateMinPrice(List<TicketCategory> categories) {
        return categories.stream()
                .mapToDouble(TicketCategory::getPrice)
                .min()
                .orElse(0.0);
    }

    /**
     * Calculates maximum price across all categories
     */
    public static double calculateMaxPrice(List<TicketCategory> categories) {
        return categories.stream()
                .mapToDouble(TicketCategory::getPrice)
                .max()
                .orElse(0.0);
    }

    /**
     * Data class to hold event statistics
     */
    public static class EventStats {
        private final int totalSeats;
        private final int availableSeats;
        private final int soldSeats;
        private final double totalRevenue;
        private final double occupancyRate;

        public EventStats(List<TicketCategory> categories) {
            this.totalSeats = calculateTotalSeats(categories);
            this.availableSeats = calculateAvailableSeats(categories);
            this.soldSeats = calculateSoldSeats(categories);
            this.totalRevenue = calculateTotalRevenue(categories);
            this.occupancyRate = calculateOccupancyRate(categories);
        }

        public int getTotalSeats() {
            return totalSeats;
        }

        public int getAvailableSeats() {
            return availableSeats;
        }

        public int getSoldSeats() {
            return soldSeats;
        }

        public double getTotalRevenue() {
            return totalRevenue;
        }

        public double getOccupancyRate() {
            return occupancyRate;
        }
    }
}
