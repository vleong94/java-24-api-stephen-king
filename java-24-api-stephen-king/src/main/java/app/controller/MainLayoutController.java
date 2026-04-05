package app.controller;

import app.core.Router;
import javafx.application.Platform;
import javafx.fxml.FXML;

/**
 * Controlador raíz de la "plantilla" de la aplicación.
 * Define la barra lateral de navegación para no recargarla cada vez que cambie el contenido.
 */
public class MainLayoutController {

    // Redireccionamientos FXML (Caché de inyección gracias a @FXML)
    @FXML
    void navigateToHome() {
        Router.navigateTo("home_view.fxml");
    }

    @FXML
    void navigateToCatalog() {
        Router.navigateTo("catalog_view.fxml");
    }

    @FXML
    void navigateToFavorites() {
        Router.navigateTo("favorites_view.fxml");
    }

    /**
     * Termina forzosamente el ciclo de vida de la JVM matando hilos secundarios.
     */
    @FXML
    void handleExit() {
        Platform.exit(); // Solicitud asíncrona de apagado de JavaFX
        System.exit(0);  // Fallback duro al sistema operativo
    }
}