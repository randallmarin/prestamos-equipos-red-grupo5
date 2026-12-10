# Validación M5 y P58

CI del código 4a1772cb99580ad618d667a2f74797dde5147359: [run 48465854015](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48465854015), 41 archivos Java, 6 pruebas unitarias, 0 fallos, BUILD SUCCESS. No son pruebas SQL.

Prueba integral reproducible: `java -cp "target/classes;$jdbc" pruebas/p58/PruebaP58.java --demo-local`. Usa sesión real, BD demo local y solo un nuevo préstamo DEMO001/RT-001. Compara IDs de M5 contra SQL, verifica rango inválido, cero filas, mismo ID activo/devuelto, rechazo duplicado, disponibilidad e historial. No resembra ni modifica préstamos cerrados. Si hay fallo tras crear ID, consultar SQL antes de reintentar. Aún no ejecutada.

Pendiente abrir interfaz M5, confirmar filtros y captura del mismo ID. P58/P67 permanecen abiertos.
