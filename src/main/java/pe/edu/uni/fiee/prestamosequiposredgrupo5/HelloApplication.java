
package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        var recurso = HelloApplication.class.getResource(
                "login-view.fxml"
        );

        if (recurso == null) {
            throw new IOException(
                    "No se encontró la interfaz de inicio de sesión."
            );
        }

        FXMLLoader fxmlLoader = new FXMLLoader(recurso);

        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("Inicio de sesión - Grupo 5");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
