package com.example.financetracker.ui;

import com.example.financetracker.model.Transaction;
import com.example.financetracker.model.TransactionType;
import com.example.financetracker.service.FinanceManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class TransactionsView extends VBox {

    private final FinanceManager manager;

    private final ComboBox<TransactionType> typeBox = new ComboBox<>();
    private final TextField amountField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final TextField descriptionField = new TextField();
    private final Label messageLabel = new Label();
    private final TableView<Transaction> table = new TableView<>();

    public TransactionsView(FinanceManager manager) {
        this.manager = manager;

        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Transactions");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        getChildren().addAll(title, buildForm(), messageLabel, buildTable(), buildDeleteButton());
        VBox.setVgrow(table, Priority.ALWAYS);

        refreshTable();
    }

    // ---------- FORM ----------

    private GridPane buildForm() {
        typeBox.getItems().addAll(TransactionType.values());
        typeBox.setValue(TransactionType.EXPENSE);
        typeBox.setOnAction(e -> updateCategories());
        updateCategories();

        amountField.setPromptText("e.g. 500");
        descriptionField.setPromptText("e.g. Lunch with friends");

        Button addButton = new Button("Add Transaction");
        addButton.setOnAction(e -> addTransaction());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Type:"), typeBox, new Label("Amount (Rs.):"), amountField);
        form.addRow(1, new Label("Category:"), categoryBox, new Label("Date:"), datePicker);
        form.addRow(2, new Label("Description:"), descriptionField, addButton);
        return form;
    }

    // Show income categories for INCOME, expense categories for EXPENSE
    private void updateCategories() {
        if (typeBox.getValue() == TransactionType.INCOME) {
            categoryBox.getItems().setAll(FinanceManager.INCOME_CATEGORIES);
        } else {
            categoryBox.getItems().setAll(FinanceManager.EXPENSE_CATEGORIES);
        }
        categoryBox.getSelectionModel().selectFirst();
    }

    private void addTransaction() {
        // --- Input validation ---
        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            showError("Please enter an amount.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showError("Amount must be a number, like 500 or 99.50.");
            return;
        }

        if (amount <= 0) {
            showError("Amount must be greater than zero.");
            return;
        }

        LocalDate date = datePicker.getValue();
        if (date == null) {
            showError("Please pick a date.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            showError("Date cannot be in the future.");
            return;
        }

        // --- Create and save ---
        Transaction transaction = new Transaction(
                typeBox.getValue(),
                amount,
                categoryBox.getValue(),
                date,
                descriptionField.getText().trim()
        );
        manager.addTransaction(transaction);

        refreshTable();
        amountField.clear();
        descriptionField.clear();
        showSuccess("Transaction added and saved!");
    }

    // ---------- TABLE ----------

    private TableView<Transaction> buildTable() {
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate().toString()));

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().toString()));

        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory()));

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(d ->
                new SimpleStringProperty(String.format("Rs. %.2f", d.getValue().getAmount())));

        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));

        table.getColumns().addAll(dateCol, typeCol, categoryCol, amountCol, descCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No transactions yet. Add your first one above!"));
        return table;
    }

    private Button buildDeleteButton() {
        Button deleteButton = new Button("Delete Selected");
        deleteButton.setOnAction(e -> {
            Transaction selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Click a transaction in the table first, then press Delete.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete this transaction?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            Optional<ButtonType> result = confirm.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.YES) {
                manager.deleteTransaction(selected);
                refreshTable();
                showSuccess("Transaction deleted.");
            }
        });
        return deleteButton;
    }

    // Newest transactions appear at the top
    private void refreshTable() {
        List<Transaction> sorted = new ArrayList<>(manager.getTransactions());
        sorted.sort(Comparator.comparing(Transaction::getDate).reversed());
        table.getItems().setAll(sorted);
    }

    // ---------- MESSAGES ----------

    private void showError(String message) {
        messageLabel.setTextFill(Color.RED);
        messageLabel.setText(message);
    }

    private void showSuccess(String message) {
        messageLabel.setTextFill(Color.GREEN);
        messageLabel.setText(message);
    }
}
