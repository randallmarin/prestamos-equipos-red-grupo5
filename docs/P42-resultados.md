# P42 — Pruebas de cierre seguro

Ejecución local 08/12/2026, código caee1cf, préstamo demo 7, usuario autenticado 2, RT-001.

- Precondición: activo, equipo no disponible.
- Fallo inyectado después de UPDATE Prestamo y antes de UPDATE Equipo; estado SQL completo permanece igual tras rollback.
- Dos intentos de cierre: A EXITO, B RECHAZADO.
- SQL final: DEVUELTO, OPERATIVO, OPERATIVO, disponible=1, usuario=2, fecha 2026-12-08 20:42:07.
- Fuera de lista activa; historial contiene exactamente un cierre.
- 7/7 comprobaciones OK. Casos operativo, dañado y duplicado secuencial acreditados previamente con PruebaJdbcM4 (6c897ae).

Reproducción: compilar proyecto, ejecutar pruebas/p42/PruebaP42.java con target/classes y driver JDBC en classpath, argumento --demo-local; requiere base demo local y RT-001 disponible. Genera un préstamo de prueba; no ejecutar contra producción. Evidencia PNG de consola para ING-52. No implica fusión a main.
