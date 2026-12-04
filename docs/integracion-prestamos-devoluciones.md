# Integración M3–M4 — ING-16 / ING-29 / ING-33

Propuesta implementada para semana 13. Los datos residen en una sola instancia de memoria y se reinician al cerrar la JVM. No se integra SQL Server, login, inventario JDBC ni el menú P30 en este cambio.

## Contrato de servicio compartido

| Método | Retorno |
|---|---|
| getInstance() | PrestamoDemoService |
| buscarEstudiante(String codigo) | Optional<Estudiante> |
| buscarEquipo(String codigo) | Optional<Equipo> |
| motivo(Equipo equipo) | String |
| registrarPrestamo(String codigoEstudiante, String codigoEquipo, LocalDateTime fechaPrestamo, LocalDateTime fechaPrevista, Usuario usuario) | Prestamo |
| registrar(String codigoEstudiante, String codigoEquipo, LocalDateTime fechaPrestamo, LocalDateTime fechaPrevista) | Prestamo (usuario demo; transición M3) |
| listarPrestamosAbiertos() / listar() | List<Prestamo> |
| buscarPrestamo(int idPrestamo) | Optional<Prestamo> |
| registrarDevolucion(int idPrestamo, LocalDateTime fecha, String condicion, String observaciones, Usuario usuario) | Prestamo cerrado |
| listarHistorial() | List<Prestamo> |

El modelo Prestamo contiene los diez campos de ING-16. No se borran préstamos cerrados. El contador no se reinicia durante la ejecución; una devolución conserva el ID del préstamo. Las listas de consulta no permiten añadir/eliminar elementos; las entidades compartidas Equipo/Estudiante/Usuario siguen siendo mutables por diseño de sus módulos: las consultas no deben modificar dichas entidades.

## Adaptación exacta para Diego (feature/prestamos)

Conservar prestamos.fxml y PrestamoController.java. Una vez incorporado este servicio común en su rama, sustituir el constructor por:

```java
private final PrestamoDemoService servicio = PrestamoDemoService.getInstance();
```

Los métodos buscarEstudiante, buscarEquipo, motivo, registrar y listar conservan nombre y parámetros; cambian a los modelos comunes en lugar de records internos. Sustituciones en el controlador:

- PrestamoDemoService.Alumno::nombre -> a -> a.getNombreCompleto()
- e.nombre() -> e.getTipo() + " " + e.getMarca()
- p.id() -> p.getIdPrestamo()
- p.alumno().nombre() -> p.getEstudiante().getNombreCompleto()
- p.equipo().codigo() -> p.getEquipo().getCodigoInventario()
- p.prevista().format(f) -> p.getFechaPrevista().format(f)
- cálculo local del estado -> p.getEstado()

Al registrar con DatePicker, se propone fecha prevista hasta las 23:59:59 del día seleccionado: p.atTime(23, 59, 59). Confirmar con Randall. El método registrar conserva el usuario ficticio; cuando se integre login usar registrarPrestamo con el Usuario autenticado.

No crear otra clase PrestamoDemoService ni otra instancia. Coordinar con Randall el orden de PR, evitando resolver conflictos mediante la versión anterior. Probar ambas interfaces dentro de la misma JVM; dos ejecuciones separadas no comparten memoria. Recargar los listados al navegar o al volver a abrir un módulo.

## M4 y M5

M4 conserva sus firmas públicas y el DatePicker LocalDate; el historial canónico guarda LocalDateTime. Para hoy se usa la hora actual; para una fecha pasada, medianoche o la hora de inicio del préstamo si coincide el día y medianoche fuese anterior. Es una convención provisional que debe confirmarse con el equipo; no representa una hora pasada efectivamente observada. El DTO Devolucion deriva del historial y utiliza el mismo ID que el préstamo, sin entidad SQL independiente.

M5 puede consultar listarHistorial(), filtrar por getEstado() y usar getFechaDevolucion(), getCondicionRetorno(), getObservacionesRetorno() y getUsuarioDevolucion(). No modificar las entidades desde reportes.

## Prueba lógica reproducible (Java 21, PowerShell en raíz del proyecto)

```powershell
$base = "src/main/java/pe/edu/uni/fiee/prestamosequiposredgrupo5"
$test = "src/test/java/pe/edu/uni/fiee/prestamosequiposredgrupo5/PrestamoDemoServiceSmoke.java"
javac -encoding UTF-8 -d target/smoke "$base/usuarios/Usuario.java" "$base/usuarios/Estudiante.java" "$base/model/Equipo.java" "$base/model/Prestamo.java" "$base/model/PrestamoActivoDTO.java" "$base/model/Devolucion.java" "$base/PrestamoDemoService.java" "$base/service/DevolucionService.java" $test
if ($LASTEXITCODE -eq 0) { java -cp target/smoke pe.edu.uni.fiee.prestamosequiposredgrupo5.PrestamoDemoServiceSmoke }
```

La prueba cubre instancia única, préstamo vencido, disponibilidad, fechas, búsqueda M4, rechazo de duplicados, historial, retorno operativo, retorno dañado e IDs consecutivos. No sustituye la compilación Maven ni las pruebas JavaFX con el menú integrado. Registrar el resultado real y las capturas en Linear; no marcar la tarea como completada solo por publicar código.
