# Validación local — 5 de diciembre de 2026

Pruebas realizadas en Windows, Java 21, Maven y SQL Server 2025. Rama de trabajo: `feature/usuarios`. [PR #8](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/8).

Las **24 capturas PNG originales** están publicadas en el commit `379c526` y organizadas por actividad:

- [P33 — Validación SQL y JDBC (4 imágenes)](./P33/)
- [P34 — Autenticación con SQL Server (10 imágenes)](./P34/)
- [P39 — Registro y consulta de estudiantes (10 imágenes)](./P39/)

Las carpetas contienen las evidencias de las pruebas locales descritas a continuación.

## P33 — ING-43

Validé de forma independiente el esquema de Velarde, commit `c6fb51e`: cuatro tablas, tres usuarios, tres estudiantes, siete equipos, cinco préstamos, dos equipos disponibles. Pruebas de restricciones: 7 aprobadas de 7. Conexión JDBC exitosa por TCP local 1433 (endpoint TSQL Default TCP). [PR #3](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/3).

Capturas seleccionadas: tablas creadas; conteo de registros; validación SQL 7/7; conexión JDBC exitosa (4).

## P34 — ING-44

Validé compilación de M1, acceso administrador y encargado, cierre de sesión, rechazo de contraseña incorrecta y usuario inactivo, manejo del fallo de conexión y recuperación de acceso, y acceso al módulo de estudiantes como encargado. Verifiqué que `db/conexion.properties` está ignorado y no rastreado por Git.

Capturas seleccionadas: compilación, acceso, cierre, rechazos, fallo, recuperación, acceso del encargado y verificación Git (10). Los permisos específicos por rol quedan pendientes de acuerdo grupal.

## P39 — ING-49

Validé carga de estudiantes, registro de DEMO004, búsqueda por código, duplicado rechazado, campos vacíos, estudiante inexistente, persistencia por consulta SQL y reapertura de JavaFX, manejo de fallo JDBC y búsqueda como encargado.

Capturas seleccionadas: los diez casos anteriores (10). Queda revisión e integración P44.

No se incluyen archivos de configuración privada, credenciales reales ni respaldos de la base de datos. Los estados de las tareas no se modifican con este registro.
