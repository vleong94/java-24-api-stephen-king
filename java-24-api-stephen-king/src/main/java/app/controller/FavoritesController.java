package app.controller;

import app.model.Book;
import app.service.FileService;
import app.service.LibraryService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la vista "Mis Favoritos".
 * Gestiona el Data Binding nativo y las operaciones I/O (Export/Import).
 */
public class FavoritesController extends BaseController implements Initializable {

    @FXML private TableView<Book> favoritesTable;
    @FXML private TableColumn<Book, Integer> colId;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, Integer> colYear;
    @FXML private TableColumn<Book, String> colPublisher;

    private final LibraryService libraryService;
    private final FileService fileService;
    private final File favoritesFile;

    public FavoritesController() {
        this.libraryService = LibraryService.getInstance();
        this.fileService = new FileService();
        // Definimos la ruta de I/O de manera dinámica en la carpeta Home del sistema huésped 
        // para prevenir errores de permisos de escritura (AccessDeniedException).
        String userHome = System.getProperty("user.home");
        this.favoritesFile = new File(userHome, "stephen_king_favorites.obj");
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colPublisher.setCellValueFactory(new PropertyValueFactory<>("publisher"));

        // Enlace por "Data Binding": TableView escuchará al ObservableList
        // y se repintará instantáneamente ante cualquier setAll() o add()
        // realizado desde otros controladores o hilos.
        favoritesTable.setItems(libraryService.getFavorites());
    }

    /**
     * Serializa (vuelca en disco duro) la lista en memoria como objeto binario.
     */
    @FXML
    void handleExport() {
        List<Book> currentFavorites = libraryService.getFavorites();
        
        // Evita escrituras en disco innecesarias y corrupciones de archivos.
        if (currentFavorites.isEmpty()) {
            showAlert("Export Error", "There are no books in favorites to export.", Alert.AlertType.WARNING);
            return;
        }

        try {
            fileService.exportFavorites(currentFavorites, favoritesFile);
            showAlert("Success", "Favorites exported successfully to favorites.obj", Alert.AlertType.INFORMATION);
        } catch (RuntimeException e) {
            showAlert("Fatal I/O Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Lee e hidrata los objetos de Java recuperándolos desde un disco local, 
     * inyectándolos de vuelta en el Singleton global de la aplicación.
     */
    @FXML
    void handleImport() {
        try {
            List<Book> importedBooks = fileService.importFavorites(favoritesFile);
            
            // Validación post-parseo para no machacar la tabla de forma indeseada.
            if (importedBooks.isEmpty()) {
                showAlert("Notice", "The file favorites.obj does not exist or is empty.", Alert.AlertType.INFORMATION);
            } else {
                // Modificar esta referencia en el Service disparará el Data Binding de la TableView
                libraryService.setFavorites(importedBooks);
                showAlert("Success", importedBooks.size() + " books have been imported.", Alert.AlertType.INFORMATION);
            }
        } catch (RuntimeException e) {
            showAlert("Deserialization Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}