package com.example.financetracker.service;

import com.example.financetracker.model.CategoryAnalysis;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class ExpenseAnalyzer {

    // Recommended maximum spending per category, as a % of income
    private static final Map<String, Double> CATEGORY_LIMITS = Map.of(
            "Rent", 30.0,
            "Food", 15.0,
            "Transport", 10.0,
            "Bills", 10.0,
            "Shopping", 10.0,
            "Health", 10.0,
            "Education", 10.0,
            "Entertainment", 5.0,
            "Other", 5.0
    );
    private static final double DEFAULT_LIMIT = 5.0;

    private final FinanceManager manager;

    public ExpenseAnalyzer(FinanceManager manager) {
        this.manager = manager;
    }

    // Analyzes every expense category, sorted from highest to lowest spending
    public List<CategoryAnalysis> analyzeCategories() {
        double income = manager.getTotalIncome();
        double totalExpenses = manager.getTotalExpenses();
        List<CategoryAnalysis> results = new ArrayList<>();

        for (Map.Entry<String, Double> entry : manager.getExpensesByCategory().entrySet()) {
            String category = entry.getKey();
            double amount = entry.getValue();

            double percentOfIncome = income > 0 ? (amount / income) * 100 : 0;
            double percentOfExpenses = totalExpenses > 0 ? (amount / totalExpenses) * 100 : 0;

            results.add(new CategoryAnalysis(category, amount, percentOfIncome,
                    percentOfExpenses, getLimitFor(category)));
        }

        results.sort(Comparator.comparingDouble(CategoryAnalysis::getAmount).reversed());
        return results;
    }

    public List<CategoryAnalysis> getOverspendingCategories() {
        List<CategoryAnalysis> overspending = new ArrayList<>();
        for (CategoryAnalysis analysis : analyzeCategories()) {
            if (analysis.isOverspending()) {
                overspending.add(analysis);
            }
        }
        return overspending;
    }

    public List<CategoryAnalysis> getTopCategories(int count) {
        List<CategoryAnalysis> all = analyzeCategories();
        return new ArrayList<>(all.subList(0, Math.min(count, all.size())));
    }

    public boolean isSpendingMoreThanEarning() {
        return manager.getTotalExpenses() > manager.getTotalIncome();
    }

    public double getLimitFor(String category) {
        return CATEGORY_LIMITS.getOrDefault(category, DEFAULT_LIMIT);
    }
}
