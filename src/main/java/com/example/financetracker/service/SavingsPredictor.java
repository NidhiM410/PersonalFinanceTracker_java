package com.example.financetracker.service;

import com.example.financetracker.model.SavingsGoal;
import com.example.financetracker.model.Transaction;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public class SavingsPredictor {

    private final FinanceManager manager;

    public SavingsPredictor(FinanceManager manager) {
        this.manager = manager;
    }

    // Average of (income - expenses) for each month that has transactions
    public double getAverageMonthlySavings() {
        Map<YearMonth, Double> monthlySavings = new HashMap<>();

        for (Transaction t : manager.getTransactions()) {
            YearMonth month = YearMonth.from(t.getDate());
            double change = t.isIncome() ? t.getAmount() : -t.getAmount();
            monthlySavings.put(month, monthlySavings.getOrDefault(month, 0.0) + change);
        }

        if (monthlySavings.isEmpty()) return 0;

        double total = 0;
        for (double value : monthlySavings.values()) {
            total += value;
        }
        return total / monthlySavings.size();
    }

    // Returns 0 if the goal is already reached, -1 if it can't be reached at the current rate
    public int getMonthsToGoal(SavingsGoal goal) {
        double remaining = goal.getRemainingAmount();
        if (remaining <= 0) return 0;

        double average = getAverageMonthlySavings();
        if (average <= 0) return -1;

        return (int) Math.ceil(remaining / average);
    }

    public YearMonth getEstimatedCompletionMonth(SavingsGoal goal) {
        int months = getMonthsToGoal(goal);
        if (months < 0) return null;
        return YearMonth.now().plusMonths(months);
    }

    // How much to save per month to finish within the given number of months
    public double getRequiredMonthlySaving(SavingsGoal goal, int months) {
        if (months <= 0) return goal.getRemainingAmount();
        return goal.getRemainingAmount() / months;
    }

    // Turns 14 into "1 year and 2 months"
    public static String formatDuration(int months) {
        int years = months / 12;
        int remainingMonths = months % 12;

        StringBuilder text = new StringBuilder();
        if (years > 0) {
            text.append(years).append(years == 1 ? " year" : " years");
        }
        if (remainingMonths > 0) {
            if (years > 0) text.append(" and ");
            text.append(remainingMonths).append(remainingMonths == 1 ? " month" : " months");
        }
        if (text.length() == 0) {
            text.append("0 months");
        }
        return text.toString();
    }
}