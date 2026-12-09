package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class EstudiantesController {

    @FXML
    private TextField campoCodigo;

    @FXML
    private TextField campoNombres;

    @FXML
    private TextField campoApellidos;

    @FXML
    private Label mensajeEstado;

    @FXML
    private TableView<Estudiante> tablaEstudiantes;

    @FXML
    private TableColumn<Estudiante, String> columnaCodigo;

    @FXML
    private TableColumn<Estudiante, String> columnaNombres;

    @FXML
    private TableColumn<Estudiante, String> columnaApellidos;

    private final ServicioEstudiantes servicio =
            new ServicioEstudiantes();

    private boolean ocupado = false;

    @FXML
    private void initialize() {

        columnaCodigo.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        celda.getValue().getCodigoUniversitario()));

        columnaNombres.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        celda.getValue().getNombres()));

        columnaApellidos.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        celda.getValue().getApellidos()));

        actualizarTabla("Estudiantes cargados correctamente.");
    }

    private void actualizarTabla(String mensaje) {

        ejecutar(
                servicio::listarEstudiantes,
                estudiantes -> {
                    tablaEstudiantes.getItems().setAll(estudiantes);
                    mensajeEstado.setText(mensaje);
                },
                "Cargando estudiantes...",
                "No se pudo actualizar la tabla desde SQL Server."
        );
    }

    @FXML
    private void registrar() {

        if (ocupado) {
            return;
        }

        String codigo = campoCodigo.getText().trim();
        String nombres = campoNombres.getText().trim();
        String apellidos = campoApellidos.getText().trim();

        if (codigo.isEmpty() || nombres.isEmpty()
                || apellidos.isEmpty()) {

            mensajeEstado.setText(
                    "Debe completar todos los campos.");
            return;
        }

        Estudiante estudiante = new Estudiante(
                0, codigo, nombres, apellidos, true);

        ejecutar(
                () -> servicio.registrarEstudiante(estudiante),
                registrado -> {

                    if (registrado) {

                        campoCodigo.clear();
                        campoNombres.clear();
                        campoApellidos.clear();

                        actualizarTabla(
                                "Estudiante registrado correctamente.");

                    } else {
                        mensajeEstado.setText(
                                "Ya existe un estudiante con ese código.");
                    }
                },
                "Registrando estudiante...",
                "No se pudo confirmar el registro. Busque el código antes de reintentar."
        );
    }

    @FXML
    private void buscar() {

        if (ocupado) {
            return;
        }

        String codigo = campoCodigo.getText().trim();

        if (codigo.isEmpty()) {

            mensajeEstado.setText(
                    "Ingrese el código universitario.");
            return;
        }

        ejecutar(
                () -> servicio.buscarEstudiante(codigo),
                resultado -> {

                    if (resultado.isPresent()) {

                        Estudiante estudiante = resultado.get();

                        campoCodigo.setText(
                                estudiante.getCodigoUniversitario());

                        campoNombres.setText(
                                estudiante.getNombres());

                        campoApellidos.setText(
                                estudiante.getApellidos());

                        seleccionarEstudiante(estudiante);

                        mensajeEstado.setText(
                                "Estudiante encontrado correctamente.");

                    } else {

                        campoNombres.clear();
                        campoApellidos.clear();
                        tablaEstudiantes.getSelectionModel()
                                .clearSelection();

                        mensajeEstado.setText(
                                "Estudiante no encontrado.");
                    }
                },
                "Buscando estudiante...",
                "No se pudo consultar la base de datos."
        );
    }

    private void seleccionarEstudiante(Estudiante estudiante) {

        var filas = tablaEstudiantes.getItems();

        for (int i = 0; i < filas.size(); i++) {

            if (filas.get(i).getId() == estudiante.getId()) {

                filas.set(i, estudiante);
                tablaEstudiantes.getSelectionModel().select(i);
                tablaEstudiantes.scrollTo(i);
                return;
            }
        }

        filas.add(estudiante);

        tablaEstudiantes.getSelectionModel().select(estudiante);
        tablaEstudiantes.scrollTo(estudiante);
    }

    private <T> void ejecutar(
            Callable<T> operacion,
            Consumer<T> resultado,
            String mensaje,
            String mensajeError) {

        if (ocupado) {
            return;
        }

        cambiarEstado(true);
        mensajeEstado.setText(mensaje);

        Task<T> tarea = new Task<>() {

            @Override
            protected T call() throws Exception {
                return operacion.call();
            }
        };

        tarea.setOnSucceeded(evento -> {

            cambiarEstado(false);
            resultado.accept(tarea.getValue());
        });

        tarea.setOnFailed(evento -> {

            cambiarEstado(false);

            Throwable error = tarea.getException();

            if (error instanceof IllegalArgumentException || error instanceof SecurityException) {

                mensajeEstado.setText(error.getMessage());

            } else {

                mensajeEstado.setText(mensajeError);
            }
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void cambiarEstado(boolean estado) {

        ocupado = estado;

        campoCodigo.setDisable(estado);
        campoNombres.setDisable(estado);
        campoApellidos.setDisable(estado);
    }
}