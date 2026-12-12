package com.ejemplo.imc;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Punto de entrada de la aplicación JavaFX.
 *
 * <p>Carga la vista FXML y la hoja de estilos desde el classpath, por lo que
 * los recursos deben permanecer en {@code src/main/resources/fxml} y
 * {@code src/main/resources/css}.</p>
 */
public class MainApp extends Application {

    private static final String APP_TITLE = "Calculadora de IMC";
    private static final String FXML_RESOURCE = "/fxml/bmi_calculator.fxml";
    private static final String CSS_RESOURCE = "/css/styles.css";

    @Override
    public void start(Stage stage) {
        URL fxmlUrl = MainApp.class.getResource(FXML_RESOURCE);
        if (fxmlUrl == null) {
            showFatalError("No se encontró el archivo FXML:\n" + FXML_RESOURCE);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            URL cssUrl = MainApp.class.getResource(CSS_RESOURCE);
            if (cssUrl != null) {
                String stylesheet = cssUrl.toExternalForm();
                if (!root.getStylesheets().contains(stylesheet)) {
                    root.getStylesheets().add(stylesheet);
                }
            } else {
                System.err.println("Advertencia: no se encontró la hoja de estilos " + CSS_RESOURCE);
            }

            Scene scene = new Scene(root, 1000, 780);

            stage.setTitle(APP_TITLE);
            stage.setScene(scene);
            stage.setMinWidth(560);
            stage.setMinHeight(600);
            stage.show();
        } catch (Exception exception) {
            showFatalError("No se pudo cargar la aplicación.\n\n" + exception.getMessage());
        }
    }

    private void showFatalError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(APP_TITLE);
        alert.setHeaderText("Error al iniciar la aplicación");
        alert.setContentText(message);
        alert.showAndWait();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
