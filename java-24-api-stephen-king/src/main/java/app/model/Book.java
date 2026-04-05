package app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Clase que representa un Libro.
 * Guarda los datos que nos devuelve la API.
 */
@JsonIgnoreProperties(ignoreUnknown = true) // Ignora los datos del JSON que no usamos
public class Book implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 1L;

    @JsonProperty("id")
    private int id;

    @JsonProperty("Year")
    private int year;

    @JsonProperty("Title")
    private String title;

    @JsonProperty("Publisher")
    private String publisher;

    @JsonProperty("ISBN")
    private String isbn;

    @JsonProperty("Pages")
    private int pages;

    /**
     * Constructor vacío necesario para que Jackson pueda crear los objetos.
     */
    public Book() {
    }

    // Solo usamos Getters porque los datos se rellenan automáticamente al leer el JSON
    public int getId() { return id; }

    public int getYear() { return year; }

    public String getTitle() { return title; }

    public String getPublisher() { return publisher; }

    public String getIsbn() { return isbn; }

    public int getPages() { return pages; }

    @Override
    public String toString() {
        return this.title + " (" + this.year + ")";
    }
}