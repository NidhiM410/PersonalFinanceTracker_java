package com.example.financetracker.model;

public class CategoryAnalysis {

    private final String category;
    private final double amount;
    private final double percentOfIncome;
    private final double percentOfExpenses;
    private final double limitPercent;

    public CategoryAnalysis(String category, double amount, double percentOfIncome,
                            double percentOfExpenses, double limitPercent) {
        this.category = category;
        this.amount = amount;
        this.percentOfIncome = percentOfIncome;
        this.percentOfExpenses = percentOfExpenses;
        this.limitPercent = limitPercent;
    }

    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public double getPercentOfIncome() { return percentOfIncome; }
    public double getPercentOfExpenses() { return percentOfExpenses; }
    public double getLimitPercent() { return limitPercent; }

    public boolean isOverspending() {
        return percentOfIncome > limitPercent;
    }

    // 1.0 means exactly at the limit, 2.0 means double the limit
    public double getUsageOfLimit() {
        if (limitPercent <= 0) return 0;
        return percentOfIncome / limitPercent;
    }
}
