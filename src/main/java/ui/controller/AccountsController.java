package ui.controller;

import bank.PrivateBank;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class AccountsController extends BaseController {
    @FXML private ListView<String> accountListView;
    @FXML private Label accountCount;
    @FXML private Label totalBalance;
    @FXML private Button openAccountButton;
    @FXML private Button deleteAccountButton;
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.GERMANY);

    @FXML
    private void initialize() {
        openAccountButton.disableProperty().bind(accountListView.getSelectionModel().selectedItemProperty().isNull());
        deleteAccountButton.disableProperty().bind(accountListView.getSelectionModel().selectedItemProperty().isNull());
        accountListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) openSelectedAccount();
        });
        accountListView.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(String account, boolean empty) {
                super.updateItem(account, empty);
                if (empty || account == null) {
                    setGraphic(null);
                    return;
                }
                Label icon = new Label(account.substring(0, 1).toUpperCase(Locale.ROOT));
                icon.getStyleClass().add("account-icon");
                Label name = new Label(account);
                name.getStyleClass().add("row-title");
                int count = bank.getTransactions(account).size();
                Label detail = new Label(count + (count == 1 ? " transaction" : " transactions"));
                detail.getStyleClass().add("muted");
                VBox description = new VBox(4, name, detail);
                HBox.setHgrow(description, Priority.ALWAYS);
                Label balance = new Label(currency.format(bank.getAccountBalance(account)));
                balance.getStyleClass().add("row-amount");
                HBox row = new HBox(14, icon, description, balance);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
            }
        });
    }

    @Override
    public void setBank(PrivateBank bank) {
        super.setBank(bank);
        refresh();
    }

    private void refresh() {
        var accounts = bank.getAllAccounts();
        accountListView.getItems().setAll(accounts);
        accountCount.setText(String.valueOf(accounts.size()));
        totalBalance.setText(currency.format(accounts.stream().mapToDouble(bank::getAccountBalance).sum()));
    }

    @FXML
    private void openSelectedAccount() {
        String account = accountListView.getSelectionModel().getSelectedItem();
        if (account == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/account.fxml"));
            Parent root = loader.load();
            AccountController controller = loader.getController();
            controller.setStage(stage);
            controller.setData(bank, account);
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            showError("Could not open account: " + e.getMessage());
        }
    }

    @FXML
    private void deleteSelectedAccount() {
        String account = accountListView.getSelectionModel().getSelectedItem();
        if (account == null) return;
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Delete account '" + account + "'?", ButtonType.OK, ButtonType.CANCEL);
        confirmation.setTitle("Delete account");
        confirmation.setHeaderText(null);
        confirmation.initOwner(stage);
        confirmation.showAndWait().filter(ButtonType.OK::equals).ifPresent(button -> {
            try {
                bank.deleteAccount(account);
                refresh();
            } catch (Exception e) {
                showError(e.getMessage());
            }
        });
    }

    @FXML
    private void addAccount() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New account");
        dialog.setHeaderText("Create an account");
        dialog.setContentText("Account name:");
        dialog.initOwner(stage);
        dialog.showAndWait().ifPresent(value -> {
            try {
                String account = value.trim();
                bank.createAccount(account);
                refresh();
                accountListView.getSelectionModel().select(account);
            } catch (Exception e) {
                showError(e.getMessage());
            }
        });
    }
}
