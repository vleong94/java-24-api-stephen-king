package app;

import app.core.Router;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase principal que arranca la aplicación JavaFX.
 */
public class Main extends Application {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    @Override
    public void start(Stage primaryStage) {
        try {
            // Carga el diseño principal que contiene el menú lateral
            URL layoutUrl = getClass().getResource("/app/view/main_layout.fxml");
            if (layoutUrl == null) {
                throw new IOException("Bootstrap Failure: main_layout.fxml not found.");
            }

            BorderPane rootLayout = FXMLLoader.load(layoutUrl);
            Router.setRootLayout(rootLayout);

            Scene scene = new Scene(rootLayout, 1024, 768);

            primaryStage.setTitle("Stephen King Library");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            
            // Carga la primera pantalla (Home)
            Router.navigateTo("home_view.fxml");

            primaryStage.show();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Fatal Error during UI initialization: " + e.getMessage(), e);
            System.exit(1);
        }
    }
}