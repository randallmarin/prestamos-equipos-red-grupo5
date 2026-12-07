package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.SesionUsuario;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso;

import java.io.IOException;
import java.net.URL;

public class MenuPrincipalController {

    @FXML
    private StackPane contenedorContenido;

    private Node pantallaInicio;
    private Parent vistaEstudiantes;

    @FXML
    private void initialize() {
        pantallaInicio = contenedorContenido.getChildren().get(0);
    }

    @FXML
    private void mostrarInicio() {
        contenedorContenido.getChildren().setAll(pantallaInicio);
    }

    @FXML
    private void abrirEstudiantes() {
        if (!autorizar(Permiso.CONSULTAR_ESTUDIANTES)) return;
        try {
            if (vistaEstudiantes == null) {
                vistaEstudiantes = cargarVista("estudiantes-view.fxml");
            }

            mostrarVista(vistaEstudiantes);

        } catch (IOException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void abrirEquipos() {
        if (!autorizar(Permiso.CONSULTAR_INVENTARIO)) return;
        try {
            URL recurso = getClass().getResource("equipos.fxml");
            if (recurso == null) throw new IOException("No se encontro equipos.fxml");
            FXMLLoader loader = new FXMLLoader(recurso);
            Parent vista = loader.load();
            pe.edu.uni.fiee.prestamosequiposredgrupo5.controller.EquipoController controlador = loader.getController();
            controlador.setEdicionPermitida(PermisosUsuario.puedeModificarInventario());
            mostrarVista(vista);
        } catch (IOException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void abrirPrestamos() {
        if (autorizar(Permiso.CONSULTAR_PRESTAMOS)) cargarModulo("prestamos.fxml");
    }

    @FXML
    private void abrirDevoluciones() {
        if (autorizar(Permiso.CONSULTAR_DEVOLUCIONES)) cargarModulo("devoluciones.fxml");
    }

    @FXML
    private void abrirReportes() {
        if (autorizar(Permiso.CONSULTAR_REPORTES)) cargarModulo("reportes.fxml");
    }

    private boolean autorizar(Permiso permiso) {
        if (PermisosUsuario.puede(permiso)) return true;
        mostrarError("No tiene una sesion autorizada para abrir este modulo.");
        return false;
    }

    private Parent cargarVista(String archivo) throws IOException {

        URL recurso = getClass().getResource(archivo);

        if (recurso == null) {
            throw new IOException(
                    "El módulo todavía no está integrado: " + archivo
            );
        }

        return FXMLLoader.load(recurso);
    }

    private void cargarModulo(String archivo) {
        try {
            mostrarVista(cargarVista(archivo));
        } catch (IOException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarVista(Parent vista) {

        ScrollPane scroll = new ScrollPane();

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        contenedorContenido.getChildren().clear();

        scroll.setContent(vista);
        contenedorContenido.getChildren().add(scroll);
    }

    @FXML
    private void cerrarSesion() {

        try {
            Parent login = cargarVista("login-view.fxml");

            Stage stage = (Stage) contenedorContenido
                    .getScene().getWindow();

            // Eliminar los datos del usuario autenticado.
            SesionUsuario.cerrar();
            vistaEstudiantes = null;

            stage.setMaximized(false);
            stage.setScene(new Scene(login));
            stage.setTitle("Inicio de sesión - Grupo 5");
            stage.sizeToScene();
            stage.centerOnScreen();

        } catch (IOException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Sistema de préstamos");
        alerta.setHeaderText("No se pudo abrir la interfaz");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}