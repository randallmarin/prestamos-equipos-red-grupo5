# P67 — Verificaciones independientes de M5

No confundir paquete 5d47fb1 (PRE-1006) con código integrado 522542f (PRE-1007). Ambos tienen evidencias separadas. La compilación y regresión UI/SQL del segundo no certifican el binario P66.

Paquete preliminar: verificar VERSION.txt, SHA256SUMS.txt y hashes de archivos distribuidos, sin incluir conexion.properties privada; comprobar búsqueda de PRE-1006 cerrado y cierre de sesión sin escribir en BD. Registrar resultados y capturas. No crear otro préstamo solo para paquete obsoleto.

Código integrado: comprobar cierre de sesión, inventario final RT-001 y consulta de estudiante; P63 ejecutará rollback focalizado. P58 matriz debe conservar referencia exacta de cada versión. M5, regresión integral y empaquetado del candidato final pendientes. No etiquetar ni certificar candidato definitivo.
