package app.controller;

import app.core.Router;
import app.model.Book;
import app.service.LibraryService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador asíncrono para la vista en detalle (Master-Detail Pattern).
 * Llama a la API de forma individual para descargar los campos extendidos de un DTO específico.
 */
public class BookDetailController extends BaseController implements Initializable {

    // Componentes mapeados por el contenedor (FXMLLoader) a nodos de texto 
    @FXML private Label lblMainTitle;
    @FXML private Label lblYear;
    @FXML private Label lblPublisher;
    @FXML private Label lblIsbn;
    @FXML private Label lblPages;

    private final LibraryService libraryService;

    public BookDetailController() {
        this.libraryService = LibraryService.getInstance();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // En el momento en que se renderiza la vista por primera vez o se reactiva
        // el contenedor (Router Injection), le pedimos al servicio la información asíncrona
        // usando el Stateful Book ID guardado anteriormente en la capa de negocio.
        libraryService.loadDetailedBook().thenAccept(book -> Platform.runLater(() -> updateUI(book)))
        .exceptionally(ex -> {
            Platform.runLater(() -> {
                // Manejador en caso de Timeout o pérdida de conexión de 500ms al consultar la ruta
                lblMainTitle.setText("Error loading data.");
                showAlert("Network Error", "Could not get the detail: " + ex.getMessage(), Alert.AlertType.ERROR);
            });
            // Java CompletableFuture requiere devolver Null o lanzar RuntimeException
            return null; 
        });
    }

    /**
     * Extrae de forma segura los valores de JSON inyectándolos en cada Label.
     * Solo debe ser ejecutado en Platform.runLater (Main JavaFX UI Thread)
     * para evitar que peticiones concurrentes rompan el Scene Graph.
     */
    private void updateUI(Book book) {
        if (book != null) {
            lblMainTitle.setText(book.getTitle());
            lblYear.setText(String.valueOf(book.getYear()));
            // Null-checks ternarios simples para evitar pintar "null" en blanco 
            // si la base de datos externa devuelve datos incompletos.
            lblPublisher.setText(book.getPublisher() != null ? book.getPublisher() : "Unknown");
            lblIsbn.setText(book.getIsbn() != null ? book.getIsbn() : "N/A");
            lblPages.setText(String.valueOf(book.getPages()));
        }
    }

    /**
     * Vuelve al inicio del contenedor maestro de navegación usando caché (Router).
     */
    @FXML
    void handleBack() {
        Router.navigateTo("catalog_view.fxml");
    }
}