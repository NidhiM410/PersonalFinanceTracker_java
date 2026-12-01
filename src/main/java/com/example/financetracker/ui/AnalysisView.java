package com.example.financetracker.ui;

import com.example.financetracker.model.CategoryAnalysis;
import com.example.financetracker.service.ExpenseAnalyzer;
import com.example.financetracker.service.FinanceManager;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class AnalysisView extends ScrollPane {

    private final FinanceManager manager;
    private final ExpenseAnalyzer analyzer;

    public AnalysisView(FinanceManager manager) {
        this.manager = manager;
        this.analyzer = new ExpenseAnalyzer(manager);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label title = new Label("Spending Analysis");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        content.getChildren().add(title);

        if (manager.getTotalExpenses() == 0) {
            content.getChildren().add(new Label("No expenses yet. Add some on the Transactions page."));
        } else if (manager.getTotalIncome() == 0) {
            content.getChildren().add(new Label(
                    "Add your income first, so your spending can be compared against it."));
        } else {
            content.getChildren().addAll(
                    buildOverallStatus(),
                    buildTopCategories(),
                    buildCategoryBreakdown()
            );
        }

        setContent(content);
        setFitToWidth(true);
    }

    // ---------- OVERALL STATUS ----------

    private Node buildOverallStatus() {
        Label status = new Label();
        status.setFont(Font.font("System", FontWeight.BOLD, 15));
        status.setWrapText(true);

        List<CategoryAnalysis> overspending = analyzer.getOverspendingCategories();

        if (analyzer.isSpendingMoreThanEarning()) {
            double gap = manager.getTotalExpenses() - manager.getTotalIncome();
            status.setText("Warning: You are spending more than you earn! "
                    + "Your expenses exceed your income by " + formatMoney(gap) + ".");
            status.setTextFill(Color.rgb(192, 57, 43));
        } else if (overspending.isEmpty()) {
            status.setText("Good news: All your spending categories are within the recommended limits.");
            status.setTextFill(Color.rgb(39, 174, 96));
        } else {
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < overspending.size(); i++) {
                if (i > 0) names.append(", ");
                names.append(overspending.get(i).getCategory());
            }
            String word = overspending.size() == 1 ? "category" : "categories";
            status.setText("You are overspending in " + overspending.size() + " " + word
                    + ": " + names + ".");
            status.setTextFill(Color.rgb(211, 84, 0));
        }

        return card(status);
    }

    // ---------- TOP CATEGORIES ----------

    private Node buildTopCategories() {
        Label heading = sectionHeading("Your Top Spending Categories");
        VBox list = new VBox(8, heading);

        int rank = 1;
        for (CategoryAnalysis analysis : analyzer.getTopCategories(3)) {
            Label line = new Label(rank + ". " + analysis.getCategory() + "  —  "
                    + formatMoney(analysis.getAmount())
                    + String.format("  (%.1f%% of all expenses)", analysis.getPercentOfExpenses()));
            line.setFont(Font.font(14));
            list.getChildren().add(line);
            rank++;
        }

        return card(list);
    }

    // ---------- CATEGORY BREAKDOWN ----------

    private Node buildCategoryBreakdown() {
        Label heading = sectionHeading("Category Breakdown (compared to your income)");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);

        String[] headers = {"Category", "Spent", "% of Income", "Limit", "Usage", "Status"};
        for (int col = 0; col < headers.length; col++) {
            Label header = new Label(headers[col]);
            header.setFont(Font.font("System", FontWeight.BOLD, 13));
            grid.add(header, col, 0);
        }

        double income = manager.getTotalIncome();
        int row = 1;
        for (CategoryAnalysis analysis : analyzer.analyzeCategories()) {
            ProgressBar bar = new ProgressBar(Math.min(1.0, analysis.getUsageOfLimit()));
            bar.setPrefWidth(150);

            Label status = new Label();
            if (analysis.isOverspending()) {
                double allowed = income * analysis.getLimitPercent() / 100;
                double over = analysis.getAmount() - allowed;
                status.setText("Over limit by " + formatMoney(over));
                status.setTextFill(Color.rgb(192, 57, 43));
            } else {
                status.setText("Within limit");
                status.setTextFill(Color.rgb(39, 174, 96));
            }

            grid.add(new Label(analysis.getCategory()), 0, row);
            grid.add(new Label(formatMoney(analysis.getAmount())), 1, row);
            grid.add(new Label(String.format("%.1f%%", analysis.getPercentOfIncome())), 2, row);
            grid.add(new Label(String.format("%.0f%%", analysis.getLimitPercent())), 3, row);
            grid.add(bar, 4, row);
            grid.add(status, 5, row);
            row++;
        }

        Label note = new Label("Limits are general budgeting guidelines based on a share of your total income.");
        note.setTextFill(Color.GRAY);
        note.setWrapText(true);

        return card(new VBox(12, heading, grid, note));
    }

    // ---------- HELPERS ----------

    private Label sectionHeading(String text) {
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

    private String formatMoney(double amount) {
        return String.format("Rs. %,.2f", amount);
    }
}