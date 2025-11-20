package com.eventlab.service;

import com.eventlab.dao.EventDAO;
import com.eventlab.dao.CategoryDAO;
import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.util.EventFilter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for Event operations
 * Contains business logic and validation
 */
public class EventService {

    private final EventDAO eventDAO;
    private final CategoryDAO categoryDAO;

    public EventService() {
        this.eventDAO = new EventDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Creates a new event with ticket categories
     */
    public Event createEventWithCategories(String title, String artist, LocalDate eventDate,
                                           LocalTime eventTime, String address, String city,
                                           String description, String type, Long organizerId,
                                           List<TicketCategory> categories) throws ValidationException {

        // Validate event data
        validateEventData(title, artist, eventDate, eventTime, address, city, type);

        // Validate categories
        if (categories == null || categories.isEmpty()) {
            throw new ValidationException("At least one ticket category is required");
        }

        try {
            // Create event (latitude and longitude set to default Paris coordinates)
            Event event = new Event(title, artist, eventDate, eventTime, address, city,
                    48.8566, 2.3522, description, type, organizerId);

            event = eventDAO.createEvent(event);

            // Create categories
            for (TicketCategory category : categories) {
                category.setEventId(event.getEventId());
                categoryDAO.createCategory(category);
            }

            System.out.println("✅ Event created with " + categories.size() + " categories");
            return event;

        } catch (SQLException e) {
            throw new ValidationException("Failed to create event: " + e.getMessage());
        }
    }

    /**
     * Updates an existing event (without categories)
     */
    public void updateEvent(Event event) throws ValidationException {
        if (event.getEventId() == null) {
            throw new ValidationException("Event ID is required for update");
        }

        validateEventData(event.getTitle(), event.getArtist(), event.getEventDate(),
                event.getEventTime(), event.getAddress(), event.getCity(), event.getType());

        try {
            eventDAO.updateEvent(event);
            System.out.println("✅ Event updated successfully");
        } catch (SQLException e) {
            throw new ValidationException("Failed to update event: " + e.getMessage());
        }
    }

    /**
     * Updates event with new categories
     */
    public void updateEventWithCategories(Event event, List<TicketCategory> categories) throws ValidationException {
        if (event.getEventId() == null) {
            throw new ValidationException("Event ID is required for update");
        }

        validateEventData(event.getTitle(), event.getArtist(), event.getEventDate(),
                event.getEventTime(), event.getAddress(), event.getCity(), event.getType());

        if (categories == null || categories.isEmpty()) {
            throw new ValidationException("At least one ticket category is required");
        }

        try {
            // Update event
            eventDAO.updateEvent(event);

            // Delete old categories
            categoryDAO.deleteCategoriesByEvent(event.getEventId());

            // Create new categories
            for (TicketCategory category : categories) {
                category.setEventId(event.getEventId());
                categoryDAO.createCategory(category);
            }

            System.out.println("✅ Event and categories updated successfully");

        } catch (SQLException e) {
            throw new ValidationException("Failed to update event: " + e.getMessage());
        }
    }

    /**
     * Deletes an event and all its categories
     */
    public void deleteEvent(Long eventId) throws ValidationException {
        if (eventId == null) {
            throw new ValidationException("Event ID is required");
        }

        try {
            // Delete categories first (foreign key constraint)
            categoryDAO.deleteCategoriesByEvent(eventId);

            // Delete event
            eventDAO.deleteEvent(eventId);

            System.out.println("✅ Event and categories deleted");

        } catch (SQLException e) {
            throw new ValidationException("Failed to delete event: " + e.getMessage());
        }
    }

    /**
     * Gets all events
     */
    public List<Event> getAllEvents() throws ValidationException {
        try {
            return eventDAO.getAllEvents();
        } catch (SQLException e) {
            throw new ValidationException("Failed to retrieve events: " + e.getMessage());
        }
    }

    /**
     * Gets event by ID
     */
    public Event getEventById(Long eventId) throws ValidationException {
        if (eventId == null) {
            throw new ValidationException("Event ID is required");
        }

        try {
            Event event = eventDAO.getEventById(eventId);
            if (event == null) {
                throw new ValidationException("Event not found");
            }
            return event;
        } catch (SQLException e) {
            throw new ValidationException("Failed to retrieve event: " + e.getMessage());
        }
    }

    /**
     * Gets all events by organizer
     */
    public List<Event> getEventsByOrganizer(Long organizerId) throws ValidationException {
        if (organizerId == null) {
            throw new ValidationException("Organizer ID is required");
        }

        try {
            return eventDAO.getEventsByOrganizer(organizerId);
        } catch (SQLException e) {
            throw new ValidationException("Failed to retrieve events: " + e.getMessage());
        }
    }

    /**
     * Gets all categories for an event
     */
    public List<TicketCategory> getCategoriesByEvent(Long eventId) throws ValidationException {
        if (eventId == null) {
            throw new ValidationException("Event ID is required");
        }

        try {
            return categoryDAO.getCategoriesByEvent(eventId);
        } catch (SQLException e) {
            throw new ValidationException("Failed to retrieve categories: " + e.getMessage());
        }
    }

    /**
     * Gets a category by ID
     */
    public TicketCategory getCategoryById(Long categoryId) throws ValidationException {
        if (categoryId == null) {
            throw new ValidationException("Category ID is required");
        }

        try {
            TicketCategory category = categoryDAO.getCategoryById(categoryId);
            if (category == null) {
                throw new ValidationException("Category not found");
            }
            return category;
        } catch (SQLException e) {
            throw new ValidationException("Failed to retrieve category: " + e.getMessage());
        }
    }

    /**
     * Searches events by keyword
     */
    public List<Event> searchEvents(String keyword) throws ValidationException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllEvents();
        }

        try {
            return eventDAO.searchEvents(keyword.trim());
        } catch (SQLException e) {
            throw new ValidationException("Failed to search events: " + e.getMessage());
        }
    }

    /**
     * Gets all unique cities
     */
    public List<String> getAllCities() throws ValidationException {
        try {
            return eventDAO.getAllCities();
        } catch (SQLException e) {
            throw new ValidationException("Failed to retrieve cities: " + e.getMessage());
        }
    }

    /**
     * Filters events by city
     */
    public List<Event> filterByCity(String city) throws ValidationException {
        if (city == null || city.trim().isEmpty()) {
            return getAllEvents();
        }

        try {
            return eventDAO.filterByCity(city.trim());
        } catch (SQLException e) {
            throw new ValidationException("Failed to filter by city: " + e.getMessage());
        }
    }

    /**
     * Filters events by price range (based on minimum category price)
     */
    public List<Event> filterByPriceRange(Double minPrice, Double maxPrice) throws ValidationException {
        if (minPrice == null || maxPrice == null) {
            throw new ValidationException("Min and max price are required");
        }

        if (minPrice < 0 || maxPrice < 0) {
            throw new ValidationException("Price cannot be negative");
        }

        if (minPrice > maxPrice) {
            throw new ValidationException("Min price cannot be greater than max price");
        }

        try {
            // Get all events
            List<Event> allEvents = eventDAO.getAllEvents();
            List<Event> filtered = new ArrayList<>();

            // Filter by checking if any category falls in price range
            for (Event event : allEvents) {
                List<TicketCategory> categories = categoryDAO.getCategoriesByEvent(event.getEventId());

                boolean hasMatchingCategory = categories.stream()
                        .anyMatch(cat -> cat.getPrice() >= minPrice && cat.getPrice() <= maxPrice);

                if (hasMatchingCategory) {
                    filtered.add(event);
                }
            }

            return filtered;

        } catch (SQLException e) {
            throw new ValidationException("Failed to filter by price: " + e.getMessage());
        }
    }

    /**
     * Filters events by date range
     */
    public List<Event> filterByDateRange(LocalDate startDate, LocalDate endDate) throws ValidationException {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }

        try {
            return eventDAO.filterByDateRange(startDate, endDate);
        } catch (SQLException e) {
            throw new ValidationException("Failed to filter by date: " + e.getMessage());
        }
    }

    /**
     * ✅ GENERIC FILTER METHOD
     * Filters events using a generic EventFilter with multiple criteria
     * This is the BEST way to filter - all criteria in one method!
     */
    public List<Event> filterEvents(EventFilter filter) throws ValidationException {
        if (filter == null || filter.isEmpty()) {
            return getAllEvents();
        }

        try {
            List<Event> events = eventDAO.getAllEvents();

            // Apply search keyword filter
            if (filter.getSearchKeyword() != null && !filter.getSearchKeyword().trim().isEmpty()) {
                String keyword = filter.getSearchKeyword().toLowerCase();
                events = events.stream()
                        .filter(e -> e.getTitle().toLowerCase().contains(keyword) ||
                                e.getArtist().toLowerCase().contains(keyword) ||
                                e.getCity().toLowerCase().contains(keyword))
                        .toList();
            }

            // Apply city filter
            if (filter.getCity() != null && !filter.getCity().trim().isEmpty()
                    && !filter.getCity().equals("All Cities")) {
                String city = filter.getCity().toLowerCase();
                events = events.stream()
                        .filter(e -> e.getCity().toLowerCase().equals(city))
                        .toList();
            }

            // Apply type filter
            if (filter.getType() != null && !filter.getType().trim().isEmpty()
                    && !filter.getType().equals("All Types")) {
                String type = filter.getType();
                events = events.stream()
                        .filter(e -> e.getType().equals(type))
                        .toList();
            }

            // Apply price range filter (check categories)
            if (filter.getMinPrice() != null && filter.getMaxPrice() != null) {
                List<Event> filteredByPrice = new ArrayList<>();
                for (Event event : events) {
                    List<TicketCategory> categories = categoryDAO.getCategoriesByEvent(event.getEventId());
                    boolean hasMatchingCategory = categories.stream()
                            .anyMatch(cat -> cat.getPrice() >= filter.getMinPrice() &&
                                    cat.getPrice() <= filter.getMaxPrice());
                    if (hasMatchingCategory) {
                        filteredByPrice.add(event);
                    }
                }
                events = filteredByPrice;
            }

            // Apply date range filter
            if (filter.getStartDate() != null && filter.getEndDate() != null) {
                LocalDate start = filter.getStartDate();
                LocalDate end = filter.getEndDate();
                events = events.stream()
                        .filter(e -> !e.getEventDate().isBefore(start) && !e.getEventDate().isAfter(end))
                        .toList();
            }

            System.out.println("✅ " + filter.getSummary() + " → " + events.size() + " events found");

            return events;

        } catch (SQLException e) {
            throw new ValidationException("Failed to filter events: " + e.getMessage());
        }
    }

    /**
     * Validates event data
     */
    private void validateEventData(String title, String artist, LocalDate eventDate,
                                   LocalTime eventTime, String address, String city,
                                   String type) throws ValidationException {

        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Title is required");
        }

        if (title.length() > 200) {
            throw new ValidationException("Title cannot exceed 200 characters");
        }

        if (artist == null || artist.trim().isEmpty()) {
            throw new ValidationException("Artist/Speaker is required");
        }

        if (eventDate == null) {
            throw new ValidationException("Event date is required");
        }

        if (eventDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Event date cannot be in the past");
        }

        if (eventTime == null) {
            throw new ValidationException("Event time is required");
        }

        if (address == null || address.trim().isEmpty()) {
            throw new ValidationException("Address is required");
        }

        if (city == null || city.trim().isEmpty()) {
            throw new ValidationException("City is required");
        }

        if (type == null || type.trim().isEmpty()) {
            throw new ValidationException("Event type is required");
        }
    }
}