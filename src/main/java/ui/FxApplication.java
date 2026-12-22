package ui;

import bank.PrivateBank;
import ui.controller.AccountsController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.nio.file.Files;
import java.nio.file.Path;

public class FxApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Path dataDirectory = Path.of(System.getProperty("ledger.data", "data/accounts"));
        boolean firstRun = !Files.exists(dataDirectory);
        PrivateBank bank = new PrivateBank("Bank Ledger", 0.1, 0.1, dataDirectory.toString());
        if (firstRun) DemoData.seed(bank);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/accounts.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 660);
        scene.getStylesheets().add(getClass().getResource("/ui/ledger.css").toExternalForm());
        AccountsController controller = loader.getController();
        controller.setStage(stage);
        controller.setBank(bank);
        stage.setTitle("Bank Ledger Desktop");
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
