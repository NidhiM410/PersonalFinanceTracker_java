package com.example.financetracker.storage;

import com.example.financetracker.model.SavingsGoal;
import com.example.financetracker.model.Transaction;
import com.example.financetracker.model.TransactionType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class DataStorage {

    // Data is saved in a folder called "FinanceTrackerData" inside your user folder
    private static final Path DATA_FOLDER =
            Paths.get(System.getProperty("user.home"), "FinanceTrackerData");
    private static final Path TRANSACTIONS_FILE = DATA_FOLDER.resolve("transactions.txt");
    private static final Path GOAL_FILE = DATA_FOLDER.resolve("goal.txt");

    public DataStorage() {
        try {
            Files.createDirectories(DATA_FOLDER);
        } catch (IOException e) {
            System.out.println("Could not create data folder: " + e.getMessage());
        }
    }

    // ---------- TRANSACTIONS ----------

    public void saveTransactions(List<Transaction> transactions) {
        try (BufferedWriter writer = Files.newBufferedWriter(TRANSACTIONS_FILE)) {
            for (Transaction t : transactions) {
                String line = t.getType() + "|"
                        + t.getAmount() + "|"
                        + clean(t.getCategory()) + "|"
                        + t.getDate() + "|"
                        + clean(t.getDescription());
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    public List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();

        if (!Files.exists(TRANSACTIONS_FILE)) {
            return transactions; // first time running: no file yet
        }

        try (BufferedReader reader = Files.newBufferedReader(TRANSACTIONS_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split("\\|", -1);
                if (parts.length != 5) {
                    System.out.println("Skipping invalid line: " + line);
                    continue;
                }

                try {
                    TransactionType type = TransactionType.valueOf(parts[0]);
                    double amount = Double.parseDouble(parts[1]);
                    String category = parts[2];
                    LocalDate date = LocalDate.parse(parts[3]);
                    String description = parts[4];

                    transactions.add(new Transaction(type, amount, category, date, description));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    System.out.println("Skipping damaged line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }

        return transactions;
    }

    // ---------- SAVINGS GOAL ----------

    public void saveGoal(SavingsGoal goal) {
        try (BufferedWriter writer = Files.newBufferedWriter(GOAL_FILE)) {
            writer.write(clean(goal.getGoalName()) + "|"
                    + goal.getTargetAmount() + "|"
                    + goal.getCurrentSavings());
        } catch (IOException e) {
            System.out.println("Error saving goal: " + e.getMessage());
        }
    }

    public SavingsGoal loadGoal() {
        if (!Files.exists(GOAL_FILE)) {
            return null; // no goal set yet
        }

        try (BufferedReader reader = Files.newBufferedReader(GOAL_FILE)) {
            String line = reader.readLine();
            if (line == null || line.isBlank()) return null;

            String[] parts = line.split("\\|", -1);
            if (parts.length != 3) return null;

            String name = parts[0];
            double target = Double.parseDouble(parts[1]);
            double current = Double.parseDouble(parts[2]);
            return new SavingsGoal(name, target, current);

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading goal: " + e.getMessage());
            return null;
        }
    }

    // ---------- HELPERS ----------

    // Removes the "|" symbol and line breaks so they don't break the file format
    private String clean(String text) {
        if (text == null) return "";
        return text.replace("|", "/").replace("\n", " ");
    }

    public Path getDataFolder() {
        return DATA_FOLDER;
    }
}