package com.eventlab.util;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.IEvent;
import com.eventlab.service.EventService;

import java.time.LocalDate;
import java.util.List;

/**
 * Service class for filtering events
 * Centralizes all filter logic
 */
public class EventFilterService {

    private final EventService eventService;

    public EventFilterService(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Applies all filters to get filtered event list
     */
    public List<IEvent> applyFilters(FilterCriteria criteria) throws ValidationException {
        List<IEvent> events = eventService.getAllEvents();

        // Apply city filter
        if (criteria.getCity() != null && !criteria.getCity().equals("All Cities")) {
            final String filterCity = criteria.getCity();
            events = events.stream()
                    .filter(e -> e.getCity().equals(filterCity))
                    .toList();
        }

        // Apply type filter
        if (criteria.getType() != null && !criteria.getType().equals("All Types")) {
            final String filterType = criteria.getType();
            events = events.stream()
                    .filter(e -> e.getType().equals(filterType))
                    .toList();
        }

        // Apply price filter (min and/or max)
        if (criteria.getMinPrice() != null || criteria.getMaxPrice() != null) {
            final Double minPrice = criteria.getMinPrice();
            final Double maxPrice = criteria.getMaxPrice();
            events = events.stream()
                    .filter(e -> {
                        try {
                            double eventMinPrice = EventStatsCalculator.calculateMinPrice(
                                eventService.getCategoriesByEvent(e.getEventId())
                            );
                            // If only min is set
                            if (minPrice != null && maxPrice == null) {
                                return eventMinPrice >= minPrice;
                            }
                            // If only max is set
                            if (minPrice == null && maxPrice != null) {
                                return eventMinPrice <= maxPrice;
                            }
                            // If both are set
                            return eventMinPrice >= minPrice && eventMinPrice <= maxPrice;
                        } catch (Exception ex) {
                            return false;
                        }
                    })
                    .toList();
        }

        // Apply date filter (start and/or end)
        if (criteria.getStartDate() != null || criteria.getEndDate() != null) {
            final LocalDate startDate = criteria.getStartDate();
            final LocalDate endDate = criteria.getEndDate();
            events = events.stream()
                    .filter(e -> {
                        LocalDate eventDate = e.getEventDate();
                        // If only start date is set
                        if (startDate != null && endDate == null) {
                            return !eventDate.isBefore(startDate);
                        }
                        // If only end date is set
                        if (startDate == null && endDate != null) {
                            return !eventDate.isAfter(endDate);
                        }
                        // If both are set
                        return !eventDate.isBefore(startDate) && !eventDate.isAfter(endDate);
                    })
                    .toList();
        }

        return events;
    }

    /**
     * Searches events by keyword
     */
    public List<IEvent> searchEvents(String keyword) throws ValidationException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return eventService.getAllEvents();
        }
        return eventService.searchEvents(keyword.trim());
    }

    /**
     * Gets all available cities for filter
     */
    public List<String> getAllCities() throws ValidationException {
        return eventService.getAllCities();
    }

    /**
     * Gets all available event types
     */
    public List<String> getAllTypes() {
        return List.of("All Types", "Concert", "Conference", "Sport",
                "Theater", "Festival", "Exhibition", "Workshop", "Other");
    }

    /**
     * Filter criteria holder class
     */
    public static class FilterCriteria {
        private String city;
        private String type;
        private Double minPrice;
        private Double maxPrice;
        private LocalDate startDate;
        private LocalDate endDate;

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Double getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(Double minPrice) {
            this.minPrice = minPrice;
        }

        public Double getMaxPrice() {
            return maxPrice;
        }

        public void setMaxPrice(Double maxPrice) {
            this.maxPrice = maxPrice;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }

        public boolean hasValidPriceRange() {
            return minPrice != null || maxPrice != null;
        }

        public boolean hasValidDateRange() {
            return startDate != null || endDate != null;
        }

        /**
         * Parses price string to double
         */
        public static Double parsePrice(String priceStr) {
            if (priceStr == null || priceStr.trim().isEmpty()) {
                return null;
            }
            try {
                return Double.parseDouble(priceStr.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }
}
