package com.example.financetracker.ui;

import com.example.financetracker.model.SavingsGoal;
import com.example.financetracker.service.FinanceManager;
import com.example.financetracker.service.SavingsPredictor;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SavingsGoalView extends ScrollPane {

    private final FinanceManager manager;
    private final SavingsPredictor predictor;
    private final Label messageLabel = new Label();

    public SavingsGoalView(FinanceManager manager) {
        this.manager = manager;
        this.predictor = new SavingsPredictor(manager);
        setFitToWidth(true);
        refresh();
    }

    // Rebuilds the whole page (called again after any change)
    private void refresh() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label title = new Label("Savings Goal");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        content.getChildren().addAll(title, buildGoalForm(), messageLabel);

        SavingsGoal goal = manager.getGoal();
        if (goal != null) {
            content.getChildren().addAll(buildProgressCard(goal), buildPredictionCard(goal));
            if (goal.getRemainingAmount() > 0) {
                content.getChildren().add(buildPlanCard(goal));
            }
        }

        setContent(content);
    }

    // ---------- SET / UPDATE GOAL ----------

    private Node buildGoalForm() {
        SavingsGoal goal = manager.getGoal();

        TextField nameField = new TextField();
        nameField.setPromptText("e.g. New Laptop");
        TextField targetField = new TextField();
        targetField.setPromptText("e.g. 50000");
        TextField currentField = new TextField();
        currentField.setPromptText("e.g. 5000 (optional)");

        if (goal != null) {
            nameField.setText(goal.getGoalName());
            targetField.setText(plainNumber(goal.getTargetAmount()));
            currentField.setText(plainNumber(goal.getCurrentSavings()));
        }

        Button saveButton = new Button(goal == null ? "Save Goal" : "Update Goal");
        saveButton.setOnAction(e ->
                saveGoal(nameField.getText(), targetField.getText(), currentField.getText()));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Goal name:"), nameField);
        form.addRow(1, new Label("Target amount (Rs.):"), targetField);
        form.addRow(2, new Label("Already saved (Rs.):"), currentField);
        form.add(saveButton, 1, 3);

        return card(new VBox(12, heading("Set Your Goal"), form));
    }

    private void saveGoal(String name, String targetText, String currentText) {
        if (name.isBlank()) {
            showError("Please enter a name for your goal.");
            return;
        }

        double target;
        try {
            target = Double.parseDouble(targetText.trim());
        } catch (NumberFormatException e) {
            showError("Target amount must be a number, like 50000.");
            return;
        }
        if (target <= 0) {
            showError("Target amount must be greater than zero.");
            return;
        }

        double current = 0;
        if (!currentText.isBlank()) {
            try {
                current = Double.parseDouble(currentText.trim());
            } catch (NumberFormatException e) {
                showError("Already saved must be a number, like 5000.");
                return;
            }
            if (current < 0) {
                showError("Already saved cannot be negative.");
                return;
            }
        }

        manager.setGoal(new SavingsGoal(name.trim(), target, current));
        showSuccess("Goal saved!");
        refresh();
    }

    // ---------- PROGRESS ----------

    private Node buildProgressCard(SavingsGoal goal) {
        Label nameLabel = new Label(goal.getGoalName());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        Label amountsLabel = new Label(money(goal.getCurrentSavings()) + " saved of "
                + money(goal.getTargetAmount()));
        amountsLabel.setFont(Font.font(14));

        ProgressBar bar = new ProgressBar(goal.getProgressPercentage() / 100);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(22);

        Label percentLabel = new Label(String.format("%.1f%% complete", goal.getProgressPercentage())
                + "  |  " + money(goal.getRemainingAmount()) + " to go");

        VBox box = new VBox(10, heading("Your Progress"), nameLabel, amountsLabel, bar, percentLabel);

        if (goal.getRemainingAmount() <= 0) {
            Label done = new Label("Congratulations! You have reached your goal!");
            done.setFont(Font.font("System", FontWeight.BOLD, 15));
            done.setTextFill(Color.rgb(39, 174, 96));
            box.getChildren().add(done);
        } else {
            TextField addField = new TextField();
            addField.setPromptText("Amount saved, e.g. 2000");
            Button addButton = new Button("Add to Savings");
            addButton.setOnAction(e -> addToSavings(goal, addField.getText()));
            box.getChildren().add(new HBox(10, addField, addButton));
        }

        return card(box);
    }

    private void addToSavings(SavingsGoal goal, String amountText) {
        double amount;
        try {
            amount = Double.parseDouble(amountText.trim());
        } catch (NumberFormatException e) {
            showError("Please enter a valid amount to add.");
            return;
        }
        if (amount <= 0) {
            showError("Amount must be greater than zero.");
            return;
        }

        goal.setCurrentSavings(goal.getCurrentSavings() + amount);
        manager.setGoal(goal); // saves to file
        showSuccess("Added " + money(amount) + " to your savings!");
        refresh();
    }

    // ---------- PREDICTION ----------

    private Node buildPredictionCard(SavingsGoal goal) {
        double average = predictor.getAverageMonthlySavings();

        Label averageLabel = new Label("Your average monthly savings: " + money(average));
        averageLabel.setFont(Font.font(14));
        if (average <= 0) averageLabel.setTextFill(Color.rgb(192, 57, 43));

        Label result = new Label();
        result.setFont(Font.font("System", FontWeight.BOLD, 15));
        result.setWrapText(true);

        if (goal.getRemainingAmount() <= 0) {
            result.setText("You've already reached this goal! Set a new one above.");
            result.setTextFill(Color.rgb(39, 174, 96));
        } else if (average <= 0) {
            result.setText("Right now you are not saving money each month, so this goal can't be "
                    + "reached at the current rate. Check the Suggestions page for ways to cut expenses.");
            result.setTextFill(Color.rgb(192, 57, 43));
        } else {
            int months = predictor.getMonthsToGoal(goal);
            YearMonth finish = predictor.getEstimatedCompletionMonth(goal);
            String finishText = finish.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));

            result.setText("At your current rate, you will reach your goal in about "
                    + SavingsPredictor.formatDuration(months) + " (around " + finishText + ").");
            result.setTextFill(Color.rgb(41, 128, 185));
        }

        Label note = new Label("Based on your income minus expenses for each month you have recorded.");
        note.setTextFill(Color.GRAY);
        note.setWrapText(true);

        return card(new VBox(10, heading("Prediction"), averageLabel, result, note));
    }

    // ---------- PLAN ----------

    private Node buildPlanCard(SavingsGoal goal) {
        double average = predictor.getAverageMonthlySavings();

        Label intro = new Label("How much you would need to save each month to finish in:");
        intro.setTextFill(Color.GRAY);

        VBox box = new VBox(8, heading("Choose Your Own Timeline"), intro);

        int[] plans = {3, 6, 12, 24};
        for (int months : plans) {
            double needed = predictor.getRequiredMonthlySaving(goal, months);

            Label planLabel = new Label(SavingsPredictor.formatDuration(months)
                    + ":  save " + money(needed) + " per month");
            planLabel.setFont(Font.font(14));

            Label compareLabel = new Label();
            compareLabel.setFont(Font.font(13));
            if (average > 0 && needed <= average) {
                compareLabel.setText("(you're already saving enough for this)");
                compareLabel.setTextFill(Color.rgb(39, 174, 96));
            } else {
                double extra = needed - Math.max(average, 0);
                compareLabel.setText("(" + money(extra) + " more per month than you save now)");
                compareLabel.setTextFill(Color.rgb(211, 84, 0));
            }

            box.getChildren().add(new HBox(10, planLabel, compareLabel));
        }

        return card(box);
    }

    // ---------- HELPERS ----------

    private Label heading(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 16));
        return label;
    }

    private VBox card(Node content) {
        VBox card = new VBox(content);
        card.setPadding(new Insets(15));
        card.setBackground(new Background(
                new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
        return card;
    }

    private void showError(String message) {
        messageLabel.setTextFill(Color.RED);
        messageLabel.setText(message);
    }

    private void showSuccess(String message) {
        messageLabel.setTextFill(Color.GREEN);
        messageLabel.setText(message);
    }

    private String money(double amount) {
        return String.format("Rs. %,.2f", amount);
    }

    // Shows 50000 instead of 50000.0 in the text fields
    private String plainNumber(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}