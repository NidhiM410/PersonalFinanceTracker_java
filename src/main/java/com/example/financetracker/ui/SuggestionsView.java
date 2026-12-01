package com.example.financetracker.ui;

import com.example.financetracker.model.Suggestion;
import com.example.financetracker.service.FinanceManager;
import com.example.financetracker.service.SuggestionEngine;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

public class SuggestionsView extends ScrollPane {

    public SuggestionsView(FinanceManager manager) {
        List<Suggestion> suggestions = new SuggestionEngine(manager).generateSuggestions();

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label title = new Label("Suggestions");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        Label subtitle = new Label("Personalized tips based on your income and spending.");
        subtitle.setTextFill(Color.GRAY);

        content.getChildren().addAll(title, subtitle);

        addSection(content, "Warnings", Suggestion.Type.WARNING,
                Color.rgb(192, 57, 43), suggestions);
        addSection(content, "Ways to Improve", Suggestion.Type.IMPROVEMENT,
                Color.rgb(211, 84, 0), suggestions);
        addSection(content, "Savings & Investment Options", Suggestion.Type.SAVINGS_OPTION,
                Color.rgb(41, 128, 185), suggestions);

        Label disclaimer = new Label("These suggestions are general information for awareness only, "
                + "not professional financial advice. Interest rates and rules change from time to "
                + "time, so check the latest details on the official India Post, KSFE, or mutual "
                + "fund websites before investing.");
        disclaimer.setTextFill(Color.GRAY);
        disclaimer.setWrapText(true);
        content.getChildren().add(disclaimer);

        setContent(content);
        setFitToWidth(true);
    }

    private void addSection(VBox content, String heading, Suggestion.Type type,
                            Color color, List<Suggestion> allSuggestions) {
        List<Suggestion> matching = new ArrayList<>();
        for (Suggestion s : allSuggestions) {
            if (s.getType() == type) {
                matching.add(s);
            }
        }
        if (matching.isEmpty()) return; // skip empty sections

        Label headingLabel = new Label(heading);
        headingLabel.setFont(Font.font("System", FontWeight.BOLD, 17));
        headingLabel.setTextFill(color);
        content.getChildren().add(headingLabel);

        for (Suggestion s : matching) {
            content.getChildren().add(createCard(s, color));
        }
    }

    private VBox createCard(Suggestion suggestion, Color color) {
        Label titleLabel = new Label(suggestion.getTitle());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 15));
        titleLabel.setTextFill(color);

        Label messageLabel = new Label(suggestion.getMessage());
        messageLabel.setFont(Font.font(14));
        messageLabel.setWrapText(true);

        VBox card = new VBox(6, titleLabel, messageLabel);
        card.setPadding(new Insets(15));
        card.setBackground(new Background(
                new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
        card.setBorder(new Border(new BorderStroke(color, BorderStrokeStyle.SOLID,
                new CornerRadii(10), new BorderWidths(0, 0, 0, 5))));
        return card;
    }
}
