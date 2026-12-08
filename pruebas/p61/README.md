# P61 - Correccion de errores de inventario y disponibilidad

## 1. Informacion general

- Universidad Nacional de Ingenieria.
- Facultad de Ingenieria Electrica y Electronica.
- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario y Base de Datos.
- Responsable: Jose Alejandro Velarde Espinal.
- Actividad: P61 / ING-71.
- Fecha: 08/12/2026.
- Rama: feature/equipos.
- Commit base de verificacion: 04511a7.

## 2. Objetivo

Verificar que las correcciones realizadas anteriormente en el modulo M2 mantengan el funcionamiento correcto del inventario, las validaciones de datos y las reglas de disponibilidad.

## 3. Entorno de pruebas

- Microsoft OpenJDK 21.
- JavaFX 21.0.6.
- SQL Server 2022 Developer.
- Microsoft JDBC Driver 13.6.2.jre11.
- Maven Wrapper.
- Base de datos: PrestamosEquiposRed.

Se utilizaron exclusivamente datos ficticios.

## 4. Revision de defectos anteriores

| ID | Defecto | Solucion | Estado |
|---|---|---|---|
| DEF01 | Error SSPI | Autenticacion SQL mediante cuenta dedicada | Alternativa operativa |
| DEF02 | Error de opciones SQL | Configuracion SET y opcion -I | Corregido previamente |
| DEF03 | CI sin SQL Server | SQL Server temporal mediante Docker | Corregido previamente |
| DEF04 | Seleccion incorrecta en FXML | Busqueda explicita de RT-001 | Corregido previamente |
| DEF05 | Compilacion modular | Directorios independientes de pruebas | Corregido previamente |

Los defectos corresponden al registro consolidado de P54. No se presentan como defectos nuevos de P61.

## 5. Pruebas de regresion

| Prueba | Aprobadas | Fallidas |
|---|---:|---:|
| Validaciones P21 | 32 | 0 |
| Disponibilidad P40 | 8 | 0 |
| Total | 40 | 0 |

La compilacion Java finalizo con BUILD SUCCESS.

Se compilaron ocho archivos Java en 2.477 segundos.

La advertencia sobre el nombre del modulo no impidio la compilacion.

## 6. Verificacion de disponibilidad

| Equipo | Estado fisico | Activo | Disponible SQL | Disponible Java |
|---|---|---|---|---|
| RT-001 | OPERATIVO | 1 | Si | Si |
| SW-002 | OPERATIVO | 1 | No | No |
| AP-003 | OPERATIVO | 1 | Si | Si |
| SW-004 | MANTENIMIENTO | 1 | No | No |
| RT-005 | OPERATIVO | 1 | No | No |
| RT-006 | DANADO | 1 | No | No |
| SW-007 | OPERATIVO | 0 | No | No |
| P35-DEMO-01 | OPERATIVO | 0 | No | No evaluado |

Los siete equipos originales presentan resultados coincidentes entre Java y SQL Server.

La prueba adicional de identificador inexistente fue aprobada.

## 7. Verificacion de prestamos

| Situacion | Cantidad |
|---|---:|
| Activos | 1 |
| Vencidos | 1 |
| Devueltos | 3 |
| Total | 5 |

Los equipos SW-002 y RT-005 permanecen no disponibles debido a sus prestamos abiertos.

## 8. Estado del inventario

- Equipos registrados: 8.
- Equipos disponibles: 2.
- Equipos no disponibles: 6.
- Equipos dados de baja: 2.

No se realizaron modificaciones de registros durante esta verificacion.

## 9. Comandos de reproduccion

Ejecutar desde la raiz del repositorio mediante CMD.

### Compilacion Java

    mvnw.cmd clean compile

### Validaciones P21

    mkdir target\p21

    javac -encoding UTF-8 -d target\p21 src\main\java\pe\edu\uni\fiee\prestamosequiposredgrupo5\model\Equipo.java src\main\java\pe\edu\uni\fiee\prestamosequiposredgrupo5\service\EquipoService.java pruebas\p21\PruebaValidacionesInventario.java

    java -cp target\p21 PruebaValidacionesInventario

### Disponibilidad P40

    java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaInventario.java

### Consulta de inventario

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "SELECT id_equipo, codigo_inventario, estado_fisico, activo, disponible FROM dbo.vw_DisponibilidadEquipos ORDER BY id_equipo;"

### Consulta de prestamos

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "SELECT id_prestamo, id_equipo, situacion FROM dbo.vw_SituacionPrestamos;"

SQL Server debe estar iniciado y la configuracion JDBC privada debe encontrarse en db/conexion.properties.

No publicar credenciales.

## 10. Resultado de la revision

No se identificaron nuevos defectos en los 40 casos de regresion ejecutados el 08/12/2026.

Los resultados de disponibilidad coinciden con las consultas realizadas directamente en SQL Server para los siete equipos evaluados en Java.

Por tanto, no se requieren nuevas modificaciones del codigo para los escenarios comprobados.

Se mantiene la compatibilidad con el esquema SQL y las operaciones del inventario.

## 11. Referencias

- P21 / ING-31: validaciones de inventario.
- P33 / ING-43: esquema SQL compartido.
- P35 / ING-45: persistencia del inventario.
- P40 / ING-50: disponibilidad real.
- P44 / ING-54: integracion M1 y M2.
- P54 / ING-64: matriz de pruebas de inventario.
- P58 / ING-68: prueba de integracion completa.

## 12. Pendientes

- Revisar los resultados de la integracion completa P58.
- Corregir posibles defectos adicionales de M2 identificados durante dicha integracion.
- Verificar la regresion sobre la version integrada definitiva.
- Adjuntar evidencias en Linear.
- Obtener la conformidad del equipo.

## 13. Conclusion

La regresion individual del modulo M2 finalizo satisfactoriamente con 40 pruebas aprobadas y ninguna fallida.

Se verificaron las validaciones, restricciones de entrada y reglas de disponibilidad, conservando el funcionamiento del inventario real.

No se detectaron nuevos defectos en los escenarios evaluados y no fue necesario modificar el codigo ni el esquema SQL.

El cierre definitivo de P61 queda condicionado a los resultados de P58 y a la revision del equipo.