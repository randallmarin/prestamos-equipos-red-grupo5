package pe.edu.uni.fiee.prestamosequiposredgrupo5.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.dao.DevolucionDAO.Abierto;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.DevolucionJdbcService;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario;
import pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PermisosUsuario.Permiso;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DevolucionController {
    @FXML private TextField txtBuscar;
    @FXML private Button btnRegistrar;
    @FXML private TableView<Abierto> tablaPrestamos;
    @FXML private TableColumn<Abierto,String> colCodigo,colEstudiante,colEquipo,colFecha,colFechaPrevista,colEstado;
    @FXML private Label lblPrestamoSeleccionado;
    @FXML private DatePicker dpFechaDevolucion;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private TextArea txtObservaciones;
    private final DevolucionJdbcService servicio=new DevolucionJdbcService(ConexionBD::conectar,
        (c,w)->PermisosUsuario.exigirUsuarioVigente(c,w?Permiso.REGISTRAR_DEVOLUCION:Permiso.CONSULTAR_DEVOLUCIONES).getId());
    private final DateTimeFormatter formato=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private String codigo(Abierto a){return String.format("PRE-%03d",a.id());}
    @FXML private void initialize(){
        colCodigo.setCellValueFactory(c->new ReadOnlyStringWrapper(codigo(c.getValue())));
        colEstudiante.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().estudiante()));
        colEquipo.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().codigoEquipo()+" - "+c.getValue().equipo()));
        colFecha.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().prestamo().format(formato)));
        colFechaPrevista.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().prevista().format(formato)));
        colEstado.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().situacion()));
        tablaPrestamos.getSelectionModel().selectedItemProperty().addListener((o,a,b)->{
            lblPrestamoSeleccionado.setText(b==null?"Seleccione un préstamo de la tabla.":codigo(b)+" | "+b.estudiante()+" | "+b.codigoEquipo());
            btnRegistrar.setDisable(b==null||!PermisosUsuario.puedeRegistrarDevolucion());
        });
        limpiarFormulario();
        buscarPrestamos();
    }
    @FXML private void buscarPrestamos(){
        tablaPrestamos.getSelectionModel().clearSelection();
        tablaPrestamos.getItems().clear();
        btnRegistrar.setDisable(true);
        try{
            var filas=servicio.buscarPrestamosActivos(txtBuscar.getText());
            tablaPrestamos.getItems().setAll(filas);
            tablaPrestamos.setPlaceholder(new Label("No hay préstamos abiertos para mostrar"));
        }catch(SQLException e){tablaPrestamos.setPlaceholder(new Label("Error de conexión o consulta SQL"));alerta(Alert.AlertType.ERROR,"No se pudo consultar","Compruebe la conexión a SQL Server.");}
        catch(SecurityException e){tablaPrestamos.setPlaceholder(new Label("Consulta no autorizada"));alerta(Alert.AlertType.WARNING,"Acceso denegado",e.getMessage());}
    }
    @FXML private void limpiarBusqueda(){txtBuscar.clear();buscarPrestamos();}
    @FXML private void cancelar(){tablaPrestamos.getSelectionModel().clearSelection();limpiarFormulario();}
    private void limpiarFormulario(){dpFechaDevolucion.setValue(LocalDate.now());cmbCondicion.getSelectionModel().clearSelection();txtObservaciones.clear();}
    @FXML private void registrarDevolucion(){
        var a=tablaPrestamos.getSelectionModel().getSelectedItem();
        if(a==null){alerta(Alert.AlertType.WARNING,"Seleccione préstamo","Seleccione un préstamo abierto.");return;}
        try{
            var retorno=servicio.registrarDevolucion(a.id(),dpFechaDevolucion.getValue(),cmbCondicion.getValue(),txtObservaciones.getText());
            limpiarFormulario();
            alerta(Alert.AlertType.INFORMATION,"Devolución registrada","SQL Server: "+codigo(a)+" | "+retorno.condicion()+" | "+retorno.fecha().format(formato));
            buscarPrestamos();
        }catch(IllegalArgumentException|SecurityException e){alerta(Alert.AlertType.WARNING,"No se pudo registrar",e.getMessage());}
        catch(SQLException e){tablaPrestamos.getItems().clear();btnRegistrar.setDisable(true);alerta(Alert.AlertType.ERROR,"Error SQL","No se pudo confirmar la devolución. Consulte nuevamente antes de reintentar.");}
    }
    private void alerta(Alert.AlertType tipo,String titulo,String mensaje){var a=new Alert(tipo);a.setTitle(titulo);a.setHeaderText(null);a.setContentText(mensaje);a.showAndWait();}
}
