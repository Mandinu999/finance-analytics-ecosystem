package org.example.financeanalyticsfrontend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HelloApplication extends Application {

    private final ApiClient apiClient = new ApiClient();
    private PieChart expensePieChart;
    private Label statusLabel;

    // Form input fields
    private TextField amountField;
    private TextField descField;
    private ComboBox<String> categoryBox;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Personal Finance Analytics Dashboard");

        Label titleLabel = new Label("Personal Finance Tracker");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        statusLabel = new Label("System Ready.");
        statusLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");

        expensePieChart = new PieChart();
        expensePieChart.setPrefSize(450, 350);

        // --- INPUT FORM ---
        amountField = new TextField();
        amountField.setPromptText("Amount (Rs.)");
        amountField.setPrefWidth(100);

        descField = new TextField();
        descField.setPromptText("Description");
        descField.setPrefWidth(150);

        categoryBox = new ComboBox<>();
        categoryBox.setItems(FXCollections.observableArrayList("Food", "Rent", "Entertainment", "Utilities", "Salary"));
        categoryBox.setValue("Food");

        Button addButton = new Button("➕ Add Transaction");
        addButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        addButton.setOnAction(e -> handleAddTransaction());

        HBox formLayout = new HBox(10);
        formLayout.setAlignment(Pos.CENTER);
        formLayout.setPadding(new Insets(10));
        formLayout.getChildren().addAll(amountField, descField, categoryBox, addButton);

        // --- SYNC BUTTON ---
        Button refreshButton = new Button("🔄 Sync Live Charts");
        refreshButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8px 16px;");
        refreshButton.setOnAction(e -> loadChartData());

        // Master Layout
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.getChildren().addAll(titleLabel, formLayout, statusLabel, expensePieChart, refreshButton);

        Scene scene = new Scene(mainLayout, 650, 650);
        stage.setScene(scene);
        stage.show();

        // Initial load
        loadChartData();
    }

    private void handleAddTransaction() {
        String amountText = amountField.getText();
        String desc = descField.getText();
        String cat = categoryBox.getValue();

        if (amountText.isEmpty() || desc.isEmpty()) {
            statusLabel.setText("⚠️ Please fill in all fields before adding.");
            return;
        }

        try {
            Double amount = Double.parseDouble(amountText);
            String type = "Salary".equals(cat) ? "INCOME" : "EXPENSE";

            Transaction newTx = new Transaction();
            newTx.setAmount(amount);
            newTx.setDescription(desc);
            newTx.setCategory(cat);
            newTx.setType(type);
            newTx.setDate(LocalDate.now());

            statusLabel.setText("Posting transaction to backend...");

            new Thread(() -> {
                boolean success = apiClient.postTransaction(newTx);
                Platform.runLater(() -> {
                    if (success) {
                        statusLabel.setText("✅ Saved successfully!");
                        amountField.clear();
                        descField.clear();
                        loadChartData(); // Auto-refresh the pie chart on success
                    } else {
                        statusLabel.setText("❌ Failed to save transaction.");
                    }
                });
            }).start();

        } catch (NumberFormatException e) {
            statusLabel.setText("⚠️ Amount must be a valid number.");
        }
    }

    private void loadChartData() {
        new Thread(() -> {
            List<Transaction> transactions = apiClient.fetchTransactions();
            if (transactions.isEmpty()) return;

            Map<String, Double> categoryTotals = new HashMap<>();
            for (Transaction t : transactions) {
                if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                    categoryTotals.put(t.getCategory(), categoryTotals.getOrDefault(t.getCategory(), 0.0) + t.getAmount());
                }
            }

            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            categoryTotals.forEach((category, total) ->
                    pieChartData.add(new PieChart.Data(category + " (Rs. " + total + ")", total))
            );

            Platform.runLater(() -> expensePieChart.setData(pieChartData));
        }).start();
    }

    public static void main(String[] args) {
        launch();
    }
}