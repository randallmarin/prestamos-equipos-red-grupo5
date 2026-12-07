# P16 - Inventario en memoria

## Informacion general

- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario.
- Responsable: Jose Alejandro Velarde Espinal.
- Actividad: ING-27 / P16.
- Fecha de validacion: 07/12/2026.

## Objetivo

Validar el modelo Equipo.java y las operaciones
iniciales de registro, busqueda y listado de
equipos utilizando datos ficticios en memoria.

## Archivos

- Equipo.java: modelo compartido existente.
- InventarioMemoria.java: servicio de prueba.
- PruebaInventarioMemoria.java: pruebas automatizadas.

El prototipo reutiliza el modelo existente y no
modifica EquipoService.java ni SQL Server.

## Reproduccion

Requisito: JDK 21.

Ejecutar desde la raiz del repositorio en CMD:

    mkdir target\p16

    javac -d target\p16 src\main\java\pe\edu\uni\fiee\prestamosequiposredgrupo5\model\Equipo.java pruebas\p16\InventarioMemoria.java pruebas\p16\PruebaInventarioMemoria.java

    java -cp target\p16 PruebaInventarioMemoria

La compilacion se realiza de forma independiente
para evitar dependencias de JavaFX y JDBC.

## Resultados

| Nro. | Prueba | Resultado |
|---|---|---|
| 01 | Registrar router | Aprobado |
| 02 | Registrar switch | Aprobado |
| 03 | Registrar punto de acceso | Aprobado |
| 04 | Rechazar codigo duplicado | Aprobado |
| 05 | Buscar equipo existente | Aprobado |
| 06 | Buscar equipo inexistente | Aprobado |
| 07 | Listar tres equipos | Aprobado |
| 08 | Validar cantidad de equipos | Aprobado |
| 09 | Rechazar campos vacios | Aprobado |
| 10 | Rechazar tipo invalido | Aprobado |
| 11 | Rechazar estado fisico invalido | Aprobado |
| 12 | Busqueda sin distinguir mayusculas | Aprobado |

- Total de pruebas: 12.
- Pruebas aprobadas: 12.
- Pruebas fallidas: 0.
- Porcentaje de exito: 100%.

Resultado: VALIDACION P16 EXITOSA.

## Historial del desarrollo

- a545232: Creacion del modelo Equipo.java.
- 2e17b03: Busqueda y disponibilidad mediante JDBC.
- 7bcb2e0: Controlador con datos simulados.

La implementacion complementaria en memoria
fue validada el 07/12/2026.

## Conclusion

Se verificaron las operaciones iniciales del
inventario mediante datos ficticios en memoria.

No se duplicaron los modelos compartidos ni
se modifico el esquema SQL existente.

El servicio en memoria se conserva exclusivamente
para acreditar P16. La aplicacion real utiliza
el servicio JDBC desarrollado en P35 y P40.