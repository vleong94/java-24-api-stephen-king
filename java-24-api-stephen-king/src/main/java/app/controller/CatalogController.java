package app.controller;

import app.core.Router;
import app.model.Book;
import app.service.LibraryService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la vista global del catálogo de la API.
 * Gestiona el enlace (Data Binding) entre los datos asíncronos y la interfaz visual (TableView).
 */
public class CatalogController extends BaseController implements Initializable {

    // Componentes inyectados en runtime desde el FXML correspondiente
    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, Integer> colId;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, Integer> colYear;
    @FXML private TableColumn<Book, String> colPublisher;
    @FXML private TableColumn<Book, String> colIsbn;

    private final LibraryService libraryService;

    public CatalogController() {
        this.libraryService = LibraryService.getInstance();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Enlaza propiedades de reflexión del Bean (Book.java) a cada columna (TableView config)
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colPublisher.setCellValueFactory(new PropertyValueFactory<>("publisher"));
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        // Mecanismo de reintento: Si el catálogo ya se cargó (por el HomeController) lo reutiliza.
        // Si falló (Ej: desconexión de 2 segundos), reintenta forzando la petición a la red.
        if (!libraryService.getCatalog().isEmpty()) {
            loadTableDataFromMemory();
        } else {
            fetchCatalogFromNetwork();
        }
    }

    /**
     * Guarda el ID del libro seleccionado en el contexto global (Service) 
     * antes de transicionar al FXML de detalle, simulando "State Passing".
     */
    @FXML
    void handleViewDetails() {
        Book selectedBook = booksTable.getSelectionModel().getSelectedItem();
        
        // Prevención de NullPointerException si el usuario clica sin seleccionar
        if (selectedBook != null) {
            libraryService.setSelectedBookId(selectedBook.getId());
            Router.navigateTo("book_detail_view.fxml");
        } else {
            showAlert("Warning", "Select a book from the table to view its details.", Alert.AlertType.WARNING);
        }
    }

    /**
     * Extrae la selección y la persiste en memoria. El Singleton notifica a las vistas
     * mediante la lista Observable sin necesidad de refrescos manuales en otras pantallas.
     */
    @FXML
    void handleAddToFavorites() {
        Book selectedBook = booksTable.getSelectionModel().getSelectedItem();
        
        if (selectedBook != null) {
            libraryService.addToFavorites(selectedBook.getId());
            showAlert("Success", selectedBook.getTitle() + " added to favorites.", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Warning", "Select a book from the table first.", Alert.AlertType.WARNING);
        }
    }

    /**
     * Envía las actualizaciones del modelo al bucle de la vista principal.
     */
    private void loadTableDataFromMemory() {
        Platform.runLater(() -> {
            ObservableList<Book> observableBooks = FXCollections.observableArrayList(libraryService.getCatalog());
            booksTable.setItems(observableBooks);
        });
    }

    /**
     * Dispara de nuevo el ciclo asíncrono a la API en caso de 'Cache Miss' grave.
     */
    private void fetchCatalogFromNetwork() {
        booksTable.setPlaceholder(new Label("Downloading data from the server..."));

        libraryService.loadCatalogFromApi().thenRun(this::loadTableDataFromMemory)
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        booksTable.setPlaceholder(new Label("Network failure."));
                        showAlert("Network Error", "Could not download the catalog: " + ex.getMessage(), Alert.AlertType.ERROR);
                    });
                    return null;
                });
    }
}