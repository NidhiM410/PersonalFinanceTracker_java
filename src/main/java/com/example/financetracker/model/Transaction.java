package com.example.financetracker.model;

import java.time.LocalDate;

public class Transaction {

    private TransactionType type;
    private double amount;
    private String category;
    private LocalDate date;
    private String description;

    public Transaction(TransactionType type, double amount, String category,
                       LocalDate date, String description) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }

    public boolean isIncome() {
        return type == TransactionType.INCOME;
    }

    public boolean isExpense() {
        return type == TransactionType.EXPENSE;
    }
}
