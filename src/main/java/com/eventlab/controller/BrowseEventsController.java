package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for browsing events (Client view)
 */
public class BrowseEventsController {

    @FXML private TableView<Event> eventsTable;
    @FXML private TableColumn<Event, String> titleColumn;
    @FXML private TableColumn<Event, String> artistColumn;
    @FXML private TableColumn<Event, LocalDate> dateColumn;
    @FXML private TableColumn<Event, String> cityColumn;
    @FXML private TableColumn<Event, String> typeColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> cityFilterCombo;
    @FXML private ComboBox<String> typeFilterCombo;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    @FXML private Button searchButton;
    @FXML private Button filterButton;
    @FXML private Button clearFiltersButton;
    @FXML private Button viewDetailsButton;
    @FXML private Label statusLabel;

    private final EventService eventService;
    private ObservableList<Event> eventsList;

    public BrowseEventsController() {
        this.eventService = new EventService();
        this.eventsList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        System.out.println("🎯 BrowseEventsController initialized");

        setupTableColumns();
        loadAllEvents();
        loadFilters();

        viewDetailsButton.setDisable(true);
        eventsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> viewDetailsButton.setDisable(newSelection == null)
        );
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        artistColumn.setCellValueFactory(new PropertyValueFactory<>("artist"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("eventDate"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Format date
        dateColumn.setCellFactory(col -> new TableCell<Event, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }
            }
        });
    }

    private void loadAllEvents() {
        try {
            List<Event> events = eventService.getAllEvents();
            eventsList.setAll(events);
            eventsTable.setItems(eventsList);
            updateStatus(events.size() + " event(s) available");
        } catch (ValidationException e) {
            showError("Failed to load events: " + e.getMessage());
        }
    }

    private void loadFilters() {
        try {
            // Load cities
            List<String> cities = eventService.getAllCities();
            cityFilterCombo.getItems().clear();
            cityFilterCombo.getItems().add("All Cities");
            cityFilterCombo.getItems().addAll(cities);
            cityFilterCombo.setValue("All Cities");

            // Load types
            typeFilterCombo.getItems().clear();
            typeFilterCombo.getItems().addAll(
                    "All Types", "Concert", "Conference", "Sport",
                    "Theater", "Festival", "Exhibition", "Workshop", "Other"
            );
            typeFilterCombo.setValue("All Types");

        } catch (ValidationException e) {
            showError("Failed to load filters: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadAllEvents();
            return;
        }

        try {
            List<Event> events = eventService.searchEvents(keyword);
            eventsList.setAll(events);
            updateStatus(events.size() + " event(s) found for \"" + keyword + "\"");
        } catch (ValidationException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleFilter() {
        try {
            List<Event> events = eventService.getAllEvents();

            // Filter by city
            String selectedCity = cityFilterCombo.getValue();
            if (selectedCity != null && !selectedCity.equals("All Cities")) {
                events = eventService.filterByCity(selectedCity);
            }

            // Filter by type
            String selectedType = typeFilterCombo.getValue();
            if (selectedType != null && !selectedType.equals("All Types")) {
                final String filterType = selectedType;
                events = events.stream()
                        .filter(e -> e.getType().equals(filterType))
                        .toList();
            }

            // Filter by price range
            String minPriceStr = minPriceField.getText().trim();
            String maxPriceStr = maxPriceField.getText().trim();
            if (!minPriceStr.isEmpty() && !maxPriceStr.isEmpty()) {
                try {
                    Double minPrice = Double.parseDouble(minPriceStr);
                    Double maxPrice = Double.parseDouble(maxPriceStr);
                    events = eventService.filterByPriceRange(minPrice, maxPrice);
                } catch (NumberFormatException e) {
                    showError("Invalid price format");
                    return;
                }
            }

            // Filter by date range
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            if (startDate != null && endDate != null) {
                events = eventService.filterByDateRange(startDate, endDate);
            }

            eventsList.setAll(events);
            updateStatus(events.size() + " event(s) match filters");

        } catch (ValidationException e) {
            showError("Filter failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearFilters() {
        searchField.clear();
        cityFilterCombo.setValue("All Cities");
        typeFilterCombo.setValue("All Types");
        minPriceField.clear();
        maxPriceField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        loadAllEvents();
    }

    @FXML
    private void handleViewDetails() {
        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showError("Please select an event");
            return;
        }

        showEventDetailsDialog(selectedEvent);
    }

    private void showEventDetailsDialog(Event event) {
        try {
            // Get categories for this event
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Event Details");
            alert.setHeaderText(event.getTitle());

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20));

            int row = 0;

            grid.add(new Label("Artist/Speaker:"), 0, row);
            grid.add(new Label(event.getArtist()), 1, row++);

            grid.add(new Label("Date:"), 0, row);
            grid.add(new Label(event.getEventDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))), 1, row++);

            grid.add(new Label("Time:"), 0, row);
            grid.add(new Label(event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"))), 1, row++);

            grid.add(new Label("Type:"), 0, row);
            grid.add(new Label(event.getType()), 1, row++);

            grid.add(new Label("Address:"), 0, row);
            grid.add(new Label(event.getAddress()), 1, row++);

            grid.add(new Label("City:"), 0, row);
            grid.add(new Label(event.getCity()), 1, row++);

            // Show categories
            if (!categories.isEmpty()) {
                grid.add(new Label("Ticket Categories:"), 0, row++);

                for (TicketCategory cat : categories) {
                    String catInfo = String.format("%s: %.2f € (%d seats available)",
                            cat.getTitle(), cat.getPrice(), cat.getAvailableSeats());
                    grid.add(new Label("  • " + catInfo), 0, row++, 2, 1);
                }
            }

            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                grid.add(new Label("Description:"), 0, row++);
                TextArea descArea = new TextArea(event.getDescription());
                descArea.setWrapText(true);
                descArea.setEditable(false);
                descArea.setPrefRowCount(3);
                grid.add(descArea, 0, row++, 2, 1);
            }

            alert.getDialogPane().setContent(grid);
            alert.showAndWait();

        } catch (ValidationException e) {
            showError("Failed to load event details: " + e.getMessage());
        }
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #555;");
    }

    private void showError(String message) {
        statusLabel.setText("❌ " + message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }
}