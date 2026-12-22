package ui.controller;

import bank.PrivateBank;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.io.IOException;

public abstract class BaseController {
    protected PrivateBank bank;
    protected Stage stage;

    public void setBank(PrivateBank bank) { this.bank = bank; }
    public void setStage(Stage stage) { this.stage = stage; }

    protected void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Bank Ledger");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(stage);
        alert.showAndWait();
    }

    protected void showAccounts() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/accounts.fxml"));
        Parent root = loader.load();
        AccountsController controller = loader.getController();
        controller.setStage(stage);
        controller.setBank(bank);
        stage.getScene().setRoot(root);
    }
}
