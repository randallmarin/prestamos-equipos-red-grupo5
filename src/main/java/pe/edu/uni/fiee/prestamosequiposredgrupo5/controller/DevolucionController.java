package pe.edu.uni.fiee.prestamosequiposredgrupo5.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.PrestamoActivoDTO;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.DevolucionService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.Usuario;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DevolucionController {
    @FXML private TextField txtBuscar;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnCancelar;
    @FXML private Button btnRegistrar;

    @FXML private TableView<PrestamoActivoDTO> tablaPrestamos;
    @FXML private TableColumn<PrestamoActivoDTO, String> colCodigo;
    @FXML private TableColumn<PrestamoActivoDTO, String> colEstudiante;
    @FXML private TableColumn<PrestamoActivoDTO, String> colEquipo;
    @FXML private TableColumn<PrestamoActivoDTO, String> colFecha;
    @FXML private TableColumn<PrestamoActivoDTO, String> colFechaPrevista;
    @FXML private TableColumn<PrestamoActivoDTO, String> colEstado;

    @FXML private Label lblPrestamoSeleccionado;
    @FXML private DatePicker dpFechaDevolucion;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private TextArea txtObservaciones;

    private final DevolucionService servicio = new DevolucionService();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Usuario temporal para las pruebas de la semana 13.
    // Se reemplazará por el usuario autenticado al integrar el módulo de usuarios.
    private final Usuario usuarioDemo =
            new Usuario(1, "admin-demo", "", "ADMIN", true);

    @FXML
    private void initialize() {
        configurarColumnas();
        dpFechaDevolucion.setValue(LocalDate.now());
        tablaPrestamos.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> mostrarSeleccion(seleccionado));
        cargarPrestamos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getCodigoPrestamo()));
        colEstudiante.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getNombreEstudiante()));
        colEquipo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getDescripcionEquipo()));
        colFecha.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getFechaPrestamo().format(formatoFecha)));
        colFechaPrevista.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getFechaPrevista().format(formatoFecha)));
        colEstado.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getEstado()));
    }

    private void cargarPrestamos() {
        tablaPrestamos.getItems().setAll(servicio.listarPrestamosActivos());
    }

    @FXML
    private void buscarPrestamos() {
        tablaPrestamos.getItems().setAll(
                servicio.buscarPrestamosActivos(txtBuscar.getText()));
        tablaPrestamos.getSelectionModel().clearSelection();
    }

    @FXML
    private void limpiarBusqueda() {
        txtBuscar.clear();
        cargarPrestamos();
        tablaPrestamos.getSelectionModel().clearSelection();
    }

    private void mostrarSeleccion(PrestamoActivoDTO prestamo) {
        if (prestamo == null) {
            lblPrestamoSeleccionado.setText("Seleccione un préstamo de la tabla.");
            return;
        }
        lblPrestamoSeleccionado.setText(
                "Seleccionado: " + prestamo.getCodigoPrestamo()
                + " | " + prestamo.getNombreEstudiante()
                + " | " + prestamo.getEquipo().getCodigoInventario());
    }

    @FXML
    private void registrarDevolucion() {
        PrestamoActivoDTO seleccionado =
                tablaPrestamos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione un préstamo",
                    "Debe seleccionar un préstamo activo de la tabla.");
            return;
        }

        try {
            servicio.registrarDevolucion(
                    seleccionado.getIdPrestamo(),
                    dpFechaDevolucion.getValue(),
                    cmbCondicion.getValue(),
                    txtObservaciones.getText(),
                    usuarioDemo);

            cargarPrestamos();
            tablaPrestamos.getSelectionModel().clearSelection();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Devolución registrada",
                    "La devolución se registró correctamente en los datos ficticios.");
        } catch (IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo registrar",
                    ex.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        tablaPrestamos.getSelectionModel().clearSelection();
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        dpFechaDevolucion.setValue(LocalDate.now());
        cmbCondicion.getSelectionModel().clearSelection();
        txtObservaciones.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
