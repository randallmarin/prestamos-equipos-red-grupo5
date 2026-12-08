# P08 - Contrato común de integración

## 1. Información general

- Proyecto: Sistema de Gestión y Control de Préstamos de Equipos de Red.
- Curso: Ingeniería de Software - CIB02.
- Grupo: 5.
- Responsable: Product Owner.
- Versión: 1.0 (registro de conformidad: 29/11/2026).
- Estado: Contrato base revisado por el equipo y aceptado para continuar, según confirmación del Product Owner. P08 cerrado documentalmente; implementación y pruebas de integración pendientes.

## 2. Tecnologías

- Java 21.
- JavaFX 21.
- Maven.
- SQL Server.
- JDBC.
- Arquitectura MVC con servicios y DAO.
- GitHub para control de versiones.
- Linear para seguimiento de actividades.

Durante la semana 13 se utilizarán datos ficticios.
La conexión real con SQL Server se realizará en la semana 14.

## 3. Estructura de paquetes

Paquete principal:

pe.edu.uni.fiee.prestamosequiposredgrupo5

Paquetes y responsabilidades:

- usuarios: clases y controladores de usuarios y estudiantes.
- model: entidades compartidas.
- controller: controladores JavaFX.
- service: lógica de negocio.
- dao: acceso a SQL Server, previsto para la semana 14.

Los controladores que actualmente se encuentran en el paquete
principal podrán mantenerse hasta acordar su reorganización.

## 4. Clases compartidas

### 4.1. Usuario.java - M1

| Atributo | Tipo Java | Método |
|---|---|---|
| id | int | getId() |
| nombreUsuario | String | getNombreUsuario() |
| hashContrasena | String | getHashContrasena() |
| rol | String | getRol() |
| activo | boolean | isActivo() |

Paquete: usuarios.

El identificador id corresponde a id_usuario en SQL Server.

### 4.2. Estudiante.java - M1

| Atributo | Tipo Java | Método |
|---|---|---|
| id | int | getId() |
| codigoUniversitario | String | getCodigoUniversitario() |
| nombres | String | getNombres() |
| apellidos | String | getApellidos() |
| activo | boolean | isActivo() |

Método adicional: getNombreCompleto().

Paquete: usuarios.

**Acuerdo M1/M2 — 08/12/2026:**

- SQL Server conserva los cuatro campos actuales de Estudiante.
- Java mantiene el atributo activo por compatibilidad.
- EstudianteDAO asigna activo=true al recuperar estudiantes.
- La desactivación de estudiantes queda fuera del alcance.
- No se requiere modificar el esquema SQL.

### 4.3. Equipo.java - M2

| Atributo | Tipo Java | Método |
|---|---|---|
| idEquipo | int | getIdEquipo() |
| codigoInventario | String | getCodigoInventario() |
| tipo | String | getTipo() |
| marca | String | getMarca() |
| modelo | String | getModelo() |
| numeroSerie | String | getNumeroSerie() |
| ubicacion | String | getUbicacion() |
| estadoFisico | String | getEstadoFisico() |
| observaciones | String | getObservaciones() |
| activo | boolean | isActivo() |

Paquete: model.

Para modificar la condición física se utilizará:

setEstadoFisico(String estadoFisico)

### 4.4. Prestamo.java - M3

Se propone la siguiente estructura para la clase compartida:

| Atributo | Tipo Java |
|---|---|
| idPrestamo | int |
| estudiante | Estudiante |
| equipo | Equipo |
| usuarioPrestamo | Usuario |
| fechaPrestamo | LocalDateTime |
| fechaPrevista | LocalDateTime |
| fechaDevolucion | LocalDateTime |
| condicionRetorno | String |
| observacionesRetorno | String |
| usuarioDevolucion | Usuario |

Los campos de devolución serán nulos mientras el préstamo
permanezca abierto.

Esta estructura deberá ser confirmada por M3 y M4.

## 5. Estados compartidos

### Condición física del equipo

- OPERATIVO
- DANADO
- MANTENIMIENTO

### Tipos de equipo

- ROUTER
- SWITCH
- PUNTO_ACCESO

### Situación del préstamo

- ACTIVO: préstamo abierto dentro del plazo.
- VENCIDO: préstamo abierto fuera del plazo.
- DEVUELTO: préstamo cerrado.

La situación del préstamo se calcula a partir de sus fechas.

### Disponibilidad

Un equipo está disponible cuando:

- Está activo.
- Su condición física es OPERATIVO.
- No tiene ningún préstamo abierto.

Un préstamo vencido también impide que el equipo vuelva
a prestarse.

## 6. Operaciones compartidas

### M1 - Usuarios y estudiantes

Métodos existentes en GestorEstudiantes.java:

- boolean registrarEstudiante(Estudiante estudiante)
- Estudiante buscarEstudiante(String codigo)
- List<Estudiante> listarEstudiantes()
- int cantidadEstudiantes()

### M2 - Inventario

Métodos existentes en EquipoService.java:

- Equipo buscarEquipo(String codigoInventario)
- boolean verificarDisponibilidad(int idEquipo)
- String consultarMotivoDisponibilidad(int idEquipo)

Actualmente estos métodos utilizan JDBC y pueden lanzar
SQLException. Durante la semana 13 se utilizará una
implementación simulada para la integración del prototipo.

### M3 - Préstamos

Operaciones propuestas para el servicio compartido:

- registrarPrestamo(...)
- listarPrestamosAbiertos()
- buscarPrestamo(int idPrestamo)

Los nombres, parámetros y tipos de retorno definitivos
deberán acordarse entre M3 y M4.

### M4 - Devoluciones

Métodos existentes en DevolucionService.java:

- listarPrestamosActivos()
- buscarPrestamosActivos(String texto)
- registrarDevolucion(int idPrestamo,
  LocalDate fechaDevolucion, String condicionIngresada,
  String observaciones, Usuario usuario)
- listarDevolucionesRegistradas()

La devolución debe cerrar el préstamo correspondiente y
actualizar la condición física del equipo.

Se acordará la conversión de LocalDate a LocalDateTime
para mantener la compatibilidad con SQL Server.

### M5 - Reportes

Operaciones propuestas para ReporteService.java:

- consultarHistorial()
- consultarPrestamosActivos()
- consultarPrestamosVencidos()
- consultarDevoluciones()
- filtrarReportes(...)

Los reportes serán operaciones de consulta y no deberán
modificar los registros del sistema.

## 7. Interfaces JavaFX

| Módulo | Archivo FXML | Controlador |
|---|---|---|
| M1 | login-view.fxml | LoginController |
| M1 | estudiantes-view.fxml | EstudiantesController |
| M2 | equipos.fxml | EquipoController |
| M3 | prestamos.fxml | PrestamoController |
| M4 | devoluciones.fxml | DevolucionController |
| M5 | reportes.fxml | ReportesController |

Todas las interfaces deberán poder abrirse desde el menú
principal sin iniciar aplicaciones independientes.

## 8. Integración de préstamos y devoluciones

M3 y M4 deberán utilizar una única implementación compartida
del servicio de préstamos.

Actualmente existen dos versiones de PrestamoDemoService.java
en las ramas feature/prestamos y feature/devoluciones.

Se deberá acordar una versión común que permita:

- Registrar préstamos desde M3.
- Consultar esos mismos préstamos desde M4.
- Registrar devoluciones sin duplicados.
- Actualizar la condición física del equipo.
- Conservar el historial de préstamos cerrados.
- Evitar reutilizar identificadores de préstamos.

Los controladores deberán acceder a la misma instancia
del servicio durante la ejecución.

## 9. Reglas de validación

- No registrar códigos de inventario duplicados.
- No registrar préstamos de estudiantes inexistentes.
- No prestar equipos dañados, inactivos o en mantenimiento.
- No permitir préstamos abiertos duplicados.
- No aceptar fechas previstas anteriores al préstamo.
- No aceptar devoluciones anteriores al préstamo.
- No permitir devolver dos veces el mismo préstamo.
- Conservar el historial.
- No almacenar la disponibilidad como un estado independiente.

## 10. Base de datos

Motor: Microsoft SQL Server.

Nombre de base de datos: PrestamosEquiposRed.

Tablas principales:

- Usuario
- Estudiante
- Equipo
- Prestamo

Archivos SQL:

- db/esquema.sql
- db/datos-prueba.sql

La configuración JDBC se documentará mediante:

db/conexion.properties.example

No se publicarán contraseñas ni credenciales reales.

En la semana 14, las operaciones de préstamo y devolución
deberán utilizar transacciones y PreparedStatement.

## 11. Flujo de trabajo en GitHub

| Módulo | Rama |
|---|---|
| M1 | feature/usuarios |
| M2 | feature/equipos |
| M3 | feature/prestamos |
| M4 | feature/devoluciones |
| M5 | feature/reportes |

Cada integrante deberá:

1. Trabajar en su rama asignada.
2. Actualizar su rama conservando sus cambios.
3. Incluir el identificador de Linear en sus commits.
4. Crear un Pull Request hacia main.
5. Resolver las observaciones de revisión.
6. Adjuntar las evidencias correspondientes en Linear.

No se duplicarán las clases compartidas ni se modificarán
sin coordinar con el responsable de su módulo.

## 12. Criterios de aceptación de la semana 13

- Interfaces JavaFX disponibles.
- Controladores funcionales con datos ficticios.
- Validaciones iniciales implementadas.
- Modelos compatibles entre los módulos.
- Menú principal integrado.
- Pruebas de navegación.
- Diagramas UML preliminares.
- Evidencias registradas en Linear.

## 13. Confirmación de integrantes

| Responsable | Módulo | Confirmación |
|---|---|---|
| Randall Marin | M1 - Usuarios | Revisado (confirmación del PO) |
| José Velarde | M2 - Inventario | Revisado (confirmación del PO) |
| Diego Escobar | M3 - Préstamos | Revisado (confirmación del PO) |
| José Eduardo Apaza | M4 - Devoluciones | Revisado (confirmación del PO) |
| Luis Avellaneda | M5 - Reportes | Revisado (confirmación del PO) |

**Registro del acuerdo (29/11/2026):** el Product Owner confirma que los cinco integrantes revisaron el contrato compartido por el grupo y autoriza cerrar P08 / ING-16. Este registro no representa firmas individuales ni certifica pruebas ejecutadas. Se conserva el contrato base y su contenido técnico.

**Seguimiento técnico:** las firmas concretas del servicio M3/M4 y los permisos específicos se mantienen sujetos a verificación y ajuste coordinado durante las tareas de integración; no se declaran resueltos sin evidencia. La implementación compartida se coordina con el PR #5 y P30/P31; la persistencia y las pruebas reales corresponden a semana 14.

## 14. Referencias

- P03: db/modelo-datos.md.
- P04: docs/reglas-negocio.md.
- P07: scripts SQL.
- Código publicado en las cinco ramas de desarrollo.
- Linear: ING-16.

## 15. Matriz de permisos por rol — decisión de implementación 06/12/2026

Consultar [matriz de autorización y API compartida](permisos-roles.md). Se adopta como criterio de implementación comunicado al grupo; la conformidad de los integrantes y las pruebas SQL/UI se registrarán por separado. Este ajuste no declara resueltas las otras cuestiones del seguimiento técnico.

## 16. Acuerdos de integración — 08/12/2026

### Convención de fechas M1-M4

- SQL Server: DATETIME2(0).
- Java: LocalDateTime.
- Referencia temporal: hora local del servidor.
- Inicio del día seleccionado: 00:00:00.
- Límite de la fecha prevista de devolución: 23:59:59.
- La devolución registra la fecha y hora efectiva.
- La devolución no puede ser anterior al préstamo ni posterior al momento actual.

Conformidad comunicada por WhatsApp entre Randall, Velarde,
Diego y Apaza. La implementación y las pruebas se verifican
en las actividades correspondientes.

P08 conserva su estado Done. No se modifica el esquema SQL.
