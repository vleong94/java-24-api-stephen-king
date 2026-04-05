package app.controller;

import javafx.scene.control.Alert;

/**
 * Superclase para todos los controladores visuales.
 * Evita la duplicación del código común utilizado en la interacción con el usuario.
 */
public abstract class BaseController {

    /**
     * Levanta un diálogo modal del sistema que detiene la app hasta que el usuario interacciona.
     */
    protected void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null); // Eliminamos el texto de cabecera para un diseño más plano
        alert.setContentText(content);
        
        // Función asíncrona pero bloqueante (showAndWait) de la UI
        alert.showAndWait();
    }
}