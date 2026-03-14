package com.example.typeGame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Application entry point for "Escritura Rápida".
 *
 * <p>Extends {@link Application} to participate in the JavaFX lifecycle.
 * Responsible only for loading the main FXML file and configuring
 * the primary stage.</p>
 *
 * @author Juan Rosero
 * @version 1.0
 */
public class Main extends Application {

    /**
     * JavaFX entry point called after the toolkit is initialised.
     *
     * <p>Loads {@code home-view.fxml}, wraps it in a {@link Scene},
     * and shows the primary stage.</p>
     *
     * @param primaryStage the main window provided by the JavaFX runtime
     * @throws IOException if the FXML file cannot be located or parsed
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/typeGame/home-view.fxml")
        );

        Scene scene = new Scene(loader.load());

        primaryStage.setTitle("Escritura Rápida 🎮");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * Standard Java entry point.
     *
     * <p>Delegates to {@link Application#launch(String...)} to start
     * the JavaFX application thread.</p>
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
