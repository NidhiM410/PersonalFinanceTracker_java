package com.example.financetracker.ui;

import com.example.financetracker.service.FinanceManager;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Map;

public class DashboardView extends VBox {

    private final FinanceManager manager;

    public DashboardView(FinanceManager manager) {
        this.manager = manager;

        setSpacing(20);
        setPadding(new Insets(20));

        Label title = new Label("Dashboard");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        getChildren().addAll(title, buildSummaryCards(), buildSavingsStatus(), buildExpenseChart());
    }

    // ---------- SUMMARY CARDS ----------

    private HBox buildSummaryCards() {
        double income = manager.getTotalIncome();
        double expenses = manager.getTotalExpenses();
        double balance = manager.getBalance();
        double savingsRate = manager.getSavingsRate();

        Color balanceColor = balance >= 0 ? Color.rgb(41, 128, 185) : Color.rgb(192, 57, 43);

        VBox incomeCard = createCard("Total Income", formatMoney(income), Color.rgb(39, 174, 96));
        VBox expenseCard = createCard("Total Expenses", formatMoney(expenses), Color.rgb(192, 57, 43));
        VBox balanceCard = createCard("Balance", formatMoney(balance), balanceColor);
        VBox rateCard = createCard("Savings Rate", String.format("%.1f%%", savingsRate),
                Color.rgb(142, 68, 173));

        HBox row = new HBox(15, incomeCard, expenseCard, balanceCard, rateCard);
        for (Node card : row.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }
        return row;
    }

    private VBox createCard(String title, String value, Color valueColor) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font(14));
        titleLabel.setTextFill(Color.GRAY);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        valueLabel.setTextFill(valueColor);

        VBox card = new VBox(8, titleLabel, valueLabel);
        card.setPadding(new Insets(15));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setBackground(new Background(
                new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
        return card;
    }

    // ---------- SAVINGS HEALTH MESSAGE ----------

    private Label buildSavingsStatus() {
        double rate = manager.getSavingsRate();
        Label status = new Label();
        status.setFont(Font.font("System", FontWeight.BOLD, 15));
        status.setWrapText(true);

        if (manager.getTotalIncome() == 0) {
            status.setText("Add some income to see your savings health.");
            status.setTextFill(Color.GRAY);
        } else if (rate >= 20) {
            status.setText("Healthy: You're saving 20% or more of your income. Great job!");
            status.setTextFill(Color.rgb(39, 174, 96));
        } else if (rate >= 10) {
            status.setText("Fair: You're saving some money, but try to reach at least 20%.");
            status.setTextFill(Color.rgb(211, 84, 0));
        } else if (rate >= 0) {
            status.setText("Low: You're saving less than 10% of your income.");
            status.setTextFill(Color.rgb(192, 57, 43));
        } else {
            status.setText("Overspending: You're spending more than you earn!");
            status.setTextFill(Color.rgb(192, 57, 43));
        }
        return status;
    }

    // ---------- PIE CHART ----------

    private Node buildExpenseChart() {
        Map<String, Double> byCategory = manager.getExpensesByCategory();

        if (byCategory.isEmpty()) {
            return new Label("No expenses yet. Add some on the Transactions page to see the chart.");
        }

        PieChart chart = new PieChart();
        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            String label = entry.getKey() + " (" + formatMoney(entry.getValue()) + ")";
            chart.getData().add(new PieChart.Data(label, entry.getValue()));
        }
        chart.setTitle("Where Your Money Goes");
        chart.setLegendVisible(false);
        VBox.setVgrow(chart, Priority.ALWAYS);
        return chart;
    }

    // ---------- HELPER ----------

    private String formatMoney(double amount) {
        return String.format("Rs. %,.2f", amount);
    }
}
