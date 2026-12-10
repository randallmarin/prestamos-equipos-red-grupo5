package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.ServicioAutenticacion;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.SesionUsuario;

import java.sql.SQLException;

public class PrestamosDemoApplication extends Application {

    private final ServicioAutenticacion autenticacion =
            new ServicioAutenticacion();

    @Override
    public void start(Stage stage) throws Exception {

        SesionUsuario.cerrar();

        if (!iniciarSesion()) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("prestamos.fxml")
        );

        stage.setScene(new Scene(loader.load(), 780, 650));

        stage.setTitle(
                "UNI-FIEE | M3 - Prestamos SQL Server"
        );

        stage.setOnHidden(event -> SesionUsuario.cerrar());

        stage.show();
    }
    private boolean iniciarSesion() {
        while (true) {

            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("UNI-FIEE | Inicio de sesion");
            dialog.setHeaderText(
                    "Ingrese sus credenciales del sistema"
            );

            ButtonType ingresar = new ButtonType(
                    "Ingresar",
                    ButtonBar.ButtonData.OK_DONE
            );

            dialog.getDialogPane().getButtonTypes().addAll(
                    ingresar,
                    ButtonType.CANCEL
            );

            TextField usuario = new TextField();
            PasswordField contrasena = new PasswordField();

            usuario.setPromptText("Usuario");
            contrasena.setPromptText("Contrasena");

            GridPane panel = new GridPane();

            panel.setHgap(10);
            panel.setVgap(10);
            panel.setPadding(new Insets(20));

            panel.add(new Label("Usuario:"), 0, 0);
            panel.add(usuario, 1, 0);

            panel.add(new Label("Contrasena:"), 0, 1);
            panel.add(contrasena, 1, 1);

            dialog.getDialogPane().setContent(panel);

            var respuesta = dialog.showAndWait();

            if (respuesta.isEmpty()
                    || respuesta.get() != ingresar) {

                contrasena.clear();
                return false;
            }

            try {

                var resultado = autenticacion.autenticar(
                        usuario.getText(),
                        contrasena.getText()
                );

                contrasena.clear();

                if (resultado.isPresent()) {

                    SesionUsuario.iniciar(resultado.get());

                    System.out.println(
                            "SESION INICIADA CORRECTAMENTE"
                    );

                    System.out.println(
                            "Usuario: "
                                    + resultado.get().getNombreUsuario()
                    );

                    System.out.println(
                            "Rol: "
                                    + resultado.get().getRol()
                    );

                    return true;
                }

                mostrarError(
                        "Credenciales incorrectas o usuario inactivo."
                );

            } catch (SQLException ex) {

                contrasena.clear();

                ex.printStackTrace();

                mostrarError(
                        "No se pudo autenticar en SQL Server."
                );
            }
        }
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Error de autenticacion");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    @Override
    public void stop() {
        SesionUsuario.cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}