package com.eventlab.controller;

import com.eventlab.model.category.TicketCategory;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Base controller for event forms (create and edit)
 * Contains shared logic for category management and validation
 */
public abstract class BaseEventFormController {

    protected static final String TIME_FORMAT = "HH:mm";
    protected static final String DEFAULT_EVENT_TYPE = "Concert";
    protected static final List<String> EVENT_TYPES = List.of(
            "Concert", "Conference", "Sport", "Theater",
            "Festival", "Exhibition", "Workshop", "Other"
    );

    protected final List<CategoryFormRow> categoryRows = new ArrayList<>();

    /**
     * Adds a new empty category row
     */
    protected void addCategoryRow(VBox categoriesContainer) {
        addCategoryRow(categoriesContainer, null);
    }

    /**
     * Adds a category row with optional existing data
     */
    protected void addCategoryRow(VBox categoriesContainer, TicketCategory existingCategory) {
        VBox categoryBox = new VBox(10);
        categoryBox.getStyleClass().add("category-box");

        // Header with label and delete button
        HBox header = createCategoryHeader(categoryBox, categoriesContainer);
        categoryBox.getChildren().add(header);

        // Form fields
        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField seatsField = new TextField();

        GridPane grid = createCategoryFormGrid(nameField, priceField, seatsField, existingCategory);
        categoryBox.getChildren().add(grid);

        // Store reference
        CategoryFormRow row = new CategoryFormRow(categoryBox, nameField, priceField, seatsField);
        categoryRows.add(row);

        // Add to container
        if (categoriesContainer != null) {
            categoriesContainer.getChildren().add(categoryBox);
        }
    }

    /**
     * Creates the header with category label and delete button
     */
    private HBox createCategoryHeader(VBox categoryBox, VBox categoriesContainer) {
        HBox header = new HBox(10);
        header.getStyleClass().add("category-header");

        Label categoryLabel = new Label("Category " + (categoryRows.size() + 1));
        categoryLabel.getStyleClass().add("category-label");

        Button deleteButton = new Button("🗑️ Delete");
        deleteButton.getStyleClass().add("category-delete-button");
        deleteButton.setOnAction(e -> {
            categoriesContainer.getChildren().remove(categoryBox);
            categoryRows.removeIf(row -> row.container == categoryBox);
            updateCategoryLabels();
        });

        // Show delete button only if not the first/only category
        if (categoryRows.size() > 0) {
            header.getChildren().addAll(categoryLabel, deleteButton);
        } else {
            header.getChildren().add(categoryLabel);
        }

        return header;
    }

    /**
     * Creates the form grid with category fields
     */
    private GridPane createCategoryFormGrid(TextField nameField, TextField priceField, 
                                           TextField seatsField, TicketCategory existingCategory) {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);

        // Category Name
        Label nameLabel = new Label("Category Name *");
        nameLabel.getStyleClass().add("category-field-label");
        nameField.setPromptText("e.g., Standard, VIP");
        if (existingCategory != null) {
            nameField.setText(existingCategory.getTitle());
        }
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 0, 1);

        // Price
        Label priceLabel = new Label("Price (€) *");
        priceLabel.getStyleClass().add("category-field-label");
        priceField.setPromptText("e.g., 50.00");
        if (existingCategory != null) {
            priceField.setText(String.valueOf(existingCategory.getPrice()));
        }
        grid.add(priceLabel, 1, 0);
        grid.add(priceField, 1, 1);

        // Total Seats
        Label seatsLabel = new Label("Total Seats *");
        seatsLabel.getStyleClass().add("category-field-label");
        seatsField.setPromptText("e.g., 100");
        if (existingCategory != null) {
            seatsField.setText(String.valueOf(existingCategory.getTotalSeats()));
        }
        grid.add(seatsLabel, 0, 2);
        grid.add(seatsField, 0, 3);

        return grid;
    }

    /**
     * Updates category labels after deletion
     */
    protected void updateCategoryLabels() {
        for (int i = 0; i < categoryRows.size(); i++) {
            VBox container = categoryRows.get(i).container;
            HBox header = (HBox) container.getChildren().get(0);
            Label label = (Label) header.getChildren().get(0);
            label.setText("Category " + (i + 1));
        }
    }

    /**
     * Parses and validates time string
     */
    protected LocalTime parseTime(String timeStr) throws IllegalArgumentException {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Event time is required");
        }

        try {
            return LocalTime.parse(timeStr.trim(), DateTimeFormatter.ofPattern(TIME_FORMAT));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time format. Use " + TIME_FORMAT + " (e.g., 20:00)");
        }
    }

    /**
     * Validates and parses categories from form rows
     */
    protected List<TicketCategory> validateAndParseCategories() throws IllegalArgumentException {
        if (categoryRows.isEmpty()) {
            throw new IllegalArgumentException("At least one ticket category is required");
        }

        List<TicketCategory> categories = new ArrayList<>();

        for (CategoryFormRow row : categoryRows) {
            String catName = row.nameField.getText().trim();
            String priceStr = row.priceField.getText().trim();
            String seatsStr = row.seatsField.getText().trim();

            if (catName.isEmpty() || priceStr.isEmpty() || seatsStr.isEmpty()) {
                throw new IllegalArgumentException("All category fields are required");
            }

            try {
                Double price = Double.parseDouble(priceStr);
                Integer seats = Integer.parseInt(seatsStr);

                if (price <= 0 || seats <= 0) {
                    throw new IllegalArgumentException("Price and seats must be greater than 0 in category: " + catName);
                }

                TicketCategory category = new TicketCategory(null, catName, price, seats, seats);
                categories.add(category);

            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid price or seats format in category: " + catName);
            }
        }

        return categories;
    }

    /**
     * Validates required fields are not empty
     */
    protected void validateRequiredFields(String title, String artist, Object eventDate,
                                         String address, String city) throws IllegalArgumentException {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Event title is required");
        }
        if (artist == null || artist.trim().isEmpty()) {
            throw new IllegalArgumentException("Artist/Speaker name is required");
        }
        if (eventDate == null) {
            throw new IllegalArgumentException("Event date is required");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address is required");
        }
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City is required");
        }
    }

    /**
     * Inner class to hold category form fields
     */
    protected static class CategoryFormRow {
        VBox container;
        TextField nameField;
        TextField priceField;
        TextField seatsField;

        CategoryFormRow(VBox container, TextField nameField, TextField priceField, TextField seatsField) {
            this.container = container;
            this.nameField = nameField;
            this.priceField = priceField;
            this.seatsField = seatsField;
        }
    }
}
