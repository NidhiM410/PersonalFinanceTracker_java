package com.example.financetracker.service;

import com.example.financetracker.model.SavingsGoal;
import com.example.financetracker.model.Transaction;
import com.example.financetracker.storage.DataStorage;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceManager {

    public static final List<String> INCOME_CATEGORIES =
            List.of("Salary", "Freelance", "Business", "Gift", "Other Income");

    public static final List<String> EXPENSE_CATEGORIES =
            List.of("Food", "Transport", "Shopping", "Bills", "Entertainment",
                    "Rent", "Health", "Education", "Other");

    private final DataStorage storage = new DataStorage();
    private final List<Transaction> transactions;
    private SavingsGoal goal;

    public FinanceManager() {
        // Load saved data when the app starts
        transactions = storage.loadTransactions();
        goal = storage.loadGoal();
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        storage.saveTransactions(transactions); // save immediately
    }

    public void deleteTransaction(Transaction transaction) {
        transactions.remove(transaction);
        storage.saveTransactions(transactions);
    }

    public SavingsGoal getGoal() {
        return goal;
    }

    public void setGoal(SavingsGoal goal) {
        this.goal = goal;
        storage.saveGoal(goal);
    }

    // ---------- CALCULATIONS ----------

    public double getTotalIncome() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t.isIncome()) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public double getTotalExpenses() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t.isExpense()) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    // Savings rate = what percentage of income was NOT spent
    public double getSavingsRate() {
        double income = getTotalIncome();
        if (income == 0) return 0;
        return (getBalance() / income) * 100;
    }

    // Adds up expenses per category, e.g. {Food=450.0, Transport=1200.0}
    public Map<String, Double> getExpensesByCategory() {
        Map<String, Double> totals = new HashMap<>();
        for (Transaction t : transactions) {
            if (t.isExpense()) {
                String category = t.getCategory();
                totals.put(category, totals.getOrDefault(category, 0.0) + t.getAmount());
            }
        }
        return totals;
    }
}