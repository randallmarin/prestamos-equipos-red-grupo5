# P21 - Validaciones y filtros de inventario

## Informacion general

- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario.
- Responsable: Jose Alejandro Velarde Espinal.
- Actividad: ING-31 / P21.
- Fecha de validacion: 07/12/2026.

## Objetivo

Comprobar las validaciones del servicio real
EquipoService.java y acreditar los filtros,
las modificaciones y las reglas de disponibilidad.

## Validaciones implementadas

| Campo | Longitud maxima | Obligatorio |
|---|---:|---|
| Codigo de inventario | 30 | Si |
| Marca | 50 | Si |
| Modelo | 80 | Si |
| Numero de serie | 80 | No |
| Ubicacion | 100 | No |
| Observaciones | 500 | No |

Tipos permitidos:

- ROUTER.
- SWITCH.
- PUNTO_ACCESO.

Condiciones fisicas permitidas:

- OPERATIVO.
- DANADO.
- MANTENIMIENTO.

## Matriz de pruebas complementarias

| Nro. | Entrada invalida | Registro | Actualizacion |
|---|---|---|---|
| 01 | Codigo vacio | Aprobado | Aprobado |
| 02 | Codigo mayor a 30 | Aprobado | Aprobado |
| 03 | Marca vacia | Aprobado | Aprobado |
| 04 | Marca mayor a 50 | Aprobado | Aprobado |
| 05 | Modelo vacio | Aprobado | Aprobado |
| 06 | Modelo mayor a 80 | Aprobado | Aprobado |
| 07 | Numero de serie mayor a 80 | Aprobado | Aprobado |
| 08 | Ubicacion mayor a 100 | Aprobado | Aprobado |
| 09 | Observaciones mayores a 500 | Aprobado | Aprobado |
| 10 | Tipo no permitido | Aprobado | Aprobado |
| 11 | Tipo nulo | Aprobado | Aprobado |
| 12 | Estado fisico no permitido | Aprobado | Aprobado |
| 13 | Estado fisico nulo | Aprobado | Aprobado |
| 14 | Codigo con espacios vacios | Aprobado | Aprobado |
| 15 | Marca nula | Aprobado | Aprobado |
| 16 | Modelo nulo | Aprobado | Aprobado |

## Resultados obtenidos

- Pruebas de registro: 16/16.
- Pruebas de actualizacion: 16/16.
- Total de pruebas: 32.
- Pruebas aprobadas: 32.
- Pruebas fallidas: 0.
- Porcentaje de exito: 100%.

Resultado: VALIDACION P21 EXITOSA.

Se utilizo una conexion simulada mediante Proxy
para verificar que las entradas invalidas fueran
rechazadas antes de ejecutar operaciones JDBC.

No se modificaron registros de SQL Server.

## Pruebas complementarias de actividades anteriores

| Caso | Actividad | Resultado |
|---|---|---|
| Codigo de inventario duplicado | P33/P35 | Aprobado |
| Identificador unico mediante PRIMARY KEY | P33 | Implementado |
| Tipo de equipo invalido en SQL | P33 | Aprobado |
| Estado fisico invalido en SQL | P33 | Aprobado |
| Busqueda por codigo | P35 | Aprobado |
| Filtro de routers | FXML CI | Aprobado |
| Filtro de switches | FXML CI | Aprobado |
| Busqueda sin coincidencias | FXML CI | Aprobado |
| Mostrar todos los equipos | FXML CI | Aprobado |
| Actualizacion de equipo | P35 | Aprobado |
| Baja logica | P35 | Aprobado |
| Rechazo de baja con prestamo abierto | P35 | Aprobado |
| Rechazo de cambio de condicion con prestamo abierto | P35 | Aprobado |
| Equipo danado no disponible | P40 | Aprobado |
| Equipo en mantenimiento no disponible | P40 | Aprobado |
| Equipo inactivo no disponible | P40 | Aprobado |
| Equipo operativo con prestamo abierto no disponible | P40 | Aprobado |

Los resultados anteriores corresponden a pruebas
ya ejecutadas y no se contabilizan nuevamente
dentro de las 32 pruebas complementarias.

## Condicion fisica y disponibilidad

La condicion fisica representa el estado del equipo.

La disponibilidad se calcula considerando:

- Existencia del equipo.
- Estado activo.
- Condicion OPERATIVO.
- Ausencia de prestamos abiertos.

Un equipo operativo no necesariamente esta disponible.

El modulo M3 debe comprobar nuevamente la
disponibilidad dentro de la transaccion de prestamo.

## Reproduccion de las pruebas

Requisito: JDK 21.

Ejecutar desde la raiz del repositorio en CMD:

    mvnw.cmd clean compile
    java -cp target\classes pruebas\p21\PruebaValidacionesInventario.java

En la integracion P44 se usa una sesion simulada de administrador para aislar la validacion de entradas. El Proxy sigue rechazando cualquier acceso JDBC en los 32 casos invalidos. Las operaciones validas requieren revalidacion SQL; las pruebas reales de autorizacion se documentan por separado en P44.

## Referencias

- P16 / ING-27: modelo e inventario en memoria.
- P33 / ING-43: validacion SQL.
- P35 / ING-45: inventario real.
- P40 / ING-50: disponibilidad real.
- Commit b701c54: implementacion del inventario.
- Commit 1a10aa2: correccion de pruebas FXML.
- Commit c2425f9: pruebas de disponibilidad.

## Conclusion

Se comprobaron satisfactoriamente las validaciones
de registro y actualizacion del servicio real.

Las pruebas anteriores complementan la verificacion
de filtros, persistencia y disponibilidad.

No se duplico la implementacion de P35 ni P40.

Queda pendiente la revision del equipo y las pruebas
de integracion de autorizacion por roles.