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
import pe.edu.uni.fiee.prestamosequiposredgrupo5.ReporteService.RegistroReporte;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportesController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML private ComboBox<String> cbTipoConsulta;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbOrden;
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
    @FXML private TableColumn<RegistroReporte, String> colEstadoAlmacenado;
    @FXML private TableColumn<RegistroReporte, String> colSituacion;
    @FXML private TableColumn<RegistroReporte, String> colCondicionRetorno;

    private final ReporteService reporteService = new ReporteService();
    private final ObservableList<RegistroReporte> datosFiltrados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        aplicarFiltros();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().idPrestamo())));
        colEstudiante.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().codigoEstudiante() + " - " + c.getValue().nombreEstudiante()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().codigoEquipo() + " (" + c.getValue().descripcionEquipo() + ")"));
        colFechaPrestamo.setCellValueFactory(c -> new SimpleStringProperty(formatearFecha(c.getValue().fechaPrestamo())));
        colFechaPrevista.setCellValueFactory(c -> new SimpleStringProperty(formatearFecha(c.getValue().fechaPrevista())));
        colFechaDevolucion.setCellValueFactory(c -> new SimpleStringProperty(formatearFecha(c.getValue().fechaDevolucion())));
        colEstadoAlmacenado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().estadoAlmacenado()));
        colSituacion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().situacionCalculada()));
        colCondicionRetorno.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().condicionRetorno() != null && !c.getValue().condicionRetorno().isBlank()
                        ? c.getValue().condicionRetorno() : "-"));

        tblReportes.setItems(datosFiltrados);
    }

    private String formatearFecha(LocalDateTime fecha) {
        return fecha != null ? fecha.format(FORMATO_FECHA) : "-";
    }

    private void configurarFiltros() {
        cbTipoConsulta.setItems(FXCollections.observableArrayList(
                ReporteService.CONSULTA_HISTORIAL,
                ReporteService.CONSULTA_ABIERTOS,
                ReporteService.CONSULTA_VENCIDOS,
                ReporteService.CONSULTA_DEVUELTOS
        ));
        cbTipoConsulta.setValue(ReporteService.CONSULTA_HISTORIAL);

        cbEstado.setItems(FXCollections.observableArrayList("TODOS", "ACTIVO", "DEVUELTO", "VENCIDO"));
        cbEstado.setValue("TODOS");

        cbOrden.setItems(FXCollections.observableArrayList(
                ReporteService.ORDEN_FECHA_DESC,
                ReporteService.ORDEN_FECHA_ASC,
                ReporteService.ORDEN_PREVISTA_ASC,
                ReporteService.ORDEN_SITUACION
        ));
        cbOrden.setValue(ReporteService.ORDEN_FECHA_DESC);

        cbTipoConsulta.setOnAction(e -> aplicarFiltros());
        cbEstado.setOnAction(e -> aplicarFiltros());
        cbOrden.setOnAction(e -> aplicarFiltros());
    }

    @FXML
    private void aplicarFiltros() {
        lblMensajeFiltro.setText("");
        try {
            List<RegistroReporte> resultado = reporteService.consultarConFiltros(
                    cbTipoConsulta.getValue(),
                    cbEstado.getValue(),
                    dpFechaDesde.getValue(),
                    dpFechaHasta.getValue(),
                    txtBusqueda.getText(),
                    cbOrden.getValue()
            );
            datosFiltrados.setAll(resultado);
            actualizarResumen();
        } catch (IllegalArgumentException ex) {
            datosFiltrados.clear();
            lblMensajeFiltro.setText(ex.getMessage());
            lblResumen.setText("Filtro inválido");
        } catch (SecurityException ex) {
            datosFiltrados.clear();
            lblMensajeFiltro.setText("Acceso denegado: " + ex.getMessage());
            lblResumen.setText("Consulta no autorizada");
        } catch (SQLException ex) {
            datosFiltrados.clear();
            lblMensajeFiltro.setText("Error al consultar la base de datos. Verifique la conexión.");
            lblResumen.setText("Error de conexión SQL");
        }
    }

    @FXML
    private void limpiarFiltros() {
        cbTipoConsulta.setValue(ReporteService.CONSULTA_HISTORIAL);
        cbEstado.setValue("TODOS");
        cbOrden.setValue(ReporteService.ORDEN_FECHA_DESC);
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
}