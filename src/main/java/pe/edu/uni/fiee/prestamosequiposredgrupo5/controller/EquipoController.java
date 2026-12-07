package pe.edu.uni.fiee.prestamosequiposredgrupo5.controller;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.EquipoService;
import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class EquipoController {
    @FXML private TextField txtCodigoInventario, txtMarca, txtModelo;
    @FXML private TextField txtNumeroSerie, txtUbicacion, txtBuscar;
    @FXML private ComboBox<String> cmbTipo, cmbEstadoFisico;
    @FXML private TextArea txtObservaciones;
    @FXML private CheckBox chkActivo;
    @FXML private Label lblMensaje;
    @FXML private Button btnBuscar, btnMostrarTodos, btnLimpiar;
    @FXML private Button btnRegistrar, btnActualizar, btnDarBaja;
    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo, colTipo, colMarca;
    @FXML private TableColumn<Equipo, String> colModelo, colNumeroSerie;
    @FXML private TableColumn<Equipo, String> colUbicacion, colEstadoFisico;
    @FXML private TableColumn<Equipo, String> colActivo, colDisponible;

    private final ObservableList<Equipo> equipos = FXCollections.observableArrayList();
    private final Map<Integer, Boolean> disponibilidad = new HashMap<>();
    private FilteredList<Equipo> equiposFiltrados;
    private boolean edicionPermitida = false;
    private boolean datosCargados = false;

    @FXML public void initialize() {
        cmbTipo.getItems().setAll("ROUTER", "SWITCH", "PUNTO_ACCESO");
        cmbEstadoFisico.getItems().setAll("OPERATIVO", "DANADO", "MANTENIMIENTO");
        cmbEstadoFisico.setValue("OPERATIVO");
        chkActivo.setSelected(true);
        // La baja es una operación separada; el checkbox informa el estado.
        chkActivo.setDisable(true);
        configurarTabla();
        equiposFiltrados = new FilteredList<>(equipos, e -> true);
        tablaEquipos.setItems(equiposFiltrados);
        btnBuscar.setOnAction(e -> buscarEquipo());
        txtBuscar.setOnAction(e -> buscarEquipo());
        btnMostrarTodos.setOnAction(e -> mostrarTodos());
        btnLimpiar.setOnAction(e -> limpiarFormulario());
        btnRegistrar.setOnAction(e -> registrarEquipo());
        btnActualizar.setOnAction(e -> actualizarEquipo());
        btnDarBaja.setOnAction(e -> darBajaEquipo());
        tablaEquipos.getSelectionModel().selectedItemProperty()
            .addListener((obs, anterior, seleccionado) -> {
                if (seleccionado != null) mostrarEquipo(seleccionado);
                actualizarBotones();
            });
        cargarDatosReales();
    }

    // P44: el menú debe decidir este permiso desde la sesión autenticada.
    // El lanzador de prueba lo habilita únicamente en una BD ficticia local.
    public void setEdicionPermitida(boolean permitido) {
        edicionPermitida = permitido;
        actualizarBotones();
    }

    private void actualizarBotones() {
        Equipo e = tablaEquipos.getSelectionModel().getSelectedItem();
        boolean editar = edicionPermitida && datosCargados;
        btnRegistrar.setDisable(!editar || e != null);
        btnActualizar.setDisable(!editar || e == null || !e.isActivo());
        btnDarBaja.setDisable(!editar || e == null || !e.isActivo());
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(e -> texto(e.getValue().getCodigoInventario()));
        colTipo.setCellValueFactory(e -> texto(e.getValue().getTipo()));
        colMarca.setCellValueFactory(e -> texto(e.getValue().getMarca()));
        colModelo.setCellValueFactory(e -> texto(e.getValue().getModelo()));
        colNumeroSerie.setCellValueFactory(e -> texto(e.getValue().getNumeroSerie()));
        colUbicacion.setCellValueFactory(e -> texto(e.getValue().getUbicacion()));
        colEstadoFisico.setCellValueFactory(e -> texto(e.getValue().getEstadoFisico()));
        colActivo.setCellValueFactory(e -> texto(e.getValue().isActivo() ? "SI" : "NO"));
        colDisponible.setCellValueFactory(e -> texto(
            disponibilidad.getOrDefault(e.getValue().getIdEquipo(), false) ? "SI" : "NO"));
    }

    private SimpleStringProperty texto(String valor) {
        return new SimpleStringProperty(valor == null ? "" : valor);
    }

    private boolean cargarDatosReales() {
        try (Connection conexion = ConexionBD.conectar()) {
            List<EquipoService.FilaInventario> filas =
                new EquipoService(conexion).listarInventario();
            List<Equipo> nuevos = new ArrayList<>();
            disponibilidad.clear();
            for (var fila : filas) {
                nuevos.add(fila.equipo());
                disponibilidad.put(fila.equipo().getIdEquipo(), fila.disponible());
            }
            tablaEquipos.getSelectionModel().clearSelection();
            equipos.setAll(nuevos);
            tablaEquipos.refresh();
            datosCargados = true;
            lblMensaje.setText("Equipos registrados en SQL: " + equipos.size());
            actualizarBotones();
            return true;
        } catch (SecurityException e) {
            datosCargados = false;
            edicionPermitida = false;
            disponibilidad.clear();
            equipos.clear();
            actualizarBotones();
            lblMensaje.setText(e.getMessage());
            return false;
        } catch (SQLException e) {
            datosCargados = false;
            disponibilidad.clear();
            equipos.clear();
            actualizarBotones();
            errorSQL(e);
            return false;
        }
    }

    @FXML public void buscarEquipo() {
        String codigo = txtBuscar.getText().trim().toUpperCase(Locale.ROOT);
        if (!cargarDatosReales()) return;
        equiposFiltrados.setPredicate(e -> e.getCodigoInventario()
            .toUpperCase(Locale.ROOT).contains(codigo));
        lblMensaje.setText("Equipos encontrados: " + equiposFiltrados.size());
    }

    @FXML public void mostrarTodos() {
        txtBuscar.clear();
        equiposFiltrados.setPredicate(e -> true);
        cargarDatosReales();
    }

    private Equipo desdeFormulario(int id) {
        return new Equipo(id, txtCodigoInventario.getText().trim(),
            cmbTipo.getValue(), txtMarca.getText().trim(),
            txtModelo.getText().trim(), txtNumeroSerie.getText().trim(),
            txtUbicacion.getText().trim(), cmbEstadoFisico.getValue(),
            txtObservaciones.getText().trim(), true);
    }

    private void exigirEdicion() {
        if (!edicionPermitida || !datosCargados) {
            throw new IllegalArgumentException("Edición no autorizada o datos no disponibles.");
        }
    }

    private Equipo seleccionado() {
        Equipo e = tablaEquipos.getSelectionModel().getSelectedItem();
        if (e == null) throw new IllegalArgumentException("Selecciona un equipo.");
        return e;
    }

    @FXML public void registrarEquipo() {
        try {
            exigirEdicion();
            if (tablaEquipos.getSelectionModel().getSelectedItem() != null) {
                throw new IllegalArgumentException("Limpia el formulario para registrar.");
            }
            Equipo nuevo = desdeFormulario(0);
            try (Connection c = ConexionBD.conectar()) {
                new EquipoService(c).registrarEquipo(nuevo);
            }
            despuesDeGuardar("Equipo registrado correctamente.");
        } catch (IllegalArgumentException | SecurityException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) { errorSQL(e); }
    }

    @FXML public void actualizarEquipo() {
        try {
            exigirEdicion();
            Equipo e = desdeFormulario(seleccionado().getIdEquipo());
            try (Connection c = ConexionBD.conectar()) {
                new EquipoService(c).actualizarEquipo(e);
            }
            despuesDeGuardar("Equipo actualizado correctamente.");
        } catch (IllegalArgumentException | SecurityException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) { errorSQL(e); }
    }

    @FXML public void darBajaEquipo() {
        try {
            exigirEdicion();
            Equipo e = seleccionado();
            Alert aviso = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Dar de baja " + e.getCodigoInventario() + "?", ButtonType.YES, ButtonType.NO);
            if (aviso.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
            try (Connection c = ConexionBD.conectar()) {
                new EquipoService(c).darBajaEquipo(e.getIdEquipo());
            }
            despuesDeGuardar("Baja lógica registrada. Historial conservado.");
        } catch (IllegalArgumentException | SecurityException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) { errorSQL(e); }
    }

    private void despuesDeGuardar(String mensaje) {
        limpiarFormulario();
        txtBuscar.clear();
        equiposFiltrados.setPredicate(e -> true);
        if (cargarDatosReales()) lblMensaje.setText(mensaje);
        else lblMensaje.setText(mensaje + " No se pudo recargar; usa Mostrar todos.");
    }

    private void errorSQL(SQLException e) {
        for (SQLException actual = e; actual != null; actual = actual.getNextException()) {
            if (actual.getErrorCode() == 2601 || actual.getErrorCode() == 2627) {
                lblMensaje.setText("Código de inventario duplicado.");
                return;
            }
        }
        lblMensaje.setText("Error SQL: verifica conexión, permisos y datos. Código "
            + e.getErrorCode() + ".");
        // Evitar imprimir contraseñas, URL o datos de configuración.
        System.err.println("Inventario: SQLState=" + e.getSQLState()
            + ", código=" + e.getErrorCode());
    }

    private void mostrarEquipo(Equipo equipo) {
        txtCodigoInventario.setText(equipo.getCodigoInventario());
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtNumeroSerie.setText(Objects.toString(equipo.getNumeroSerie(), ""));
        txtUbicacion.setText(Objects.toString(equipo.getUbicacion(), ""));
        cmbTipo.setValue(equipo.getTipo());
        cmbEstadoFisico.setValue(equipo.getEstadoFisico());
        txtObservaciones.setText(Objects.toString(equipo.getObservaciones(), ""));
        chkActivo.setSelected(equipo.isActivo());
        lblMensaje.setText("Equipo seleccionado: " + equipo.getCodigoInventario());
    }

    @FXML public void limpiarFormulario() {
        tablaEquipos.getSelectionModel().clearSelection();
        txtCodigoInventario.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtNumeroSerie.clear();
        txtUbicacion.clear();
        txtObservaciones.clear();
        cmbTipo.setValue(null);
        cmbEstadoFisico.setValue("OPERATIVO");
        chkActivo.setSelected(true);
        lblMensaje.setText("Formulario limpiado.");
        actualizarBotones();
    }
}
