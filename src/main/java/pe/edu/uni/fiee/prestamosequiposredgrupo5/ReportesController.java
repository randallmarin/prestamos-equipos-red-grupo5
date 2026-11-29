package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ReportesController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String CONSULTA_HISTORIAL = "Historial general de préstamos";
    private static final String CONSULTA_ABIERTOS = "Préstamos abiertos (Activos y Vencidos)";
    private static final String CONSULTA_VENCIDOS = "Préstamos vencidos";
    private static final String CONSULTA_DEVUELTOS = "Historial de devoluciones";

    @FXML private ComboBox<String> cbTipoConsulta;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtBusqueda;
    @FXML private DatePicker dpFechaDesde;
    @FXML private DatePicker dpFechaHasta;
    @FXML private Label lblMensajeFiltro;
    @FXML private Label lblResumen;

    @FXML private TableView<RegistroReporte> tblReportes;
    @FXML private TableColumn<RegistroReporte, String> colId;
    @FXML private TableColumn<RegistroReporte, String> colEstudiante;
    @FXML private TableColumn<RegistroReporte, String> colEquipo;
    @FXML private TableColumn<RegistroReporte, String> colFechaPrestamo;
    @FXML private TableColumn<RegistroReporte, String> colFechaPrevista;
    @FXML private TableColumn<RegistroReporte, String> colFechaDevolucion;
    @FXML private TableColumn<RegistroReporte, String> colSituacion;
    @FXML private TableColumn<RegistroReporte, String> colCondicionRetorno;

    private final ObservableList<RegistroReporte> datosFicticios = FXCollections.observableArrayList();
    private final ObservableList<RegistroReporte> datosFiltrados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        cargarDatosFicticios();
        aplicarFiltros();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().idPrestamo())));
        colEstudiante.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().codigoEstudiante() + " - " + c.getValue().nombreEstudiante()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().codigoEquipo() + " (" + c.getValue().descripcionEquipo() + ")"));
        colFechaPrestamo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().fechaPrestamo().format(FORMATO_FECHA)));
        colFechaPrevista.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().fechaPrevista().format(FORMATO_FECHA)));
        colFechaDevolucion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().fechaDevolucion() != null ? c.getValue().fechaDevolucion().format(FORMATO_FECHA) : "-"));
        colSituacion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().calcularSituacion()));
        colCondicionRetorno.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().condicionRetorno() != null ? c.getValue().condicionRetorno() : "-"));

        tblReportes.setItems(datosFiltrados);
    }

    private void configurarFiltros() {
        cbTipoConsulta.setItems(FXCollections.observableArrayList(
                CONSULTA_HISTORIAL,
                CONSULTA_ABIERTOS,
                CONSULTA_VENCIDOS,
                CONSULTA_DEVUELTOS
        ));
        cbTipoConsulta.setValue(CONSULTA_HISTORIAL);

        cbEstado.setItems(FXCollections.observableArrayList("TODOS", "ACTIVO", "DEVUELTO", "VENCIDO"));
        cbEstado.setValue("TODOS");

        cbTipoConsulta.setOnAction(e -> aplicarFiltros());
        cbEstado.setOnAction(e -> aplicarFiltros());
    }

    private void cargarDatosFicticios() {
        LocalDate hoy = LocalDate.now();

        datosFicticios.setAll(List.of(
                // Préstamo ACTIVO (sin devolución y fecha prevista futura)
                new RegistroReporte(101, "EST-001", "Ana Torres", "RT-001", "Router Cisco 2911",
                        hoy.minusDays(1), hoy.plusDays(3), null, null),

                // Préstamo DEVUELTO operativo
                new RegistroReporte(102, "EST-002", "Carlos Mendoza", "SW-004", "Switch Cisco 2960",
                        hoy.minusDays(10), hoy.minusDays(7), hoy.minusDays(7), "OPERATIVO"),

                // Préstamo VENCIDO (sin devolución y fecha prevista pasada)
                new RegistroReporte(103, "EST-003", "Lucía Paredes", "AP-002", "Access Point Ubiquiti",
                        hoy.minusDays(8), hoy.minusDays(2), null, null),

                // Préstamo DEVUELTO con daño
                new RegistroReporte(104, "EST-004", "Diego Quispe", "RT-003", "Router MikroTik RB750",
                        hoy.minusDays(15), hoy.minusDays(12), hoy.minusDays(11), "DANADO"),

                // Otro préstamo ACTIVO
                new RegistroReporte(105, "EST-005", "Valeria Rojas", "SW-009", "Switch TP-Link 24P",
                        hoy, hoy.plusDays(5), null, null)
        ));
    }

    @FXML
    private void aplicarFiltros() {
        lblMensajeFiltro.setText("");

        LocalDate desde = dpFechaDesde.getValue();
        LocalDate hasta = dpFechaHasta.getValue();

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            lblMensajeFiltro.setText("La fecha 'Desde' no puede ser mayor que 'Hasta'.");
            datosFiltrados.clear();
            actualizarResumen();
            return;
        }

        String tipoConsulta = cbTipoConsulta.getValue();
        String estadoSeleccionado = cbEstado.getValue();
        String texto = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase(Locale.ROOT);

        List<RegistroReporte> resultado = datosFicticios.stream()
                .filter(r -> coincideTipoConsulta(r, tipoConsulta))
                .filter(r -> "TODOS".equals(estadoSeleccionado) || r.calcularSituacion().equals(estadoSeleccionado))
                .filter(r -> desde == null || !r.fechaPrestamo().isBefore(desde))
                .filter(r -> hasta == null || !r.fechaPrestamo().isAfter(hasta))
                .filter(r -> texto.isEmpty()
                        || r.codigoEstudiante().toLowerCase(Locale.ROOT).contains(texto)
                        || r.nombreEstudiante().toLowerCase(Locale.ROOT).contains(texto)
                        || r.codigoEquipo().toLowerCase(Locale.ROOT).contains(texto)
                        || r.descripcionEquipo().toLowerCase(Locale.ROOT).contains(texto))
                .toList();

        datosFiltrados.setAll(resultado);
        actualizarResumen();
    }

    private boolean coincideTipoConsulta(RegistroReporte r, String tipoConsulta) {
        String situacion = r.calcularSituacion();
        return switch (tipoConsulta) {
            case CONSULTA_ABIERTOS -> "ACTIVO".equals(situacion) || "VENCIDO".equals(situacion);
            case CONSULTA_VENCIDOS -> "VENCIDO".equals(situacion);
            case CONSULTA_DEVUELTOS -> "DEVUELTO".equals(situacion);
            default -> true; // CONSULTA_HISTORIAL
        };
    }

    @FXML
    private void limpiarFiltros() {
        cbTipoConsulta.setValue(CONSULTA_HISTORIAL);
        cbEstado.setValue("TODOS");
        txtBusqueda.clear();
        dpFechaDesde.setValue(null);
        dpFechaHasta.setValue(null);
        lblMensajeFiltro.setText("");
        aplicarFiltros();
    }

    private void actualizarResumen() {
        int total = datosFiltrados.size();
        lblResumen.setText(total == 1 ? "Mostrando 1 registro" : "Mostrando " + total + " registros");
    }

    public record RegistroReporte(
            int idPrestamo,
            String codigoEstudiante,
            String nombreEstudiante,
            String codigoEquipo,
            String descripcionEquipo,
            LocalDate fechaPrestamo,
            LocalDate fechaPrevista,
            LocalDate fechaDevolucion,
            String condicionRetorno
    ) {
        public String calcularSituacion() {
            if (fechaDevolucion != null) {
                return "DEVUELTO";
            }
            if (fechaPrevista.isBefore(LocalDate.now())) {
                return "VENCIDO";
            }
            return "ACTIVO";
        }
    }
}