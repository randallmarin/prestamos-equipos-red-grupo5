# P54 - Matriz de pruebas del modulo M2

## 1. Informacion general

- Universidad Nacional de Ingenieria.
- Facultad de Ingenieria Electrica y Electronica.
- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario y Base de Datos.
- Responsable: Jose Alejandro Velarde Espinal.
- Actividad: ING-64 / P54.
- Fecha: 07/12/2026.

## 2. Objetivo

Verificar el funcionamiento del inventario real,
las validaciones, las operaciones de registro,
consulta, modificacion, baja logica y disponibilidad
de equipos mediante JavaFX, JDBC y SQL Server.

## 3. Entorno de pruebas

- Microsoft OpenJDK 21.
- JavaFX 21.0.6.
- SQL Server 2022 Developer.
- Microsoft JDBC Driver 13.6.2.jre11.
- Maven Wrapper.
- Base de datos: PrestamosEquiposRed.
- Rama: feature/equipos.

Se utilizaron exclusivamente datos ficticios.

## 4. Matriz de pruebas funcionales

| ID | Caso de prueba | Resultado esperado | Resultado obtenido | Referencia |
|---|---|---|---|---|
| CP01 | Registrar router | Registro correcto | Aprobado | P35 |
| CP02 | Consultar inventario | Mostrar registros SQL | Aprobado | P35 |
| CP03 | Codigo duplicado | Rechazar registro | Aprobado | P35 |
| CP04 | Campos obligatorios vacios | Rechazar operacion | Aprobado | P21 |
| CP05 | Longitudes superiores al limite | Rechazar operacion | Aprobado | P21 |
| CP06 | Tipo de equipo invalido | Rechazar operacion | Aprobado | P21 |
| CP07 | Condicion fisica invalida | Rechazar operacion | Aprobado | P21 |
| CP08 | Busqueda por codigo | Mostrar coincidencias | Aprobado | P35 |
| CP09 | Filtro de routers | Mostrar routers | Aprobado | FXML CI |
| CP10 | Filtro de switches | Mostrar switches | Aprobado | FXML CI |
| CP11 | Busqueda inexistente | Mostrar cero resultados | Aprobado | FXML CI |
| CP12 | Mostrar todos | Recuperar listado | Aprobado | FXML CI |
| CP13 | Actualizar equipo | Guardar modificaciones | Aprobado | P35 |
| CP14 | Baja logica | Conservar registro inactivo | Aprobado | P35 |
| CP15 | Baja de equipo prestado | Rechazar operacion | Aprobado | P35 |
| CP16 | Cambiar condicion de equipo prestado | Rechazar operacion | Aprobado | P35 |
| CP17 | Reiniciar aplicacion | Conservar datos | Aprobado | P35 |
| CP18 | Equipo operativo libre | Disponible | Aprobado | P40/P54 |
| CP19 | Equipo con prestamo activo | No disponible | Aprobado | P40/P54 |
| CP20 | Equipo con prestamo vencido | No disponible | Aprobado | P40/P54 |
| CP21 | Equipo danado | No disponible | Aprobado | P40/P54 |
| CP22 | Equipo en mantenimiento | No disponible | Aprobado | P40/P54 |
| CP23 | Equipo dado de baja | No disponible | Aprobado | P40/P54 |
| CP24 | Equipo inexistente | No encontrado | Aprobado | P40/P54 |
| CP25 | Fallo de conexion SQL | Informar error | Aprobado | P35 |
| CP26 | Recuperacion de conexion | Recuperar inventario | Aprobado | P35 |

Los resultados corresponden a pruebas ejecutadas
en actividades anteriores y a la regresion P54.

Las 26 filas consolidan casos funcionales y no
constituyen 26 pruebas nuevas ejecutadas en P54.

## 5. Contraste SQL Server y Java

Resultados verificados el 07/12/2026.

| Equipo | Condicion fisica | Activo | Disponible SQL | Disponible Java |
|---|---|---|---|---|
| RT-001 | OPERATIVO | 1 | Si | Si |
| SW-002 | OPERATIVO | 1 | No | No |
| AP-003 | OPERATIVO | 1 | Si | Si |
| SW-004 | MANTENIMIENTO | 1 | No | No |
| RT-005 | OPERATIVO | 1 | No | No |
| RT-006 | DANADO | 1 | No | No |
| SW-007 | OPERATIVO | 0 | No | No |
| P35-DEMO-01 | OPERATIVO | 0 | No | No evaluado |

Los siete equipos iniciales presentan resultados
coincidentes entre SQL Server y Java.

El equipo P35-DEMO-01 corresponde a una prueba
anterior de registro, actualizacion y baja logica.

El caso adicional de identificador inexistente
fue aprobado por el servicio Java.

## 6. Estado del inventario

| Indicador | Cantidad |
|---|---:|
| Equipos registrados | 8 |
| Equipos disponibles | 2 |
| Equipos no disponibles | 6 |
| Equipos dados de baja | 2 |
| Prestamos registrados | 5 |
| Prestamos activos | 1 |
| Prestamos vencidos | 1 |
| Prestamos devueltos | 3 |

Los prestamos activos y vencidos impiden
registrar otro prestamo del mismo equipo.

## 7. Resultados de pruebas automatizadas

| Actividad | Pruebas aprobadas | Fallidas |
|---|---:|---:|
| P16 - Inventario en memoria | 12/12 | 0 |
| P21 - Validaciones del servicio | 32/32 | 0 |
| P33 - Restricciones SQL | 7/7 | 0 |
| Validacion funcional FXML | 8/8 | 0 |
| P40 - Disponibilidad real | 8/8 | 0 |

Durante P54 se volvieron a ejecutar las ocho
pruebas de disponibilidad con resultado exitoso.

Las pruebas anteriores corresponden a diferentes
alcances y fechas de ejecucion.

No se contabilizan las pruebas repetidas como
nuevos casos independientes.

## 8. Registro de defectos y correcciones

| ID | Problema detectado | Solucion aplicada | Estado |
|---|---|---|---|
| DEF01 | Error SSPI en autenticacion integrada TCP | Autenticacion SQL local mediante cuenta dedicada | Alternativa operativa |
| DEF02 | Error de opciones SQL en pruebas de restricciones | Uso de sqlcmd con opcion -I y configuracion SET | Corregido |
| DEF03 | GitHub Actions sin base SQL disponible | Incorporacion de SQL Server temporal mediante Docker | Corregido |
| DEF04 | Seleccion incorrecta de equipo en prueba FXML | Busqueda explicita de RT-001 antes de seleccionar | Corregido |
| DEF05 | Compilacion aislada con dependencias modulares | Compilacion en directorios independientes de pruebas | Corregido |

No se identificaron nuevos fallos en las ocho
pruebas de disponibilidad ejecutadas durante P54.

El problema SSPI se mantiene como limitacion
del entorno local, con una alternativa funcional.

## 9. Reproduccion de consultas SQL

Ejecutar desde la raiz del repositorio en CMD.

### Consulta de disponibilidad

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "SELECT id_equipo, codigo_inventario, estado_fisico, activo, disponible FROM dbo.vw_DisponibilidadEquipos ORDER BY id_equipo;"

### Consulta de prestamos

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "SELECT id_prestamo, id_equipo, situacion FROM dbo.vw_SituacionPrestamos;"

### Compilacion Java

    mvnw.cmd clean compile

### Pruebas de disponibilidad

    java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaInventario.java

Resultado obtenido:

    PRUEBAS APROBADAS: 8/8
    PRUEBAS FALLIDAS: 0
    VALIDACION P40 EXITOSA

La configuracion JDBC debe encontrarse en
db/conexion.properties.

No publicar credenciales reales.

## 10. Referencias y trazabilidad

- P16 / ING-27: modelo e inventario en memoria.
- P21 / ING-31: validaciones y filtros.
- P33 / ING-43: esquema SQL compartido.
- P35 / ING-45: inventario real.
- P40 / ING-50: disponibilidad real.

Commits relacionados:

- 4dc5411: pruebas P16.
- 317efbc: pruebas P21.
- 15df7e0: documentacion P33.
- b701c54: implementacion P35.
- 1a10aa2: correccion de GitHub Actions.
- c2425f9: pruebas P40.

## 11. Evidencias

- P54_01_Inventario_SQL.png.
- P54_02_Prestamos_SQL.png.
- P54_03_Pruebas_Java.png.

Las capturas documentan las consultas SQL y
la ejecucion de las pruebas de disponibilidad.

## 12. Pruebas pendientes de integracion

- Autorizacion real con ADMINISTRADOR y ENCARGADO.
- Validacion integrada de prestamos y devoluciones.
- Pruebas de concurrencia entre modulos.
- Confirmacion de los acuerdos tecnicos compartidos.
- Revision de resultados por el equipo.

Estas pruebas no se declaran aprobadas hasta
contar con las evidencias correspondientes.

## 13. Conclusion

Los resultados obtenidos confirman el funcionamiento
del inventario en los escenarios evaluados.

Se verificaron las restricciones, validaciones,
filtros, modificaciones y reglas de disponibilidad.

Los siete equipos iniciales presentan resultados
coincidentes entre Java y SQL Server.

La regresion de disponibilidad finalizo con ocho
pruebas aprobadas y ninguna fallida.

La matriz consolidada servira como insumo para
las actividades P58 y P61, dejando identificadas
las pruebas de integracion pendientes.