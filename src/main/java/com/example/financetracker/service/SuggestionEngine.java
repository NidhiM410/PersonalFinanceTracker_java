package com.example.financetracker.service;

import com.example.financetracker.model.CategoryAnalysis;
import com.example.financetracker.model.Suggestion;
import com.example.financetracker.model.Transaction;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuggestionEngine {

    private final FinanceManager manager;
    private final ExpenseAnalyzer analyzer;

    public SuggestionEngine(FinanceManager manager) {
        this.manager = manager;
        this.analyzer = new ExpenseAnalyzer(manager);
    }

    public List<Suggestion> generateSuggestions() {
        List<Suggestion> suggestions = new ArrayList<>();

        double income = manager.getTotalIncome();
        double expenses = manager.getTotalExpenses();
        double savingsRate = manager.getSavingsRate();

        if (income == 0 && expenses == 0) {
            suggestions.add(new Suggestion(Suggestion.Type.IMPROVEMENT,
                    "Start tracking your money",
                    "Add your income and expenses on the Transactions page to get personalized suggestions."));
            return suggestions;
        }

        addWarnings(suggestions, income, expenses);
        addImprovements(suggestions, income, savingsRate);
        addSavingsOptions(suggestions, savingsRate);

        return suggestions;
    }

    // ---------- WARNINGS ----------

    private void addWarnings(List<Suggestion> suggestions, double income, double expenses) {
        if (expenses > income) {
            suggestions.add(new Suggestion(Suggestion.Type.WARNING,
                    "You are spending more than you earn",
                    "Your expenses are higher than your income by " + money(expenses - income)
                            + ". Pause all non-essential spending for now, and avoid new loans or "
                            + "credit card debt until your balance is positive again."));
        }

        for (CategoryAnalysis analysis : analyzer.getOverspendingCategories()) {
            String message = String.format(
                    "You spent %.1f%% of your income on %s, but the recommended maximum is %.0f%%. ",
                    analysis.getPercentOfIncome(), analysis.getCategory(), analysis.getLimitPercent())
                    + categoryTip(analysis.getCategory());

            suggestions.add(new Suggestion(Suggestion.Type.WARNING,
                    "Reduce your " + analysis.getCategory() + " spending", message));
        }
    }

    private String categoryTip(String category) {
        return switch (category) {
            case "Food" -> "Try cooking at home more often, plan your meals for the week, "
                    + "and limit food delivery orders.";
            case "Transport" -> "Use public transport where possible, share rides with friends, "
                    + "or combine errands into a single trip.";
            case "Shopping" -> "Make a list before you shop, and wait 24 hours before buying "
                    + "anything that isn't essential.";
            case "Entertainment" -> "Review your subscriptions and cancel the ones you rarely use. "
                    + "Look for free or low-cost activities.";
            case "Bills" -> "Switch off unused lights and appliances, and compare your phone and "
                    + "internet plans for cheaper options.";
            case "Rent" -> "Rent above 30% of income is a heavy load. Consider sharing "
                    + "accommodation or moving somewhere cheaper when possible.";
            case "Health" -> "Health spending matters, but a health insurance policy can protect "
                    + "you from large unexpected bills.";
            case "Education" -> "Look for scholarships, free online courses, or second-hand "
                    + "books to reduce costs.";
            default -> "Review these expenses and check which ones are truly necessary.";
        };
    }

    // ---------- IMPROVEMENTS ----------

    private void addImprovements(List<Suggestion> suggestions, double income, double savingsRate) {
        if (income == 0) {
            suggestions.add(new Suggestion(Suggestion.Type.IMPROVEMENT,
                    "Add your income",
                    "You have recorded expenses but no income. Add your income so your "
                            + "savings rate and spending limits can be calculated."));
            return;
        }

        String rateText = String.format("%.1f%%", savingsRate);

        if (savingsRate < 10) {
            suggestions.add(new Suggestion(Suggestion.Type.IMPROVEMENT,
                    "Try the 50/30/20 rule",
                    "Divide your income into 50% for needs (rent, bills, food), 30% for wants "
                            + "(shopping, entertainment), and 20% for savings. Right now you are saving "
                            + rateText + ". Aim for 10% first, then work up to 20%."));
        } else if (savingsRate < 20) {
            suggestions.add(new Suggestion(Suggestion.Type.IMPROVEMENT,
                    "Push your savings up to 20%",
                    "You are saving " + rateText + " of your income, which is a good start. "
                            + "Small cuts in wants like shopping and entertainment can take you to the "
                            + "recommended 20%. Tip: save as soon as you receive income, instead of "
                            + "saving whatever is left at the end of the month."));
        } else {
            suggestions.add(new Suggestion(Suggestion.Type.IMPROVEMENT,
                    "Make your savings grow",
                    "You are saving " + rateText + " of your income. Excellent! Instead of "
                            + "keeping everything in a regular savings account, consider the "
                            + "options below to earn better returns."));
        }
    }

    // ---------- SAVINGS & INVESTMENT OPTIONS ----------

    private void addSavingsOptions(List<Suggestion> suggestions, double savingsRate) {
        double avgMonthly = getAverageMonthlyExpenses();
        String fundRange = "";
        if (avgMonthly > 0) {
            fundRange = " Based on your spending, that is about " + money(avgMonthly * 3)
                    + " to " + money(avgMonthly * 6) + ".";
        }

        suggestions.add(new Suggestion(Suggestion.Type.SAVINGS_OPTION,
                "Build an emergency fund",
                "Keep 3 to 6 months of expenses aside for emergencies like medical bills or "
                        + "job loss." + fundRange + " A savings account or fixed deposit keeps it "
                        + "safe and easy to access."));

        suggestions.add(new Suggestion(Suggestion.Type.SAVINGS_OPTION,
                "Post Office Recurring Deposit (RD)",
                "Deposit a fixed amount every month, starting from as little as Rs. 100, for "
                        + "5 years. It is backed by the Government of India, so it is very safe and "
                        + "great for building a regular saving habit."));

        suggestions.add(new Suggestion(Suggestion.Type.SAVINGS_OPTION,
                "KSFE Chitty",
                "KSFE is owned by the Government of Kerala. In a chitty, you pay a fixed monthly "
                        + "instalment, and you can receive the prize amount early through an auction "
                        + "if you need money. It combines disciplined saving with access to funds."));

        if (savingsRate >= 10) {
            suggestions.add(new Suggestion(Suggestion.Type.SAVINGS_OPTION,
                    "Mutual Fund SIP",
                    "A Systematic Investment Plan lets you invest a fixed amount in a mutual fund "
                            + "every month, often starting from Rs. 500. Returns are market-linked, so "
                            + "they can go up or down, but equity funds can grow more than fixed "
                            + "deposits over the long term. Best for goals 5 or more years away."));
        }

        if (savingsRate >= 20) {
            suggestions.add(new Suggestion(Suggestion.Type.SAVINGS_OPTION,
                    "Public Provident Fund (PPF)",
                    "A government-backed savings scheme with a 15-year lock-in period. You can "
                            + "invest between Rs. 500 and Rs. 1.5 lakh per year, and it offers tax "
                            + "benefits. Ideal for safe, long-term savings."));
        }
    }

    // ---------- HELPERS ----------

    // Total expenses divided by the number of different months that have expenses
    private double getAverageMonthlyExpenses() {
        Set<YearMonth> months = new HashSet<>();
        for (Transaction t : manager.getTransactions()) {
            if (t.isExpense()) {
                months.add(YearMonth.from(t.getDate()));
            }
        }
        if (months.isEmpty()) return 0;
        return manager.getTotalExpenses() / months.size();
    }

    private String money(double amount) {
        return String.format("Rs. %,.2f", amount);
    }
}
