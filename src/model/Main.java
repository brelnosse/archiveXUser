package model;
	
import java.io.IOException;

import controller.UserpanelController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;


public class Main extends Application {
	@Override
	public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vue/userpanel.fxml"));
      Parent root = loader.load();
      
      // Créer la scène
      Scene scene = new Scene(root);
      UserpanelController userpanel =  loader.getController();
      
      // Passer les HostServices au contrôleur
      userpanel.setHostServices(getHostServices()); 

      // Configurer la fenêtre principale
      primaryStage.setTitle("ArchiveX");
      primaryStage.setScene(scene);
      primaryStage.show();
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
