# P40 - Consulta de disponibilidad real de equipos

## 1. Informacion general

- Proyecto: Prestamos de Equipos de Red - Grupo 5
- Actividad: P40 - ING-50
- Responsable: Jose Velarde
- Modulo: M2 - Inventario y SQL Server
- Fecha de validacion: 07/12/2026
- Rama: feature/equipos

## 2. Objetivo

Consultar la disponibilidad real de un equipo mediante
su identificador, utilizando JDBC y SQL Server.

La disponibilidad se calcula a partir de la condicion
fisica, el estado activo y la existencia de prestamos
abiertos.

## 3. Metodos del servicio

Clase: EquipoService.java

### OP-02 - Buscar equipo

public Equipo buscarEquipo(String codigoInventario)
throws SQLException

Devuelve el equipo encontrado o null si no existe.

### OP-03 - Verificar disponibilidad

public boolean verificarDisponibilidad(int idEquipo)
throws SQLException

Devuelve true cuando el equipo esta disponible.
Devuelve false cuando no esta disponible o no existe.

### Consultar motivo de disponibilidad

public String consultarMotivoDisponibilidad(int idEquipo)
throws SQLException

Devuelve el motivo de disponibilidad del equipo.

## 4. Resultados posibles

| Motivo | Disponible |
|---|---|
| DISPONIBLE | true |
| PRESTAMO_ABIERTO | false |
| EQUIPO_DANADO | false |
| EN_MANTENIMIENTO | false |
| BAJA_LOGICA | false |
| EQUIPO_NO_ENCONTRADO | false |
| NO_DISPONIBLE | false |

## 5. Reglas de negocio

Un equipo esta disponible cuando:

- Se encuentra activo.
- Su condicion fisica es OPERATIVO.
- No tiene prestamos abiertos.

Un prestamo vencido sigue considerandose abierto
mientras fecha_devolucion sea NULL.

La disponibilidad no se almacena como un atributo fijo
del equipo. Se calcula mediante consultas SQL.

## 6. Ejemplo de uso

```java
try (Connection conexion = ConexionBD.conectar()) {
    EquipoService servicio = new EquipoService(conexion);

    boolean disponible =
        servicio.verificarDisponibilidad(1);

    String motivo =
        servicio.consultarMotivoDisponibilidad(1);

    System.out.println(disponible);
    System.out.println(motivo);
}
```

En los datos de prueba, el equipo con ID 1 corresponde
a RT-001 y devuelve true y DISPONIBLE.

## 7. Gestion de errores

- ID inexistente: EQUIPO_NO_ENCONTRADO y false.
- Error de conexion o consulta: SQLException.
- Los errores SQL no deben confundirse con una
  respuesta normal de equipo no disponible.

## 8. Integracion con M3 y M4

### M3 - Prestamos (Diego)

Puede consultar la disponibilidad antes de iniciar
un prestamo.

Debe volver a validar la disponibilidad dentro de
su propia transaccion, bloqueando primero la fila
correspondiente de Equipo.

La consulta previa no garantiza por si sola que
otro usuario no pueda realizar un prestamo.

### M4 - Devoluciones (Apaza)

Debe cerrar el prestamo y actualizar la condicion
fisica del equipo dentro de la misma transaccion.

Despues de confirmar la devolucion, puede consultar
nuevamente la disponibilidad.

## 9. Pruebas automaticas

Archivo: db/PruebaInventario.java

| Caso | Resultado esperado | Validacion |
|---|---|---|
| RT-001 | DISPONIBLE | APROBADO |
| SW-002 | PRESTAMO_ABIERTO | APROBADO |
| AP-003 | DISPONIBLE | APROBADO |
| SW-004 | EN_MANTENIMIENTO | APROBADO |
| RT-005 | PRESTAMO_ABIERTO | APROBADO |
| RT-006 | EQUIPO_DANADO | APROBADO |
| SW-007 | BAJA_LOGICA | APROBADO |
| ID -1 | EQUIPO_NO_ENCONTRADO | APROBADO |

Resultado local: 8/8 pruebas aprobadas.
Pruebas fallidas: 0.

## 10. Verificacion SQL Server

```sql
SELECT id_equipo, codigo_inventario,
       estado_fisico, activo, disponible
FROM dbo.vw_DisponibilidadEquipos
ORDER BY id_equipo;
```

Resultados del entorno local:

- Equipos registrados: 8.
- Equipos disponibles: 2.
- Equipos no disponibles: 6.
- Prestamos registrados: 5.
- Prestamos activos: 1.
- Prestamos vencidos: 1.
- Prestamos devueltos: 3.

El octavo equipo, P35-DEMO-01, corresponde a las
pruebas locales de P35 y conserva su baja logica.
No es un requisito de los datos iniciales de prueba.

## 11. Reproduccion de las pruebas

Requisitos:

- Java 21.
- SQL Server 2022.
- Esquema y datos de prueba de P33.
- Archivo local db/conexion.properties configurado.
- Driver JDBC de SQL Server.

Desde CMD, en la raiz del proyecto:

```cmd
mvnw.cmd clean compile
```

```cmd
java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaInventario.java
```

Las pruebas no modifican los datos de SQL Server.
No se deben publicar las credenciales JDBC.

## 12. Conclusion

La consulta de disponibilidad real se encuentra
implementada y validada localmente.

El servicio queda disponible para la integracion
con los modulos de prestamos y devoluciones.

Queda pendiente la revision grupal y la validacion
de las operaciones integradas.