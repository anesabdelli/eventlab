package com.eventlab.util.ui;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/**
 * Builder class for creating event details dialog
 * Separates dialog construction from controller logic
 */
public class EventDetailsDialogBuilder {

    private final EventService eventService;
    private Consumer<Event> onBookAction;

    public EventDetailsDialogBuilder(EventService eventService) {
        this.eventService = eventService;
    }

    public void setOnBookAction(Consumer<Event> onBookAction) {
        this.onBookAction = onBookAction;
    }

    /**
     * Builds and shows event details dialog
     */
    public void showEventDetails(Event event) throws ValidationException {
        List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Event Details");

        VBox content = buildDialogContent(event, categories);
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("dialog-scroll-pane");

        dialog.getDialogPane().setContent(scrollPane);
        configureDialogButtons(dialog, event);

        dialog.showAndWait();
    }

    /**
     * Builds complete dialog content
     */
    private VBox buildDialogContent(Event event, List<TicketCategory> categories) {
        VBox content = new VBox(0);
        content.setPrefWidth(700);

        content.getChildren().addAll(
            buildHeader(event),
            buildBody(event, categories)
        );

        return content;
    }

    /**
     * Builds dialog header section
     */
    private VBox buildHeader(Event event) {
        VBox header = new VBox(15);
        header.setPadding(new Insets(30, 40, 30, 40));
        header.setStyle(EventStyleHelper.createHeaderGradient(
            EventStyleHelper.getTypeColor(event.getType())
        ));

        Label typeBadge = new Label(EventStyleHelper.getTypeEmoji(event.getType()) + " " + event.getType());
        typeBadge.getStyleClass().add("event-details-type-badge");

        Label title = new Label(event.getTitle());
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.getStyleClass().add("event-details-header");
        title.setWrapText(true);

        Label artist = new Label("with " + event.getArtist());
        artist.getStyleClass().add("event-details-artist");

        header.getChildren().addAll(typeBadge, title, artist);
        return header;
    }

    /**
     * Builds dialog body section
     */
    private VBox buildBody(Event event, List<TicketCategory> categories) {
        VBox body = new VBox(25);
        body.setPadding(new Insets(30, 40, 30, 40));

        body.getChildren().add(buildInfoGrid(event));

        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
            body.getChildren().add(buildDescriptionBox(event.getDescription()));
        }

        if (!categories.isEmpty()) {
            body.getChildren().add(buildCategoriesSection(categories));
        }

        return body;
    }

    /**
     * Builds event information grid
     */
    private GridPane buildInfoGrid(Event event) {
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(30);
        infoGrid.setVgap(18);

        int row = 0;
        addInfoRow(infoGrid, row++, "📅", "Date",
            event.getEventDate().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        addInfoRow(infoGrid, row++, "⏰", "Time",
            event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        addInfoRow(infoGrid, row++, "📍", "Location",
            event.getAddress() + ", " + event.getCity());

        return infoGrid;
    }

    /**
     * Adds an info row to the grid
     */
    private void addInfoRow(GridPane grid, int row, String icon, String label, String value) {
        HBox iconBox = new HBox();
        iconBox.setAlignment(Pos.CENTER_LEFT);
        iconBox.setPrefWidth(40);
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("event-details-info-icon");
        iconBox.getChildren().add(iconLabel);

        Label labelText = new Label(label);
        labelText.getStyleClass().add("event-details-info-label");
        labelText.setPrefWidth(80);

        Label valueText = new Label(value);
        valueText.getStyleClass().add("event-details-info-value");
        valueText.setWrapText(true);

        grid.add(iconBox, 0, row);
        grid.add(labelText, 1, row);
        grid.add(valueText, 2, row);
    }

    /**
     * Builds description box
     */
    private VBox buildDescriptionBox(String description) {
        VBox descBox = new VBox(10);
        descBox.getStyleClass().add("description-box");

        Label descTitle = new Label("📝 About this event");
        descTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        descTitle.getStyleClass().add("description-title");

        Label descText = new Label(description);
        descText.setWrapText(true);
        descText.getStyleClass().add("description-text");

        descBox.getChildren().addAll(descTitle, descText);
        return descBox;
    }

    /**
     * Builds ticket categories section
     */
    private VBox buildCategoriesSection(List<TicketCategory> categories) {
        VBox categoriesBox = new VBox(15);

        Label catTitle = new Label("🎫 Available Tickets");
        catTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        catTitle.getStyleClass().add("categories-title");

        categoriesBox.getChildren().add(catTitle);

        for (TicketCategory cat : categories) {
            categoriesBox.getChildren().add(buildCategoryCard(cat));
        }

        return categoriesBox;
    }

    /**
     * Creates a card for a ticket category
     */
    private HBox buildCategoryCard(TicketCategory cat) {
        HBox card = new HBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.getStyleClass().add("category-card");

        VBox leftBox = buildCategoryInfo(cat);
        VBox rightBox = buildCategoryPrice(cat);

        card.getChildren().addAll(leftBox, rightBox);
        return card;
    }

    /**
     * Builds category info section (left side)
     */
    private VBox buildCategoryInfo(TicketCategory cat) {
        VBox leftBox = new VBox(6);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        Label catName = new Label(cat.getTitle());
        catName.setFont(Font.font("System", FontWeight.BOLD, 16));
        catName.getStyleClass().add("category-name");

        int soldSeats = cat.getTotalSeats() - cat.getAvailableSeats();
        double occupancy = cat.getTotalSeats() > 0 ?
                (double) soldSeats / cat.getTotalSeats() * 100 : 0;

        Label seatsInfo = new Label(
                String.format("%d / %d seats available", cat.getAvailableSeats(), cat.getTotalSeats())
        );
        seatsInfo.getStyleClass().add("category-seats-info");

        ProgressBar progressBar = new ProgressBar(occupancy / 100.0);
        progressBar.setPrefWidth(200);
        progressBar.setPrefHeight(6);
        progressBar.getStyleClass().add(EventStyleHelper.getProgressBarClass(cat.getAvailableSeats()));

        leftBox.getChildren().addAll(catName, seatsInfo, progressBar);
        return leftBox;
    }

    /**
     * Builds category price section (right side)
     */
    private VBox buildCategoryPrice(TicketCategory cat) {
        VBox rightBox = new VBox(5);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        Label priceLabel = new Label(EventStyleHelper.formatPrice(cat.getPrice()));
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        priceLabel.getStyleClass().add("category-price");

        Label perTicket = new Label("per ticket");
        perTicket.getStyleClass().add("category-per-ticket");

        rightBox.getChildren().addAll(priceLabel, perTicket);
        return rightBox;
    }

    /**
     * Configures dialog buttons
     */
    private void configureDialogButtons(Dialog<Void> dialog, Event event) {
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);

        ButtonType bookButtonType = new ButtonType("🎫 Book Now", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(0, bookButtonType);

        Button closeButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeButton.getStyleClass().add("dialog-close-button");

        Button bookButton = (Button) dialog.getDialogPane().lookupButton(bookButtonType);
        if (bookButton != null) {
            bookButton.getStyleClass().add("dialog-book-button");
        }

        dialog.setResultConverter(buttonType -> {
            if (buttonType == bookButtonType && onBookAction != null) {
                onBookAction.accept(event);
            }
            return null;
        });
    }
}
