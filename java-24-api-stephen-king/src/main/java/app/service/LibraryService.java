package app.service;

import app.model.Book;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Servicio principal que usa el patrón Singleton.
 * Guarda los datos de los libros para no tener que descargarlos todo el rato.
 */
public class LibraryService {

    // Instancia única de la clase (Singleton)
    private static final LibraryService instance = new LibraryService();

    private List<Book> catalog;
    // Lista especial de JavaFX que avisa a las tablas cuando cambia su contenido
    private final ObservableList<Book> favorites;
    private final ApiService apiService;

    private LibraryService() {
        this.catalog = new ArrayList<>();
        this.favorites = FXCollections.observableArrayList();
        this.apiService = new ApiService();
    }

    public static LibraryService getInstance() {
        return instance;
    }

    /**
     * Descarga el catálogo de internet sin bloquear la pantalla (en segundo plano).
     */
    public CompletableFuture<Void> loadCatalogFromApi() {
        return apiService.fetchAllBooks()
                .thenAccept(books -> this.catalog = books);
    }

    public List<Book> getCatalog() {
        return this.catalog;
    }

    public ObservableList<Book> getFavorites() {
        return this.favorites;
    }

    /**
     * Añade un libro a la lista de favoritos buscando por su ID, 
     * comprobando antes que no esté repetido.
     */
    public void addToFavorites(int bookId) {
        Optional<Book> targetBook = this.catalog.stream()
                .filter(book -> book.getId() == bookId)
                .findFirst();

        targetBook.ifPresent(book -> {
            boolean alreadyExists = this.favorites.stream()
                    .anyMatch(fav -> fav.getId() == bookId);

            if (!alreadyExists) {
                this.favorites.add(book);
            }
        });
    }

    /**
     * Sustituye la lista de favoritos actual por una nueva (útil al importar).
     */
    public void setFavorites(List<Book> importedFavorites) {
        this.favorites.setAll(importedFavorites);
    }

    // Guarda qué libro hemos seleccionado para verlo luego en detalles
    private int selectedBookId = -1;

    public void setSelectedBookId(int id) {
        this.selectedBookId = id;
    }

    /**
     * Pide a la API los detalles completos del libro que hemos seleccionado.
     */
    public CompletableFuture<Book> loadDetailedBook() {
        if (this.selectedBookId == -1) {
            return CompletableFuture.failedFuture(new IllegalStateException("No book selected."));
        }
        return apiService.fetchBookById(this.selectedBookId);
    }
}