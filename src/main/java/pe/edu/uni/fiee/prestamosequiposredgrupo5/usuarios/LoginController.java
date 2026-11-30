
package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField campoUsuario;

    @FXML
    private PasswordField campoContrasena;

    @FXML
    private Label mensajeEstado;

    // Credenciales ficticias para la semana 13.
    private static final String USUARIO_PRUEBA = "operador_demo";
    private static final String CLAVE_PRUEBA = "Demo1234!";

    @FXML
    private void ingresar() {

        String usuario = campoUsuario.getText().trim();
        String contrasena = campoContrasena.getText();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mensajeEstado.setText(
                    "Debe ingresar usuario y contraseña."
            );
            return;
        }

        if (usuario.equals(USUARIO_PRUEBA)
                && contrasena.equals(CLAVE_PRUEBA)) {

            abrirMenuPrincipal();

        } else {
            mensajeEstado.setText(
                    "Usuario o contraseña incorrectos."
            );
        }
    }

    private void abrirMenuPrincipal() {

        try {
            var recurso = getClass().getResource(
                    "/pe/edu/uni/fiee/prestamosequiposredgrupo5/menu-principal.fxml"
            );

            if (recurso == null) {
                throw new IOException(
                        "No se encontró el menú principal."
                );
            }

            Parent menu = FXMLLoader.load(recurso);

            Stage stage = (Stage) campoUsuario
                    .getScene().getWindow();

            stage.setScene(new Scene(menu));
            stage.setTitle("Sistema de Préstamos - Grupo 5");
            stage.setMaximized(true);

        } catch (IOException e) {
            mensajeEstado.setText(
                    "Error al abrir el menú principal."
            );
            e.printStackTrace();
        }
    }
}
