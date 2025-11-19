package com.eventlab.util;

import java.time.LocalDate;
import java.util.List;

/**
 * Generic event filter with multiple criteria
 */
public class EventFilter {

    private String searchKeyword;
    private String city;
    private String type;
    private Double minPrice;
    private Double maxPrice;
    private LocalDate startDate;
    private LocalDate endDate;

    // Builder pattern for easy construction
    public static class Builder {
        private String searchKeyword;
        private String city;
        private String type;
        private Double minPrice;
        private Double maxPrice;
        private LocalDate startDate;
        private LocalDate endDate;

        public Builder searchKeyword(String keyword) {
            this.searchKeyword = keyword;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder priceRange(Double min, Double max) {
            this.minPrice = min;
            this.maxPrice = max;
            return this;
        }

        public Builder dateRange(LocalDate start, LocalDate end) {
            this.startDate = start;
            this.endDate = end;
            return this;
        }

        public EventFilter build() {
            return new EventFilter(this);
        }
    }

    private EventFilter(Builder builder) {
        this.searchKeyword = builder.searchKeyword;
        this.city = builder.city;
        this.type = builder.type;
        this.minPrice = builder.minPrice;
        this.maxPrice = builder.maxPrice;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
    }

    public EventFilter() {}

    // Getters
    public String getSearchKeyword() { return searchKeyword; }
    public String getCity() { return city; }
    public String getType() { return type; }
    public Double getMinPrice() { return minPrice; }
    public Double getMaxPrice() { return maxPrice; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }

    // Setters
    public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }
    public void setCity(String city) { this.city = city; }
    public void setType(String type) { this.type = type; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    /**
     * Checks if filter has any criteria set
     */
    public boolean isEmpty() {
        return (searchKeyword == null || searchKeyword.trim().isEmpty()) &&
                (city == null || city.trim().isEmpty() || city.equals("All Cities")) &&
                (type == null || type.trim().isEmpty() || type.equals("All Types")) &&
                minPrice == null && maxPrice == null &&
                startDate == null && endDate == null;
    }

    /**
     * Returns a summary of active filters
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder("Filters: ");
        int count = 0;

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            summary.append("keyword='").append(searchKeyword).append("'");
            count++;
        }

        if (city != null && !city.trim().isEmpty() && !city.equals("All Cities")) {
            if (count > 0) summary.append(", ");
            summary.append("city='").append(city).append("'");
            count++;
        }

        if (type != null && !type.trim().isEmpty() && !type.equals("All Types")) {
            if (count > 0) summary.append(", ");
            summary.append("type='").append(type).append("'");
            count++;
        }

        if (minPrice != null && maxPrice != null) {
            if (count > 0) summary.append(", ");
            summary.append("price=").append(minPrice).append("-").append(maxPrice).append("€");
            count++;
        }

        if (startDate != null && endDate != null) {
            if (count > 0) summary.append(", ");
            summary.append("dates=").append(startDate).append(" to ").append(endDate);
            count++;
        }

        return count == 0 ? "No filters applied" : summary.toString();
    }
}