package app.controller;

import app.core.Router;
import app.service.LibraryService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador principal de la primera pantalla de carga.
 * Responsable de la carga asíncrona de datos desde la API externa al iniciar la aplicación
 * para optimizar la experiencia de usuario (Fast Startup).
 */
public class HomeController implements Initializable {

    @FXML
    private Label statusLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Valida si la caché en memoria (Singleton) no ha sido llenada previamente.
        // Previene descargas dobles cuando el usuario vuelve a la "Home".
        if (LibraryService.getInstance().getCatalog().isEmpty()) {
            statusLabel.setText("Downloading catalog from the API...");
            
            // Solicitud no bloqueante. Las actualizaciones en la UI se dirigen explícitamente 
            // al hilo FX (Platform.runLater) una vez se resuelve la promesa (CompletableFuture).
            LibraryService.getInstance().loadCatalogFromApi()
                    .thenRun(() -> Platform.runLater(() -> statusLabel.setText("Catalog downloaded successfully.")))
                    .exceptionally(ignored -> {
                        // El catch es consumido y la variable 'ignored' evita un IDE Warning
                        Platform.runLater(() -> statusLabel.setText("Network failure: Could not download."));
                        return null; // Devuelve nulo por la exigencia de excepcion handling en Future<Void>
                    });
        } else {
            statusLabel.setText("Catalog loaded in memory.");
        }
    }

    // Redireccionamiento de los botones base
    @FXML
    void navigateToCatalog() {
        Router.navigateTo("catalog_view.fxml");
    }

    @FXML
    void navigateToFavorites() {
        Router.navigateTo("favorites_view.fxml");
    }

    @FXML
    void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}