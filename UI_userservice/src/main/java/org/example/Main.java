package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_view.fxml"));
        primaryStage.setTitle("Food Delivery App");
        primaryStage.setScene(new Scene(loader.load()));
        primaryStage.show();
    }
    public static void main(String[] args) { launch(args); }
}