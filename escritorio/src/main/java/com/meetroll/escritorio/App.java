package com.meetroll.escritorio;

import java.io.IOException;
import java.util.Locale;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Aplicación de escritorio de Meet&Roll. Abre la ventana principal (principal.fxml).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Fechas, calendarios y botones en español aunque Windows esté en otro idioma.
        Locale.setDefault(Locale.of("es", "ES"));

        FXMLLoader cargador = new FXMLLoader(App.class.getResource("principal.fxml"));
        Scene escena = new Scene(cargador.load(), 1100, 700);
        escena.getStylesheets().add(App.class.getResource("estilos.css").toExternalForm());

        stage.setTitle("Meet&Roll — Escritorio");
        stage.setMinWidth(960);
        stage.setMinHeight(620);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
