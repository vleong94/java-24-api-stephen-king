package app.service;

import app.model.Book;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Clase que se encarga de pedir los datos a la API de internet.
 */
public class ApiService {

    private static final String BASE_URL = "https://stephen-king-api.onrender.com/api";
    // Usamos el mismo cliente HTTP para todas las peticiones
    private final HttpClient httpClient;
    // ObjectMapper sirve para convertir el texto JSON en objetos Java (Book)
    private final ObjectMapper objectMapper;

    public ApiService() {
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Pide la lista de todos los libros a la API.
     * Devuelve un CompletableFuture para que la pantalla no se quede "congelada" mientras descarga.
     */
    public CompletableFuture<List<Book>> fetchAllBooks() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/books"))
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenApply(this::parseBooksResponse);
    }

    /**
     * Convierte el texto JSON en una Lista de Libros.
     */
    private List<Book> parseBooksResponse(String jsonBody) {
        try {
            // Buscamos la lista dentro de la propiedad "data" del JSON
            JsonNode rootNode = objectMapper.readTree(jsonBody);
            JsonNode dataNode = rootNode.get("data");
            
            return objectMapper.readValue(
                    dataNode.traverse(),
                    new TypeReference<List<Book>>() {}
            );
        } catch (java.io.IOException e) {
            throw new RuntimeException("Fatal error during JSON parsing: " + e.getMessage(), e);
        }
    }

    /**
     * Pide a la API los datos de un solo libro usando su ID.
     */
    public CompletableFuture<Book> fetchBookById(int bookId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/book/" + bookId))
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenApply(this::parseSingleBookResponse);
    }

    /**
     * Convierte el texto JSON en un solo objeto Libro.
     */
    private Book parseSingleBookResponse(String jsonBody) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonBody);
            JsonNode dataNode = rootNode.get("data");
            return objectMapper.readValue(dataNode.traverse(), Book.class);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Fatal error during JSON detail parsing: " + e.getMessage(), e);
        }
    }
}