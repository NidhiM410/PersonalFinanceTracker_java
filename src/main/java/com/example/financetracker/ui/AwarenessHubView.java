package com.example.financetracker.ui;

import com.example.financetracker.model.AwarenessTopic;
import com.example.financetracker.service.AwarenessContent;
import javafx.geometry.Insets;
import javafx.scene.control.Accordion;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class AwarenessHubView extends VBox {

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final Label resultsLabel = new Label();
    private final Accordion accordion = new Accordion();

    public AwarenessHubView() {
        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Financial Awareness Hub");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        Label subtitle = new Label("Learn about savings schemes, investments, and staying safe with money. "
                + "Click a topic to read more.");
        subtitle.setTextFill(Color.GRAY);
        subtitle.setWrapText(true);

        // --- Search and filter ---
        searchField.setPromptText("Search, e.g. PPF, fraud, insurance");
        searchField.setPrefWidth(320);

        categoryBox.getItems().addAll(AwarenessContent.getCategories());
        categoryBox.setValue(AwarenessContent.ALL_CATEGORIES);

        HBox filters = new HBox(10, searchField, categoryBox);

        // Update the list every time the search text or category changes
        searchField.textProperty().addListener((observable, oldText, newText) -> updateList());
        categoryBox.setOnAction(e -> updateList());

        resultsLabel.setTextFill(Color.GRAY);

        // --- Topic list ---
        ScrollPane scroll = new ScrollPane(accordion);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label disclaimer = new Label("This information is for general awareness only, not financial advice. "
                + "Interest rates and rules change over time (small savings rates are revised every "
                + "quarter), so always check the official website before investing.");
        disclaimer.setTextFill(Color.GRAY);
        disclaimer.setWrapText(true);

        getChildren().addAll(title, subtitle, filters, resultsLabel, scroll, disclaimer);
        updateList();
    }

    private void updateList() {
        List<AwarenessTopic> results =
                AwarenessContent.search(searchField.getText(), categoryBox.getValue());

        accordion.getPanes().clear();
        for (AwarenessTopic topic : results) {
            accordion.getPanes().add(createTopicPane(topic));
        }

        if (results.isEmpty()) {
            resultsLabel.setText("No topics found. Try a different word or category.");
        } else if (results.size() == 1) {
            resultsLabel.setText("1 topic found");
        } else {
            resultsLabel.setText(results.size() + " topics found");
        }
    }

    private TitledPane createTopicPane(AwarenessTopic topic) {
        Label categoryLabel = new Label(topic.getCategory());
        categoryLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        categoryLabel.setTextFill(Color.rgb(41, 128, 185));

        Label summaryLabel = new Label(topic.getSummary());
        summaryLabel.setFont(Font.font(14));
        summaryLabel.setWrapText(true);

        Label pointsHeading = new Label("Key points:");
        pointsHeading.setFont(Font.font("System", FontWeight.BOLD, 14));

        VBox pointsBox = new VBox(5);
        for (String point : topic.getKeyPoints()) {
            Label pointLabel = new Label("•  " + point);
            pointLabel.setFont(Font.font(14));
            pointLabel.setWrapText(true);
            pointsBox.getChildren().add(pointLabel);
        }

        Label sourceLabel = new Label("Official source: " + topic.getSource());
        sourceLabel.setTextFill(Color.GRAY);

        VBox content = new VBox(10, categoryLabel, summaryLabel, pointsHeading, pointsBox, sourceLabel);
        content.setPadding(new Insets(10));

        TitledPane pane = new TitledPane(topic.getTitle(), content);
        pane.setFont(Font.font("System", FontWeight.BOLD, 14));
        return pane;
    }
}