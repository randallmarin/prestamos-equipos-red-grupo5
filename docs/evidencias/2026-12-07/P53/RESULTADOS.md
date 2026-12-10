# P53 — Registro de cierre M1

Fecha local: 07/12/2026, 19:07 (Perú). Rama: integration/p44-m1-m2. Programa: pruebas/p53/PruebaCierreM1.java (6f23663); matriz previa: 9ca78ed. El commit local exacto no aparece en la captura. Transcripción de la captura original de terminal enviada por Randall, no log bruto ni nueva ejecución independiente.

## Compilación

29 archivos Java, target 21, BUILD SUCCESS. Tiempo 1.898 s. Finalizó 2026-12-07T19:07:32-05:00. Advertencia: nombre de módulo termina en dígito; no impidió compilación.

## Salida observada

```text
OK 1: login SQL administrador
OK 2: login SQL encargado
OK 3: rechaza contrasena incorrecta
OK 4: rechaza cuenta inactiva
OK 5: rechaza usuario vacio
OK 6: rechaza contrasena vacia
OK 7: ADMINISTRADOR registra P53A-85BE7150
OK 8: ADMINISTRADOR consulta persistente P53A-85BE7150
OK 9: ADMINISTRADOR rechaza duplicado
OK 10: ENCARGADO registra P53E-85BE7150
OK 11: ENCARGADO consulta persistente P53E-85BE7150
OK 12: ENCARGADO rechaza duplicado
OK 13: rechaza registro con campos vacios
OK 14: busqueda de estudiante inexistente
OK 15: rechaza busqueda vacia
TOTAL: 15/15 PRUEBAS DE CIERRE P53 SUPERADAS
Se conservan dos estudiantes ficticios P53A/P53E como evidencia; no se borran datos.
```

## Alcance

6 comprobaciones de autenticación real, 6 de registro/consulta persistente/duplicado por rol, 3 de validación y búsqueda. Los dos registros son ficticios. No repetir el programa innecesariamente. No acredita nueva prueba de interfaz, fallo de conexión ni integración M3–M5. Fallo y recuperación JDBC acreditados históricamente en P34/P39.

[Ver captura original de las 15 pruebas](./P53_01_cierre_M1_15_de_15.png). Publicación binaria confirmada en GitHub en la revisión del commit 3c7c296. Adjunto directo confirmado en [P53 / ING-63 en Linear](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-63), comentario 28a91632-e58f-4546-b31d-dc7712b337a0.
