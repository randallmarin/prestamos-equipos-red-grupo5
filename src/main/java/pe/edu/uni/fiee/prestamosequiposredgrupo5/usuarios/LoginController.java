package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.concurrent.Task;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML
    private TextField campoUsuario;

    @FXML
    private PasswordField campoContrasena;

    @FXML
    private Label mensajeEstado;

    private final ServicioAutenticacion servicio =
            new ServicioAutenticacion();

    private boolean autenticando = false;

    @FXML
    private void ingresar() {

        if (autenticando) {
            return;
        }

        String usuario = campoUsuario.getText().trim();
        String contrasena = campoContrasena.getText();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mensajeEstado.setText(
                    "Debe ingresar usuario y contraseña.");
            return;
        }

        SesionUsuario.cerrar();

        autenticando = true;
        campoUsuario.setDisable(true);
        campoContrasena.setDisable(true);

        mensajeEstado.setText("Verificando credenciales...");

        Task<Optional<Usuario>> tarea = new Task<>() {

            @Override
            protected Optional<Usuario> call() throws Exception {
                return servicio.autenticar(usuario, contrasena);
            }
        };

        tarea.setOnSucceeded(evento -> {

            finalizarAutenticacion();

            Optional<Usuario> resultado = tarea.getValue();

            if (resultado.isPresent()) {

                SesionUsuario.iniciar(resultado.get());
                abrirMenuPrincipal();

            } else {
                mensajeEstado.setText(
                        "Usuario o contraseña incorrectos.");
            }
        });

        tarea.setOnFailed(evento -> {

            finalizarAutenticacion();
            SesionUsuario.cerrar();

            mensajeEstado.setText(
                    "No se pudo conectar con la base de datos.");
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void finalizarAutenticacion() {

        autenticando = false;
        campoUsuario.setDisable(false);
        campoContrasena.setDisable(false);
        campoContrasena.clear();
    }

    private void abrirMenuPrincipal() {

        try {
            var recurso = getClass().getResource(
                    "/pe/edu/uni/fiee/prestamosequiposredgrupo5/menu-principal.fxml"
            );

            if (recurso == null) {
                throw new IOException(
                        "No se encontró el menú principal.");
            }

            Parent menu = FXMLLoader.load(recurso);

            Stage stage = (Stage) campoUsuario
                    .getScene().getWindow();

            stage.setScene(new Scene(menu));
            stage.setTitle("Sistema de Préstamos - Grupo 5");
            stage.setMaximized(true);

        } catch (IOException e) {

            SesionUsuario.cerrar();

            mensajeEstado.setText(
                    "Error al abrir el menú principal.");
        }
    }
}