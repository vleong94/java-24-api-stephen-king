package app.core;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase que se encarga de cambiar de pantalla.
 * Guarda las pantallas ya cargadas para que la app vaya más rápido.
 */
public class Router {

    private static BorderPane rootLayout;
    private static final Map<String, Parent> viewCache = new HashMap<>();

    public static void setRootLayout(BorderPane layout) {
        rootLayout = layout;
    }

    /**
     * Pone una nueva vista en el centro de la pantalla principal.
     */
    public static void navigateTo(String fxmlFileName) {
        if (rootLayout == null) {
            throw new IllegalStateException("Routing Failure: RootLayout not initialized.");
        }

        try {
            Parent view = viewCache.get(fxmlFileName);

            // Si la vista no está guardada, la carga desde el archivo FXML
            if (view == null) {
                URL fileUrl = Router.class.getResource("/app/view/" + fxmlFileName);

                if (fileUrl == null) {
                    throw new IOException("FXML file not found in Classpath: /app/view/" + fxmlFileName);
                }

                view = FXMLLoader.load(fileUrl);
                viewCache.put(fxmlFileName, view); // Guarda la vista para la próxima vez
            }

            rootLayout.setCenter(view);

            // Oculta el menú de la izquierda si estamos en la pantalla de inicio
            if (rootLayout.getLeft() != null) {
                boolean isHome = fxmlFileName.equals("home_view.fxml");
                rootLayout.getLeft().setVisible(!isHome);
                rootLayout.getLeft().setManaged(!isHome);
            }

        } catch (IOException e) {
            throw new RuntimeException("Fatal Error: Impossible to render view " + fxmlFileName + " - " + e.getMessage(), e);
        }
    }
}