package ci.cotenotes.cotenotes;

import ci.cotenotes.util.DatabaseManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

public class MainApp extends Application {

	@Override
	public void start(Stage primaryStage) throws Exception {
	    DatabaseManager.getConnection();

	    FXMLLoader loader = new FXMLLoader(
	        getClass().getResource("/fxml/Dashboard.fxml")
	    );
	    Scene scene = new Scene(loader.load(), 1100, 700);
	    primaryStage.setTitle("CôteNotes — Gestion des notes");
	    primaryStage.setMinWidth(900);
	    primaryStage.setMinHeight(600);
	    primaryStage.setScene(scene);
	    primaryStage.show();
	}
	@Override
	public void stop() {
	    DatabaseManager.sauvegarderCopie();
	    DatabaseManager.fermer();
	}

    public static void main(String[] args) {
        launch(args);
    }
}
