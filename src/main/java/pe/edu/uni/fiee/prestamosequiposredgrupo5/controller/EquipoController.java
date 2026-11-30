package pe.edu.uni.fiee.prestamosequiposredgrupo5.controller;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.model.Equipo;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;

import java.util.Set;
import java.util.Locale;

public class EquipoController {

    @FXML private TextField txtCodigoInventario;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtNumeroSerie;
    @FXML private TextField txtUbicacion;
    @FXML private TextField txtBuscar;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstadoFisico;

    @FXML private TextArea txtObservaciones;
    @FXML private CheckBox chkActivo;
    @FXML private Label lblMensaje;

    @FXML private Button btnBuscar;
    @FXML private Button btnMostrarTodos;
    @FXML private Button btnLimpiar;
    @FXML private Button btnRegistrar;
    @FXML private Button btnActualizar;
    @FXML private Button btnDarBaja;

    @FXML private TableView<Equipo> tablaEquipos;

    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colMarca;
    @FXML private TableColumn<Equipo, String> colModelo;
    @FXML private TableColumn<Equipo, String> colNumeroSerie;
    @FXML private TableColumn<Equipo, String> colUbicacion;
    @FXML private TableColumn<Equipo, String> colEstadoFisico;
    @FXML private TableColumn<Equipo, String> colActivo;
    @FXML private TableColumn<Equipo, String> colDisponible;

    private final ObservableList<Equipo> equipos =
            FXCollections.observableArrayList();

    private FilteredList<Equipo> equiposFiltrados;

    // Equipos con prestamos abiertos simulados
    private final Set<Integer> prestamosAbiertos =
            Set.of(2, 5);

    @FXML
    public void initialize() {

        cmbTipo.getItems().setAll(
                "ROUTER",
                "SWITCH",
                "PUNTO_ACCESO"
        );

        cmbEstadoFisico.getItems().setAll(
                "OPERATIVO",
                "DANADO",
                "MANTENIMIENTO"
        );

        cmbEstadoFisico.setValue("OPERATIVO");
        chkActivo.setSelected(true);

        configurarTabla();
        cargarDatosSimulados();

        equiposFiltrados =
                new FilteredList<>(equipos, e -> true);

        tablaEquipos.setItems(equiposFiltrados);

        btnBuscar.setOnAction(e -> buscarEquipo());
        txtBuscar.setOnAction(e -> buscarEquipo());
        btnMostrarTodos.setOnAction(e -> mostrarTodos());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // Operaciones pendientes de implementacion
        btnRegistrar.setDisable(true);
        btnActualizar.setDisable(true);
        btnDarBaja.setDisable(true);

        tablaEquipos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        mostrarEquipo(seleccionado);
                    }
                });

        lblMensaje.setText(
                "Modo simulación: 7 equipos registrados."
        );
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(e ->
                texto(e.getValue().getCodigoInventario()));

        colTipo.setCellValueFactory(e ->
                texto(e.getValue().getTipo()));

        colMarca.setCellValueFactory(e ->
                texto(e.getValue().getMarca()));

        colModelo.setCellValueFactory(e ->
                texto(e.getValue().getModelo()));

        colNumeroSerie.setCellValueFactory(e ->
                texto(e.getValue().getNumeroSerie()));

        colUbicacion.setCellValueFactory(e ->
                texto(e.getValue().getUbicacion()));

        colEstadoFisico.setCellValueFactory(e ->
                texto(e.getValue().getEstadoFisico()));

        colActivo.setCellValueFactory(e ->
                texto(e.getValue().isActivo() ? "Sí" : "No"));

        colDisponible.setCellValueFactory(e ->
                texto(estaDisponible(e.getValue())
                        ? "Sí" : "No"));
    }

    private SimpleStringProperty texto(String valor) {
        return new SimpleStringProperty(
                valor == null ? "" : valor
        );
    }

    private boolean estaDisponible(Equipo equipo) {

        return equipo.isActivo()
                && "OPERATIVO".equals(equipo.getEstadoFisico())
                && !prestamosAbiertos.contains(
                        equipo.getIdEquipo()
                );
    }

    private void cargarDatosSimulados() {

        equipos.setAll(

            new Equipo(
                1, "RT-001", "ROUTER",
                "Cisco", "ISR 1100", "DEMO-RT1",
                "Lab A", "OPERATIVO", "", true
            ),

            new Equipo(
                2, "SW-002", "SWITCH",
                "TP-Link", "TL-SG108", "DEMO-SW2",
                "Lab A", "OPERATIVO", "", true
            ),

            new Equipo(
                3, "AP-003", "PUNTO_ACCESO",
                "Ubiquiti", "UniFi AP", "",
                "Lab A", "OPERATIVO", "", true
            ),

            new Equipo(
                4, "SW-004", "SWITCH",
                "Cisco", "Catalyst 2960", "",
                "Lab A", "MANTENIMIENTO", "", true
            ),

            new Equipo(
                5, "RT-005", "ROUTER",
                "MikroTik", "hEX", "",
                "Lab A", "OPERATIVO", "", true
            ),

            new Equipo(
                6, "RT-006", "ROUTER",
                "Cisco", "ISR 1100", "",
                "Lab A", "DANADO",
                "Daño físico", true
            ),

            new Equipo(
                7, "SW-007", "SWITCH",
                "TP-Link", "TL-SG108", "",
                "Lab A", "OPERATIVO",
                "Baja lógica", false
            )
        );
    }

    @FXML
    public void buscarEquipo() {

        String codigo = txtBuscar.getText()
                .trim()
                .toUpperCase(Locale.ROOT);

        equiposFiltrados.setPredicate(e ->
                e.getCodigoInventario()
                    .toUpperCase(Locale.ROOT)
                    .contains(codigo)
        );

        lblMensaje.setText(
                "Equipos encontrados: "
                + equiposFiltrados.size()
        );
    }

    @FXML
    public void mostrarTodos() {

        txtBuscar.clear();

        equiposFiltrados.setPredicate(e -> true);

        lblMensaje.setText(
                "Total de equipos: " + equipos.size()
        );
    }

    private void mostrarEquipo(Equipo equipo) {

        txtCodigoInventario.setText(
                equipo.getCodigoInventario());

        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtNumeroSerie.setText(equipo.getNumeroSerie());
        txtUbicacion.setText(equipo.getUbicacion());

        cmbTipo.setValue(equipo.getTipo());

        cmbEstadoFisico.setValue(
                equipo.getEstadoFisico());

        txtObservaciones.setText(
                equipo.getObservaciones());

        chkActivo.setSelected(equipo.isActivo());

        lblMensaje.setText(
                "Equipo seleccionado: "
                + equipo.getCodigoInventario()
        );
    }

    @FXML
    public void limpiarFormulario() {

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
    }
}
