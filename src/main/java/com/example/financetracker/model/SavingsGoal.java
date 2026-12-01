package com.example.financetracker.model;

public class SavingsGoal {

    private String goalName;
    private double targetAmount;
    private double currentSavings;

    public SavingsGoal(String goalName, double targetAmount, double currentSavings) {
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.currentSavings = currentSavings;
    }

    public String getGoalName() { return goalName; }
    public double getTargetAmount() { return targetAmount; }
    public double getCurrentSavings() { return currentSavings; }

    public void setCurrentSavings(double currentSavings) {
        this.currentSavings = currentSavings;
    }

    public double getRemainingAmount() {
        return Math.max(0, targetAmount - currentSavings);
    }

    public double getProgressPercentage() {
        if (targetAmount <= 0) return 0;
        return Math.min(100, (currentSavings / targetAmount) * 100);
    }
}