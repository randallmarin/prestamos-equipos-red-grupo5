package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PrestamoController {
    @FXML private TextField codigoAlumno, codigoEquipo;
    @FXML private DatePicker fechaEntrega, fechaPrevista;
    @FXML private Label alumnoInfo, equipoInfo, mensaje;
    @FXML private ListView<String> lista;

    // M3 y M4 usan exactamente la misma instancia durante la ejecución.
    private final PrestamoDemoService servicio = PrestamoDemoService.getInstance();

    @FXML private void initialize() {
        limpiar();
        actualizar();
    }

    @FXML private void buscarAlumno() {
        alumnoInfo.setText(servicio.buscarEstudiante(codigoAlumno.getText())
                .map(a -> a.getNombreCompleto())
                .orElse("Estudiante no encontrado"));
    }

    @FXML private void buscarEquipo() {
        equipoInfo.setText(servicio.buscarEquipo(codigoEquipo.getText())
                .map(e -> e.getTipo() + " " + e.getMarca() + " | " + servicio.motivo(e))
                .orElse("Equipo no encontrado"));
    }

    @FXML private void registrar() {
        try {
            LocalDate d = fechaEntrega.getValue(), p = fechaPrevista.getValue();
            if (d == null || p == null) {
                throw new IllegalArgumentException("Complete ambas fechas");
            }
            // Convención provisional ING-16: fecha prevista al final del día.
            // registrar() utiliza el usuario demo hasta integrar la sesión de M1.
            servicio.registrar(codigoAlumno.getText(), codigoEquipo.getText(),
                    d.atStartOfDay(), p.atTime(23, 59, 59));
            mensaje.setText("Préstamo registrado correctamente");
            mensaje.setStyle("-fx-text-fill: #16734a;");
            buscarAlumno();
            buscarEquipo();
            actualizar();
        } catch (IllegalArgumentException ex) {
            mensaje.setText(ex.getMessage());
            mensaje.setStyle("-fx-text-fill: #b91c1c;");
        }
    }

    @FXML private void limpiar() {
        codigoAlumno.clear();
        codigoEquipo.clear();
        fechaEntrega.setValue(LocalDate.now());
        fechaPrevista.setValue(LocalDate.now().plusDays(1));
        alumnoInfo.setText("");
        equipoInfo.setText("");
        mensaje.setText("");
    }

    private void actualizar() {
        var f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        lista.getItems().setAll(servicio.listar().stream()
                .map(p -> String.format("%03d | %s | %s | %s | %s",
                        p.getIdPrestamo(), p.getEstudiante().getNombreCompleto(),
                        p.getEquipo().getCodigoInventario(),
                        p.getFechaPrevista().format(f), p.getEstado()))
                .toList());
    }
}
