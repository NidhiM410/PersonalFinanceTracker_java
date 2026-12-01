package com.example.financetracker;

import com.example.financetracker.service.FinanceManager;
import com.example.financetracker.ui.AnalysisView;
import com.example.financetracker.ui.AwarenessHubView;
import com.example.financetracker.ui.DashboardView;
import com.example.financetracker.ui.SavingsGoalView;
import com.example.financetracker.ui.SuggestionsView;
import com.example.financetracker.ui.TransactionsView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class FinanceTrackerApp extends Application {

    private final FinanceManager manager = new FinanceManager();
    private final BorderPane root = new BorderPane();
    private final ToggleGroup navGroup = new ToggleGroup();

    @Override
    public void start(Stage stage) {
        root.setLeft(buildSidebar());
        showDashboard(); // first page shown when the app opens

        Scene scene = new Scene(root, 1050, 680);
        stage.setTitle("Personal Finance Tracker");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(620);
        stage.show();
    }

    private VBox buildSidebar() {
        Label appName = new Label("Finance\nTracker");
        appName.setFont(Font.font("System", FontWeight.BOLD, 20));
        appName.setTextFill(Color.WHITE);

        ToggleButton dashboardBtn = navButton("Dashboard", this::showDashboard);
        ToggleButton transactionsBtn = navButton("Transactions", this::showTransactions);
        ToggleButton analysisBtn = navButton("Spending Analysis", this::showAnalysis);
        ToggleButton suggestionsBtn = navButton("Suggestions", this::showSuggestions);
        ToggleButton goalBtn = navButton("Savings Goal", this::showGoal);
        ToggleButton hubBtn = navButton("Awareness Hub", this::showHub);

        dashboardBtn.setSelected(true); // Dashboard is the starting page

        // Stop the user from "un-selecting" the current page by clicking it again
        navGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);
            }
        });

        // Empty space that pushes the footer to the bottom
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("Offline app\nData saved on this computer");
        footer.setFont(Font.font(11));
        footer.setTextFill(Color.rgb(189, 195, 199));

        VBox sidebar = new VBox(10, appName, dashboardBtn, transactionsBtn,
                analysisBtn, suggestionsBtn, goalBtn, hubBtn, spacer, footer);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(190);
        sidebar.setBackground(new Background(
                new BackgroundFill(Color.rgb(44, 62, 80), CornerRadii.EMPTY, Insets.EMPTY)));
        return sidebar;
    }

    private ToggleButton navButton(String text, Runnable action) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(navGroup);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(35);
        button.setOnAction(e -> action.run());
        return button;
    }

    private void showDashboard() {
        root.setCenter(new DashboardView(manager));
    }

    private void showTransactions() {
        root.setCenter(new TransactionsView(manager));
    }

    private void showAnalysis() {
        root.setCenter(new AnalysisView(manager));
    }

    private void showSuggestions() {
        root.setCenter(new SuggestionsView(manager));
    }

    private void showGoal() {
        root.setCenter(new SavingsGoalView(manager));
    }

    private void showHub() {
        root.setCenter(new AwarenessHubView());
    }
}