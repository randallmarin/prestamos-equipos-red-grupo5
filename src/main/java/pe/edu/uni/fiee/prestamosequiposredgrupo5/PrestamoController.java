package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.service.PrestamoService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PrestamoController {

    @FXML private TextField codigoAlumno, codigoEquipo;
    @FXML private DatePicker fechaEntrega, fechaPrevista;
    @FXML private Label alumnoInfo, equipoInfo, mensaje;
    @FXML private ListView<String> lista;

    private final PrestamoService servicio = new PrestamoService();

    @FXML
    private void initialize() {
        limpiar();
        actualizar();
    }

    @FXML
    private void buscarAlumno() {

        try {

            alumnoInfo.setText(
                    servicio.buscarEstudiante(codigoAlumno.getText())
                            .map(a -> a.getNombreCompleto())
                            .orElse("Estudiante no encontrado")
            );

        } catch (SQLException ex) {

            alumnoInfo.setText("");
            mostrarErrorSQL(ex);

        } catch (SecurityException ex) {

            alumnoInfo.setText("");
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void buscarEquipo() {

        try {

            var resultado = servicio.buscarEquipo(
                    codigoEquipo.getText()
            );

            if (resultado.isEmpty()) {

                equipoInfo.setText("Equipo no encontrado");
                return;
            }

            var equipo = resultado.get();

            equipoInfo.setText(
                    equipo.getTipo() + " " +
                            equipo.getMarca() + " | " +
                            servicio.motivo(equipo)
            );

        } catch (SQLException ex) {

            equipoInfo.setText("");
            mostrarErrorSQL(ex);

        } catch (SecurityException ex) {

            equipoInfo.setText("");
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void registrar() {

        int idPrestamo;

        try {

            LocalDate entrega = fechaEntrega.getValue();
            LocalDate prevista = fechaPrevista.getValue();

            if (entrega == null || prevista == null) {

                throw new IllegalArgumentException(
                        "Complete ambas fechas");
            }

            if (prevista.isBefore(entrega)) {

                throw new IllegalArgumentException(
                        "La fecha prevista no puede ser anterior al préstamo");
            }

            var prestamo = servicio.registrar(
                    codigoAlumno.getText(),
                    codigoEquipo.getText(),
                    entrega.atStartOfDay(),
                    prevista.atTime(23, 59, 59)
            );

            idPrestamo = prestamo.getIdPrestamo();

        } catch (IllegalArgumentException | SecurityException ex) {

            mostrarError(ex.getMessage());
            return;

        } catch (SQLException ex) {

            mostrarErrorSQL(ex);
            return;
        }

        limpiar();

        try {

            cargarPrestamos();

            mostrarExito(
                    "Préstamo registrado correctamente. ID: "
                            + idPrestamo
            );

        } catch (SQLException | SecurityException ex) {

            ex.printStackTrace();

            mostrarError(
                    "Préstamo registrado con ID " + idPrestamo
                            + ", pero no se pudo actualizar la lista."
            );
        }
    }

    @FXML
    private void limpiar() {

        codigoAlumno.clear();
        codigoEquipo.clear();

        fechaEntrega.setValue(LocalDate.now());
        fechaPrevista.setValue(LocalDate.now().plusDays(1));

        alumnoInfo.setText("");
        equipoInfo.setText("");
        mensaje.setText("");
    }

    private void cargarPrestamos() throws SQLException {

        var formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        lista.getItems().setAll(
                servicio.listar().stream()
                        .map(p -> String.format(
                                "%03d | %s | %s | %s | %s",
                                p.getIdPrestamo(),
                                p.getEstudiante().getNombreCompleto(),
                                p.getEquipo().getCodigoInventario(),
                                p.getFechaPrevista().format(formato),
                                p.getEstado()
                        ))
                        .toList()
        );
    }

    private void actualizar() {

        try {

            cargarPrestamos();

        } catch (SQLException ex) {

            lista.getItems().clear();
            mostrarErrorSQL(ex);

        } catch (SecurityException ex) {

            lista.getItems().clear();
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarExito(String texto) {

        mensaje.setText(texto);
        mensaje.setStyle("-fx-text-fill: #16734a;");
    }

    private void mostrarError(String texto) {

        mensaje.setText(texto);
        mensaje.setStyle("-fx-text-fill: #b91c1c;");
    }

    private void mostrarErrorSQL(SQLException ex) {

        ex.printStackTrace();

        mostrarError(
                "Error al realizar la operación en SQL Server."
        );
    }
}