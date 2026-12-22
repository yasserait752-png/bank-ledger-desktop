package ui.controller;

import bank.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class AccountController extends BaseController {
    @FXML private Label accountNameLabel;
    @FXML private Label balanceLabel;
    @FXML private Label transactionCount;
    @FXML private ListView<Transaction> transactionListView;
    @FXML private ComboBox<String> filterBox;
    @FXML private Button deleteTransactionButton;
    private String currentAccount;
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.GERMANY);

    @FXML
    private void initialize() {
        filterBox.getItems().setAll("All transactions", "Amount low to high", "Amount high to low", "Incoming only", "Outgoing only");
        filterBox.getSelectionModel().selectFirst();
        deleteTransactionButton.disableProperty().bind(transactionListView.getSelectionModel().selectedItemProperty().isNull());
        transactionListView.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(Transaction transaction, boolean empty) {
                super.updateItem(transaction, empty);
                if (empty || transaction == null) {
                    setGraphic(null);
                    return;
                }
                double effect = transaction.calculate();
                Label icon = new Label(effect >= 0 ? "↙" : "↗");
                icon.getStyleClass().add(effect >= 0 ? "incoming-icon" : "outgoing-icon");
                Label title = new Label(transaction.getDescription());
                title.getStyleClass().add("row-title");
                String type = transaction instanceof Payment ? "Payment" : "Transfer";
                String extra = transaction instanceof Transfer transfer ? " · " + transfer.getSender() + " → " + transfer.getRecipient() : "";
                Label detail = new Label(transaction.getDate() + " · " + type + extra);
                detail.getStyleClass().add("muted");
                VBox description = new VBox(4, title, detail);
                HBox.setHgrow(description, Priority.ALWAYS);
                Label amount = new Label((effect > 0 ? "+" : "") + currency.format(effect));
                amount.getStyleClass().addAll("row-amount", effect >= 0 ? "positive" : "negative");
                HBox row = new HBox(14, icon, description, amount);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
            }
        });
        filterBox.setOnAction(event -> refresh());
    }

    public void setData(PrivateBank bank, String account) {
        setBank(bank);
        currentAccount = account;
        accountNameLabel.setText(account);
        refresh();
    }

    private void refresh() {
        if (bank == null || currentAccount == null) return;
        balanceLabel.setText(currency.format(bank.getAccountBalance(currentAccount)));
        var transactions = switch (filterBox.getSelectionModel().getSelectedIndex()) {
            case 1 -> bank.getTransactionsSorted(currentAccount, true);
            case 2 -> bank.getTransactionsSorted(currentAccount, false);
            case 3 -> bank.getTransactionsByType(currentAccount, true);
            case 4 -> bank.getTransactionsByType(currentAccount, false);
            default -> bank.getTransactions(currentAccount);
        };
        transactionCount.setText(transactions.size() + (transactions.size() == 1 ? " transaction" : " transactions"));
        transactionListView.getItems().setAll(transactions);
    }

    @FXML
    private void deleteTransaction() {
        Transaction selected = transactionListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete the selected transaction?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Delete transaction");
        confirm.setHeaderText(null);
        confirm.initOwner(stage);
        confirm.showAndWait().filter(ButtonType.OK::equals).ifPresent(button -> {
            try {
                bank.removeTransaction(currentAccount, selected);
                refresh();
            } catch (Exception e) {
                showError(e.getMessage());
            }
        });
    }

    @FXML
    private void back() {
        try {
            showAccounts();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void addTransaction() {
        ChoiceDialog<String> choice = new ChoiceDialog<>("Payment", "Payment", "Transfer");
        choice.setTitle("New transaction");
        choice.setHeaderText("Choose a transaction type");
        choice.setContentText("Type:");
        choice.initOwner(stage);
        choice.showAndWait().ifPresent(type -> showTransactionDialog(type.equals("Transfer")));
    }

    private void showTransactionDialog(boolean transfer) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(transfer ? "New transfer" : "New payment");
        dialog.initOwner(stage);
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(16));
        grid.setHgap(12);
        grid.setVgap(12);
        DatePicker date = new DatePicker(LocalDate.now());
        TextField amount = new TextField();
        amount.setPromptText(transfer ? "Positive amount" : "Positive or negative amount");
        TextField description = new TextField();
        TextField sender = new TextField(currentAccount);
        TextField recipient = new TextField();
        grid.addRow(0, new Label("Date"), date);
        grid.addRow(1, new Label("Amount (€)"), amount);
        grid.addRow(2, new Label("Description"), description);
        if (transfer) {
            grid.addRow(3, new Label("Sender"), sender);
            grid.addRow(4, new Label("Recipient"), recipient);
        }
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().filter(ButtonType.OK::equals).ifPresent(button -> {
            try {
                double value = Double.parseDouble(amount.getText().replace(',', '.'));
                String dateValue = date.getValue().toString();
                String note = description.getText().trim();
                if (note.isEmpty()) throw new IllegalArgumentException("Enter a description.");
                Transaction transaction;
                if (!transfer) {
                    transaction = new Payment(dateValue, value, note);
                } else {
                    String from = sender.getText().trim();
                    String to = recipient.getText().trim();
                    if (from.isEmpty() || to.isEmpty() || from.equals(to) || value <= 0) {
                        throw new IllegalArgumentException("Enter distinct sender and recipient names and a positive amount.");
                    }
                    if (from.equals(currentAccount)) {
                        transaction = new OutgoingTransfer(dateValue, value, note, from, to);
                    } else if (to.equals(currentAccount)) {
                        transaction = new IncomingTransfer(dateValue, value, note, from, to);
                    } else {
                        throw new IllegalArgumentException("The selected account must be the sender or recipient.");
                    }
                }
                bank.addTransaction(currentAccount, transaction);
                refresh();
            } catch (Exception e) {
                showError(e.getMessage() == null ? "Enter valid transaction details." : e.getMessage());
            }
        });
    }
}
