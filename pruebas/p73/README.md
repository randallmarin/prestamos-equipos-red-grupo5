# P73 - Ensayo de registro y consulta del router

## 1. Informacion general

- Universidad Nacional de Ingenieria.
- Facultad de Ingenieria Electrica y Electronica.
- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario y Base de Datos.
- Responsable: Jose Alejandro Velarde Espinal.
- Actividad: P73 / ING-83.
- Fecha: 08/12/2026.
- Rama: feature/equipos.
- Estado: Ensayo preliminar.

## 2. Objetivo

Verificar la consulta y disponibilidad de un router operativo del inventario, preparando los datos necesarios para el ensayo posterior del modulo M3 de prestamos.

## 3. Entorno de ejecucion

- Microsoft OpenJDK 21.
- JavaFX 21.0.6.
- SQL Server 2022 Developer.
- Microsoft JDBC Driver 13.6.2.jre11.
- Base de datos: PrestamosEquiposRed.
- Herramientas: CMD, sqlcmd y Maven Wrapper.

## 4. Router seleccionado

| Campo | Valor |
|---|---|
| ID del equipo | 1 |
| Codigo de inventario | RT-001 |
| Tipo | ROUTER |
| Marca | Cisco |
| Modelo | ISR 1100 |
| Ubicacion | Lab A |
| Estado fisico | OPERATIVO |
| Activo | Si |
| Disponible | Si |

El equipo corresponde a los datos ficticios existentes en la base de datos.

No fue necesario registrar un router adicional.

## 5. Verificacion mediante SQL Server

### Consulta de disponibilidad

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "SELECT id_equipo, codigo_inventario, estado_fisico, activo, disponible FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario = 'RT-001';"

Resultado obtenido:

- id_equipo: 1.
- codigo_inventario: RT-001.
- estado_fisico: OPERATIVO.
- activo: 1.
- disponible: 1.

### Consulta de caracteristicas

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "SELECT id_equipo, codigo_inventario, tipo, marca, modelo, ubicacion, estado_fisico FROM dbo.Equipo WHERE codigo_inventario = 'RT-001';"

Se verificaron correctamente las caracteristicas del router seleccionado.

## 6. Verificacion mediante Java

Desde la raiz del repositorio, compilar el proyecto si fuera necesario:

    mvnw.cmd clean compile

Ejecutar la prueba de disponibilidad:

    java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaInventario.java

Resultado obtenido:

    APROBADO | RT-001 | DISPONIBLE | Disponible: true
    PRUEBAS APROBADAS: 8/8
    PRUEBAS FALLIDAS: 0
    VALIDACION P40 EXITOSA

Los resultados de Java y SQL Server coinciden respecto a la disponibilidad del router.

## 7. Matriz de verificacion

| ID | Caso | Resultado |
|---|---|---|
| CP01 | Consultar router RT-001 | Aprobado |
| CP02 | Verificar tipo ROUTER | Aprobado |
| CP03 | Verificar estado OPERATIVO | Aprobado |
| CP04 | Verificar estado activo | Aprobado |
| CP05 | Verificar disponibilidad SQL | Aprobado |
| CP06 | Verificar disponibilidad Java | Aprobado |

Los resultados corresponden al ensayo preliminar del 08/12/2026.

## 8. Guion de demostracion

1. Iniciar la aplicacion desde la version integrada validada.
2. Acceder con un usuario autorizado.
3. Ingresar al modulo de inventario.
4. Buscar el equipo RT-001.
5. Mostrar sus caracteristicas de identificacion.
6. Verificar que su estado fisico sea OPERATIVO.
7. Confirmar que el equipo se encuentre activo y disponible.
8. Comunicar el codigo e ID del router al responsable del modulo M3.
9. Finalizar la demostracion de M2 sin registrar un prestamo.

Este guion sera ejecutado sobre la version candidata y la base restaurada para el ensayo definitivo.

## 9. Informacion para el modulo M3

Responsable receptor: Diego.

- Codigo de inventario: RT-001.
- ID preliminar del equipo: 1.
- Tipo: ROUTER.
- Estado fisico: OPERATIVO.
- Disponibilidad preliminar: true.

El identificador y la disponibilidad deberan comprobarse nuevamente en la base de datos compartida de ensayo antes de ejecutar P74.

No se ha realizado ningun prestamo durante P73.

## 10. Evidencias

- P73_01_Disponibilidad_Router_SQL.png.
- P73_02_Caracteristicas_Router.png.
- P73_03_Disponibilidad_Java.png.

Las capturas corresponden a las consultas SQL y a las pruebas Java ejecutadas localmente.

## 11. Dependencias y pendientes

- P54 / ING-64: pruebas de inventario.
- P67 / ING-77: validacion de la version candidata.
- P69 / ING-79: restauracion del backup.
- P74: ensayo del modulo de prestamos.
- Ejecutar el guion sobre la aplicacion integrada.
- Confirmar el router en la base restaurada.
- Compartir el codigo e ID definitivo con Diego.
- Obtener la conformidad del equipo.

## 12. Conclusion

El ensayo preliminar permitio verificar satisfactoriamente las caracteristicas y disponibilidad del router Cisco ISR 1100, identificado mediante el codigo RT-001.

Las consultas SQL y las pruebas Java confirmaron que el equipo se encuentra operativo, activo y disponible.

No se modificaron registros ni se realizaron prestamos.

El ensayo definitivo queda condicionado a la validacion de la version candidata P67 y a la restauracion de la base de datos P69.

## 13. Ensayo definitivo y validacion grupal - 10/12/2026

### 13.1. Entorno del ensayo definitivo

- Candidato de referencia: 4c50794.
- Backup: PrestamosEquiposRed_P68_Definitivo_4c50794.bak.
- Base restaurada: PrestamosEquiposRed_P69.
- SQL Server destino: 2025, version 17.0.1000.7.
- Responsable M2: Jose Alejandro Velarde Espinal.
- Responsable de ejecucion: Apaza.
- Coordinacion del modulo M3: Diego.

### 13.2. Verificacion definitiva del router

| Campo | Resultado |
|---|---|
| ID del equipo | 1 |
| Codigo de inventario | RT-001 |
| Tipo | ROUTER |
| Marca | Cisco |
| Modelo | ISR 1100 |
| Estado fisico | OPERATIVO |
| Activo | Si |
| Disponibilidad inicial | Si |
| Disponibilidad durante el prestamo | No |
| Disponibilidad despues de la devolucion | Si |

Los resultados fueron corroborados mediante el acta del ensayo realizado sobre la base restaurada por Apaza y las evidencias registradas por Diego en P74.

### 13.3. Coordinacion con el modulo M3

Se proporcionaron los datos del router RT-001, ID 1, como insumo para P74.

El ensayo grupal utilizo al estudiante ficticio ENSAYOG5P7201, ID 7, y genero el prestamo PRE-015, ID 15.

Se confirmo la disponibilidad inicial del router, el cambio de disponibilidad durante el prestamo y su recuperacion despues de la devolucion en condicion OPERATIVO.

P74 cuenta con la conformidad funcional de Randall y se encuentra en estado Done.

No se registraron nuevos equipos ni se realizaron prestamos adicionales como parte de P73.

### 13.4. Evidencias y trazabilidad

- Evidencia de disponibilidad inicial: 01_Estudiante_Router_Disponible_Antes.png, registrada por Diego en P74.
- P74: https://linear.app/cib02-prestamos-equipos-g5/issue/ING-84
- P69: https://linear.app/cib02-prestamos-equipos-g5/issue/ING-79

Acta oficial del ensayo:

https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/e2fdbdc7b051c945203432aa89ee593cf1b6fdaa/docs/evidencias/2026-12-10/Ensayo_P69_P74_P75_P76.md

Revision de Randall:

https://linear.app/cib02-prestamos-equipos-g5/issue/ING-83

### 13.5. Alcance y limitaciones

Se reutilizan las evidencias del ensayo grupal, sin repetir pruebas ni modificar la base restaurada.

La validacion funcional del router esta respaldada documentalmente. La certificacion criptografica del ejecutable candidato y la identificacion inequivoca de la ventana utilizada permanecen fuera del alcance de P73 y corresponden al seguimiento de la version candidata.

### 13.6. Conclusion definitiva

Se confirma documentalmente que el router RT-001, ID 1, se encontraba operativo, activo y disponible en la base restaurada antes del ensayo de prestamos.

El modulo M2 proporciono correctamente el insumo requerido por M3, permitiendo la continuidad del ensayo grupal y verificando la recuperacion de disponibilidad despues de la devolucion.

Se considera cumplido el objetivo funcional de P73 y se solicita su revision y cierre formal, adjuntando la evidencia original correspondiente.