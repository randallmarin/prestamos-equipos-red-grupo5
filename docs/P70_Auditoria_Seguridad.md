# P70 / ING-80 — Auditoría preliminar de seguridad del repositorio

Fecha: 08/12/2026 (Perú). Responsable: Randall Marin. Estado: revisión parcial; no certificación de ausencia de secretos. Repositorio público, rama principal main. Base inspeccionada antes de este informe: cd4839e.

## Alcance y método
- Se consultaron los árboles recursivos de nueve ramas, sin truncamiento; 246 objetos de archivo distintos por SHA: 141 textuales y 105 binarios (PNG/JPG/VPP/DOCX). Los conteos por rama incluyen archivos compartidos.
- Se consultaron los listados de commits de las nueve ramas (hasta 100 por rama): 127 SHA distintos en las respuestas. Se revisaron metadatos y se seleccionaron 13 diffs de cambios vinculados a configuración, autenticación, JDBC, SQL y empaquetado. No se escanearon todos los diffs ni todos los objetos.
- Se inspeccionaron 16 versiones de archivos de configuración, scripts SQL, conexión Java y documentación, más los dos workflows de la rama de préstamos. Se buscaron patrones de tokens conocidos, claves privadas y asignaciones de contraseñas; se revisó el contexto de las coincidencias sin publicar valores.
- Historial de la ruta exacta db/conexion.properties: consulta por cada una de las nueve ramas, cero commits devueltos. La consulta de releases devolvió cero elementos. La consulta de tags no estuvo disponible.
- El clon Git completo falló por resolución DNS del entorno de revisión; no se ejecutó Gitleaks ni un escáner integral. El acceso mediante GitHub sí funcionó. No se certifica historial de refs eliminados, objetos inaccesibles, PR, artefactos de CI, binarios ni descarga individual por los integrantes.

| Rama | Commit | Archivos | Entradas de historial devueltas |
|---|---|---:|---:|
| feature/devoluciones | ab7c6f6 | 36 | 28 |
| feature/equipos | 02d24dc | 40 | 32 |
| feature/prestamos | f991ca7 | 141 | 78 |
| feature/prestamos-1 | 6802b86 | 16 | 8 |
| feature/reportes | 8c2e826 | 22 | 13 |
| feature/usuarios | 66598c1 | 90 | 29 |
| integration/p30-menu-principal | f99e111 | 90 | 71 |
| integration/p44-m1-m2 | cd4839e | 149 | 79 |
| main | d4f40d0 | 16 | 9 |

Diffs inspeccionados: 0724460, b7a57b0, c6fb51e, b701c54, 17ecf28, 2b10aa7, a08cdbf, 46f4733, 1c229a8, f991ca7, 9e5fd22, 15df7e0, 6f23663.

## Hallazgos y acciones
| ID | Resultado | Acción |
|---|---|---|
| S01 | No se hallaron credenciales reales confirmadas ni patrones de tokens o claves privadas en el subconjunto inspeccionado. | Completar escaneo integral antes de cierre. |
| S02 | No aparecen db/conexion.properties, .env, .bak, claves privadas por extensión ni JAR/ZIP en los nueve árboles actuales. El historial consultado de la ruta JDBC exacta devuelve cero commits. | Verificar otras rutas y todo el historial; la ausencia de un nombre no garantiza ausencia de secretos. |
| S03 | Las plantillas JDBC consultadas contienen marcadores de sustitución; ConexionBD lee configuración externa. Scripts demo contienen cuentas ficticias y hashes; no usar esas cuentas en datos reales ni en servidores públicos. | Mantener configuración privada y limitar entorno demo. |
| S04 | En validacion-fxml.yml las coincidencias de CREATE LOGIN y db.password en f991ca7 corresponden a variables con contraseñas aleatorias de CI; SQL Server corre en contenedor de prueba ligado a localhost. | Revisar registros/artefactos de CI por exposición accidental; no se inspeccionaron. |
| S05 | Dos variantes de .gitignore protegen /db/conexion.properties; la variante observada en feature/devoluciones no incluye esa regla. No todas las ramas tienen protección preventiva uniforme. | Consolidar reglas de exclusión de configuración privada, .env, claves y backups no autorizados antes de integrar; no ignorar plantillas ni evidencia legítima. |
| S06 | En capturas P25 y P60 facilitadas para la entrega se aprecian nombres de usuario o rutas de entorno local. No constituyen contraseñas, pero son datos identificativos evitables en repositorio público. | Minimizar/recortar futuras evidencias; evaluar con el equipo sustitución de capturas existentes. La eliminación de una versión actual no elimina el historial. No se han revisado exhaustivamente los 105 binarios. |
| S07 | No se halló .bak final en árboles actuales; no se ha inspeccionado el backup P68/P69 ni la distribución candidata P66. | Validar datos ficticios, ausencia de credenciales, checksum, restauración y paquete limpio. |

## Cierre pendiente
Realizar clon completo de todas las ramas y tags en equipo autorizado, ejecutar escáner de secretos sobre historial completo con salidas redactadas, revisar resultados y binarios/capturas/artefactos; verificar paquete final y backup. Si se confirma credencial real expuesta, revocar/rotar primero y coordinar saneamiento de historial; no copiar valores en Linear. No modificar main, no cambiar visibilidad y no reescribir historial sin acuerdo. Esta auditoría no autoriza publicación final P70.

## 8. Escaneo automatizado local — 08/12/2026, 00:19 (Perú)

Ejecutado por Randall en Windows, Git 2.45.1.windows.1 y Gitleaks 8.30.1 (instalado mediante WinGet). Se actualizó correctamente origin mediante `git fetch origin "+refs/heads/*:refs/remotes/origin/*" --tags` (rama remota de integración en 2c1cacb). Se ejecutó:

```powershell
gitleaks git . --log-opts="--all" --redact=100 --report-format=json --report-path="$env:TEMP\P70_gitleaks.json"
```

Resultado observado en captura: **107 commits escaneados**, aproximadamente 611117 bytes (611.12 KB), 2.76 s, **no leaks found**. No se muestran ni se publican valores de secretos; el JSON se mantiene local y no fue inspeccionado. Evidencia gráfica recortada preparada, pendiente publicación. El resultado sustituye la limitación anterior de no haber ejecutado el escáner, pero no certifica ausencia absoluta de secretos. El conteo de Gitleaks (107) difiere de los 127 SHA de metadatos anteriores; verificar refs y si el repositorio es superficial, y distinguir commits con diffs procesados de commits enumerados. No se afirma cobertura de todos los objetos ni binarios. Pendientes revisión de capturas/artefactos/backup, protección uniforme y escaneo del candidato final.

## 9. Verificación de referencias y publicación de evidencia — 08/12/2026, 00:22 (Perú)

En la captura de terminal posterior al escaneo y a la publicación de documentación se observa `git rev-list --all --count` = 132, `git rev-parse --is-shallow-repository` = false y nueve ramas remotas (sin contar origin/HEAD, que es una referencia simbólica). HEAD local/remoto verificado: `f465b02c1b27e1ca91a569cd04cedd2f167f9540`. [Captura del resultado Gitleaks](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/f465b02c1b27e1ca91a569cd04cedd2f167f9540/docs/evidencias/2026-12-08/P70/P70_gitleaks_resultado.png) publicada en GitHub y adjunta en Linear ING-80. El conteo de 132 corresponde a un momento posterior al escaneo de 107 commits; la diferencia exacta no está conciliada (posibles merges y nuevos commits). No afirmar cobertura idéntica de ambos conteos. No se requiere repetir las pruebas ahora; se conserva el resultado de cero hallazgos del escaneo efectuado y se programa una nueva revisión del candidato cuando esté disponible. Pendientes binarios, backup, reglas uniformes de exclusión y revisión final. El VPP local modificado no se incluyó en la publicación de evidencia.

## 10. Proteccion preventiva de archivos - 08/12/2026

- Actualice las reglas de .gitignore en integration/p44-m1-m2.
- Archivos privados protegidos: 5/5 comprobaciones.
- Rutas de entregables permitidas: 7/7 comprobaciones.
- Total: 12/12 comprobaciones satisfactorias.
- No se detectaron archivos rastreados afectados.
- No modifique Java, SQL ni diagramas.
- Pendiente incorporar las reglas a la integracion final.

Evidencia: docs/evidencias/2026-12-08/P70/P70_proteccion_gitignore.png


## 11. Revisión focalizada de árboles actuales — 09/12/2026

Se consultaron por GitHub los cuatro árboles recursivos siguientes, todos sin truncamiento. Se verificaron nombres de archivos (no contenido binario), presencia de la plantilla y reglas de exclusión. GitHub informa visibilidad pública y main como rama predeterminada; no se modificaron.

| Rama | SHA | Archivos | PNG/JPG/JPEG/DOCX/PDF/VPP | Reglas P70 ampliadas |
|---|---|---:|---:|---|
| integration/p44-m1-m2 | dc6c5c08c87a4f84524b3893663ffbf627373e2a | 152 | 71 | Sí |
| integration/p46-m4-jdbc | 63b1821053d7d237a6df2bb9d0fe1ae0a0aed9be | 151 | 55 | No |
| integration/p66-empaquetado | 5d47fb1de9e55351efee4850f62f3d33045f0dbd | 152 | 55 | No |
| feature/reportes | 7ee557bc0f470f597c8828282fc6447ea92c63a5 | 160 | 74 | Sí |

- 0 coincidencias por nombre en estos cuatro árboles para conexion.properties, .env/.env.*, extensiones .pem/.key/.pfx/.p12/.jks/.bak/.zip/.jar (sin distinguir mayúsculas). Las cuatro ramas incluyen db/conexion.properties.example y db-backup/.gitkeep. El recuento de binarios se limita a las extensiones de la tabla y no representa objetos únicos.
- Las cuatro protegen /db/conexion.properties. P46/P66 no contienen las reglas ampliadas P70 de .env, claves, backups y .vpp.bak. Incorporar las reglas de dc6c5c0 al candidato final, sin alterar ramas ajenas ni añadir backups por fuerza sin revisión de datos y autorización.
- La consulta no inspeccionó bytes de capturas, VPP, DOCX, artefactos o backup, ni todos los refs/historial; no es un nuevo escaneo de secretos. El intento de ampliar la consulta a las doce ramas no se completó por límite de llamadas; no se atribuyen resultados a las ocho ramas restantes.
- [CI P66 exitosa](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48371257615) y [acta independiente](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/63b1821053d7d237a6df2bb9d0fe1ae0a0aed9be/docs/P67-acta-validacion-preliminar.md) son evidencia preliminar; el hash local del paquete no se cotejó. No se ha descargado ni inspeccionado el ZIP por esta revisión.

### Repetición en el candidato definitivo (pendiente)
En una copia limpia autorizada, actualizar ramas y tags, verificar que no sea superficial, comparar git rev-list --all --count antes/después y registrar alcance exacto de Gitleaks. Mantener el informe JSON redactado fuera del repositorio. Revisar la lista de archivos rastreados y los que coincidan con reglas de exclusión, contenido de binarios y capturas, historial, configuración JDBC, paquete y backup; confirmar que no hay datos reales. Si se confirma un secreto, rotar/revocar primero, no copiar su valor a Linear y coordinar saneamiento. El escaneo del 08/12 no cubre los commits posteriores por definición.

No se modifica main ni la visibilidad; P70 permanece abierto hasta superar los controles finales.
