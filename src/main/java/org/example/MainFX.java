package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainFX extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/main.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 1100, 700);

        try {
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            System.out.println("CSS loaded successfully");
        } catch (Exception e) {
            System.out.println("CSS not found - continuing without it");
        }

        stage.setTitle("Tabaani - Accueil");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}