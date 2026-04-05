package app.service;

import app.model.Book;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Aísla toda la lógica de persistencia de datos (I/O) en disco físico.
 */
public class FileService {

    /**
     * Serializa (guarda) la lista de libros en el archivo especificado.
     */
    public void exportFavorites(List<Book> favorites, File file) {
        // Uso de try-with-resources asegura el cierre automático del stream (no memory leaks)
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(favorites);
        } catch (IOException e) {
            throw new RuntimeException("I/O Failure: Impossible to write to disk - " + e.getMessage(), e);
        }
    }

    /**
     * Deserializa (carga) la lista de libros del archivo de vuelta a memoria.
     */
    @SuppressWarnings("unchecked") // El unchecked cast es seguro debido al serialVersionUID de la clase Book
    public List<Book> importFavorites(File file) {
        if (!file.exists()) {
            return new ArrayList<>(); // Fallback seguro (prevención de FileNotFoundException)
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            // Conversión nativa del objeto binario a List de Java
            return (List<Book>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Deserialization Failure: Corrupt or incompatible file - " + e.getMessage(), e);
        }
    }
}