package com.eventlab.util.ui;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.event.IEvent;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import com.eventlab.util.EventStatsCalculator;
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
 * Builder class for creating management event cards
 * Displays events with statistics and management actions
 */
public class ManageEventCardBuilder {

    private final EventService eventService;
    private Consumer<IEvent> onViewCategories;
    private Consumer<IEvent> onEdit;
    private Consumer<IEvent> onDelete;

    public ManageEventCardBuilder(EventService eventService) {
        this.eventService = eventService;
    }

    public void setOnViewCategories(Consumer<IEvent> onViewCategories) {
        this.onViewCategories = onViewCategories;
    }

    public void setOnEdit(Consumer<IEvent> onEdit) {
        this.onEdit = onEdit;
    }

    public void setOnDelete(Consumer<IEvent> onDelete) {
        this.onDelete = onDelete;
    }

    /**
     * Creates a management card for an event with statistics and actions
     */
    public VBox buildEventCard(IEvent event) {
        VBox card = new VBox(12);
        card.setPrefWidth(340);
        card.setMinHeight(320);
        card.getStyleClass().add("manage-event-card");
        card.setPadding(new Insets(20));

        card.getChildren().addAll(
            createHeader(event),
            createTitle(event),
            createArtist(event),
            createDateTime(event),
            createLocation(event)
        );

        // Add statistics if categories exist
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());
            card.getChildren().addAll(
                createSeparator(),
                createStatsBox(categories)
            );
        } catch (ValidationException e) {
            // Silent fail - no stats
        }

        // Add spacer and action buttons
        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);
        card.getChildren().addAll(bottomSpacer, createActionButtons(event));

        return card;
    }

    /**
     * Creates header with Event ID and Type Badge
     */
    private HBox createHeader(IEvent event) {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("#" + event.getEventId());
        idLabel.getStyleClass().add("event-id-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label typeBadge = new Label(
            EventStyleHelper.getTypeEmoji(event.getType()) + " " + event.getType()
        );
        typeBadge.getStyleClass().addAll(
            "manage-type-badge",
            "manage-type-badge-" + event.getType().toLowerCase()
        );

        header.getChildren().addAll(idLabel, spacer, typeBadge);
        return header;
    }

    /**
     * Creates title label
     */
    private Label createTitle(IEvent event) {
        Label title = new Label(event.getTitle());
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.getStyleClass().add("manage-event-title");
        title.setWrapText(true);
        title.setMaxWidth(300);
        return title;
    }

    /**
     * Creates artist label
     */
    private Label createArtist(IEvent event) {
        Label artist = new Label("🎤 " + event.getArtist());
        artist.getStyleClass().add("manage-event-artist");
        artist.setWrapText(true);
        return artist;
    }

    /**
     * Creates date and time label
     */
    private Label createDateTime(IEvent event) {
        String dateStr = event.getEventDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String timeStr = event.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        Label dateTime = new Label("📅 " + dateStr + " • ⏰ " + timeStr);
        dateTime.getStyleClass().add("manage-event-datetime");
        return dateTime;
    }

    /**
     * Creates location label
     */
    private Label createLocation(IEvent event) {
        Label location = new Label("📍 " + event.getCity());
        location.getStyleClass().add("manage-event-location");
        return location;
    }

    /**
     * Creates separator
     */
    private Separator createSeparator() {
        Separator separator = new Separator();
        separator.setPadding(new Insets(8, 0, 8, 0));
        return separator;
    }

    /**
     * Creates statistics box
     */
    private VBox createStatsBox(List<TicketCategory> categories) {
        VBox statsBox = new VBox(8);
        statsBox.getStyleClass().add("manage-stats-box");

        if (categories.isEmpty()) {
            Label noCatLabel = new Label("⚠️ No categories defined");
            noCatLabel.getStyleClass().add("manage-no-categories-label");
            statsBox.getChildren().add(noCatLabel);
        } else {
            EventStatsCalculator.EventStats stats = new EventStatsCalculator.EventStats(categories);

            // Sold tickets
            Label soldLabel = new Label(String.format(
                "🎫 Sold: %d / %d tickets",
                stats.getSoldSeats(),
                stats.getTotalSeats()
            ));
            soldLabel.getStyleClass().add("manage-sold-label");

            // Progress bar
            ProgressBar progressBar = new ProgressBar(stats.getOccupancyRate());
            progressBar.setPrefWidth(280);
            progressBar.getStyleClass().add("manage-progress-bar");

            // Revenue
            Label revenueLabel = new Label(
                String.format("💰 Revenue: %.2f €", stats.getTotalRevenue())
            );
            revenueLabel.getStyleClass().add("manage-revenue-label");

            // Categories count
            Label categoriesLabel = new Label("📂 " + categories.size() + " categories");
            categoriesLabel.getStyleClass().add("manage-categories-label");

            statsBox.getChildren().addAll(soldLabel, progressBar, revenueLabel, categoriesLabel);
        }

        return statsBox;
    }

    /**
     * Creates action buttons
     */
    private HBox createActionButtons(IEvent event) {
        HBox actionButtons = new HBox(8);
        actionButtons.setAlignment(Pos.CENTER);

        // View Categories Button
        Button viewCatBtn = new Button("📊");
        viewCatBtn.setTooltip(new Tooltip("View Categories"));
        viewCatBtn.getStyleClass().addAll("manage-action-button", "manage-view-categories-button");
        viewCatBtn.setOnAction(e -> {
            if (onViewCategories != null) {
                onViewCategories.accept(event);
            }
        });

        // Edit Button
        Button editBtn = new Button("✏️");
        editBtn.setTooltip(new Tooltip("Edit Event"));
        editBtn.getStyleClass().addAll("manage-action-button", "manage-edit-button");
        editBtn.setOnAction(e -> {
            if (onEdit != null) {
                onEdit.accept(event);
            }
        });

        // Delete Button
        Button deleteBtn = new Button("🗑️");
        deleteBtn.setTooltip(new Tooltip("Delete Event"));
        deleteBtn.getStyleClass().addAll("manage-action-button", "manage-delete-button");
        deleteBtn.setOnAction(e -> {
            if (onDelete != null) {
                onDelete.accept(event);
            }
        });

        actionButtons.getChildren().addAll(viewCatBtn, editBtn, deleteBtn);
        return actionButtons;
    }

    /**
     * Creates empty state view when no events found
     */
    public VBox buildEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(60));
        emptyBox.getStyleClass().add("manage-empty-box");

        Label emptyIcon = new Label("📋");
        emptyIcon.getStyleClass().add("empty-icon");

        Label emptyLabel = new Label("No events yet");
        emptyLabel.getStyleClass().add("empty-label");

        Label emptySubLabel = new Label("Create your first event to get started!");
        emptySubLabel.getStyleClass().add("empty-sublabel");

        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptySubLabel);
        return emptyBox;
    }
}
