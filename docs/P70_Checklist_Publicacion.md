# P70 / ING-80 — Checklist de revisión y publicación del repositorio

**Responsable:** Randall Marin — Grupo 5. **Fecha:** 06/12/2026. **Estado:** preparación, no aceptación final.

## 1. Revisión preliminar realizada

Base M1: [de2c1c8](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/de2c1c8f20e17e20a30a9987658a95ceefb32683). Se consultó el estado del repositorio y los árboles de las ocho ramas (listados sin truncar):

| Rama | Commit inspeccionado | Archivos rastreados |
|---|---|---:|
| feature/usuarios | de2c1c8 | 89 |
| feature/equipos | b701c54 | 30 |
| feature/prestamos | 40d52ab | 27 |
| feature/devoluciones | ab7c6f6 | 36 |
| feature/reportes | 8c2e826 | 22 |
| integration/p30-menu-principal | ce2276c | 83 |
| main | d4f40d0 | 16 |
| feature/prestamos-1 | 6802b86 | 16 |

- [x] Consultar visibilidad: GitHub informa **public**; no se ha cambiado.
- [x] Revisar nombres de archivos de los árboles actuales: no aparece `db/conexion.properties` ni un .bak definitivo; los scripts SQL se localizan en M2 y en la integración simulada.
- [x] Consultar historial por la ruta exacta `db/conexion.properties` en las ocho ramas: la API no devolvió commits para esa ruta.
- [x] Revisar .gitignore M1, plantillas JDBC M1/M2 y referencias a credenciales en una selección de código, scripts y documentación de conexión/pruebas. Las plantillas tienen campos de sustitución; existen referencias de prueba y configuraciones de entorno que deben revisarse antes de consolidar. No se publican valores de credenciales en este documento.
- [x] Verificar que el README principal anterior era mínimo y completar instrucciones, enlaces y estructura de la rama.
- [x] Identificar versiones declaradas de JDK, JavaFX, Maven, JDBC y SQL Server. Hay diferencia entre el entorno SQL Server 2022 declarado en M2 y 2025 declarado en M1; no se certifica compatibilidad de restauración.

**Límite de la revisión:** revisión de nombres de árboles, historial de una ruta específica y selección de texto, no auditoría exhaustiva de secretos. No se inspeccionó el contenido completo de todos los commits, binarios, capturas, releases, otros refs ni historiales eliminados; no se ha realizado un clon independiente ni verificado accesos desde otra cuenta. La ausencia de la ruta consultada no demuestra ausencia de secretos. Dado que el repositorio ya es público, cualquier credencial real encontrada debe considerarse potencialmente expuesta: notificar al responsable, revocar/rotar y resolver exposición antes de presentar la entrega. No copiar valores sensibles en issues o capturas.

## 2. Validaciones para la entrega final

| Estado | Validación | Responsable / dependencia |
|---|---|---|
| Pendiente | Integrar M1–M5 con SQL real y corregir defectos; verificar los permisos en servicios | P44–P47, P60–P64 |
| Pendiente | Revisar nuevo P35 de Velarde (b701c54): CRUD SQL, autorización común, bloqueo transaccional, evidencias y compatibilidad | Randall / Velarde |
| Pendiente | Validar candidato y registrar commit de los cinco módulos | Apaza — [P67](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-77) |
| Pendiente | Entregar VPP consolidado y exportaciones legibles | Diego — [P65](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-75) |
| Parcial | Empaquetado preliminar M1 validado; generar paquete final sin secretos y probar fuera del IDE en segundo equipo | Randall — [P66](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-76) |
| Pendiente | Backup definitivo con datos ficticios, versión, ruta/enlace y SHA-256 | Velarde — [P68](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-78) |
| Pendiente | Restauración independiente, conexión y pruebas del candidato | Apaza — [P69](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-79) |
| Parcial | README completo para candidato: confirmar versiones exactas, ruta real del backup y comandos finales | Randall — P70 |
| Parcial | Auditoría preliminar de nueve ramas y 13 diffs; falta escaneo integral de todos los refs e historial, documentos, capturas, backup y artefactos | Randall + responsables |
| Pendiente | Clon limpio en otro equipo, compilación, ejecución y acceso a documentación/backup desde otra cuenta | Randall + equipo |
| Pendiente | Verificar contribuciones reales, historial y estado de PR; coordinar fusión sin sobrescribir trabajo de otros módulos | Randall + equipo |
| Pendiente | Identificar commit/tag final y verificar descarga sin sesión o desde otra cuenta; no etiquetar antes de P67–P69 | Randall |
| Pendiente | Informe final editable/PDF y trazabilidad, enlaces y checklist final de entrega | Luis P71 / Randall P77 |
| Pendiente | Adjuntar captura legible de revisión final en Linear y comunicar entrega al grupo | Randall P70 |

## 3. Procedimiento de verificación reproducible

En una copia limpia del candidato, comprobar el commit y el entorno, sin imprimir la configuración privada:

```powershell
git status --short
git rev-parse HEAD
git log --all --oneline -- db/conexion.properties
git ls-files db/conexion.properties
git check-ignore db/conexion.properties
java -version
.\mvnw.cmd -version
.\mvnw.cmd clean test
.\mvnw.cmd -Pp66 -DskipTests clean package
```

La revisión final debe además incluir un escaneo de secretos con una herramienta apropiada sobre todos los refs e historial accesible (por ejemplo Gitleaks, si está instalada), revisión manual de resultados y archivos binarios y evidencias. No guardar resultados que contengan secretos en GitHub. Confirmar también que el paquete distribuido no contiene `db/conexion.properties`, que las cuentas de demostración son exclusivamente de un entorno de prueba y que el backup no contiene información real. Registrar herramienta, versión, alcance, fecha, responsable y resultado sin valores sensibles.

Prueba independiente: restaurar el backup P69, configurar localmente el archivo JDBC, ejecutar el candidato con `java -jar` o el lanzador aprobado, probar login, estudiante, inventario, préstamo, devolución y reportes. Registrar capturas de resultados reales, no repetir ni reutilizar capturas M1 como prueba integrada. Revisar acceso al enlace del repositorio y de la distribución/backup con otra cuenta o sesión sin autenticar, según corresponda.

## 4. Acta de publicación (completar después de validar)

| Campo | Valor |
|---|---|
| Commit candidato / tag final | Pendiente |
| Fecha y responsables de revisión | Pendiente |
| Versión exacta IntelliJ / JDK / Maven / JavaFX / JDBC | Entorno local: IntelliJ 2025.3.6.1 (IU-253.33813.55), OpenJDK Microsoft 21.0.12.1 LTS, Maven 3.8.5, JavaFX 21.0.6 y JDBC 13.6.2.jre11. Pendiente comprobar candidato. |
| Motor y build SQL Server de origen y destino | Local M1: SQL Server 2025, 17.0.1155.3, RTM, Standard Developer Edition (64-bit); origen y destino del backup pendientes P68/P69. |
| Ubicación y checksum del .bak | Pendiente P68 |
| Evidencia de restauración | Pendiente P69 |
| Distribución final y checksum | Pendiente P66/P67 |
| Resultado del escaneo de secretos | Gitleaks 8.30.1: 107 commits procesados, 0 hallazgos, 2.76 s (08/12). Pendiente conciliar cobertura, revisar binarios y repetir sobre candidato final. |
| Evidencia clon limpio y acceso independiente | Pendiente |
| Conformidad final del equipo | Pendiente |

No se declara P70 Done: el README y este checklist permiten adelantar trabajo, pero la publicación final depende de los resultados reales anteriores.

## 5. Avance del 08/12/2026

Versiones locales verificadas mediante java -version, Maven Wrapper, About de IntelliJ y consulta SERVERPROPERTY en SSMS. Windows 10 amd64 según Maven. Visual Paradigm CE 18.1 build 20261201 según [P25](evidencias/2026-12-07/P25/RESULTADOS.md). Ver [README actualizado](../README.md). Cuatro recortes de capturas preparados para publicación sin rutas locales ni nombre de equipo. No se certifica candidato ni restauración. Un backup generado en SQL Server 2025 no se restaura directamente en 2022; confirmar motor de origen y destino en P68/P69.

## 6. Auditoría preliminar — 08/12/2026

[Informe de alcance y hallazgos](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/2ca5d559401dbab2ab6de6ea72d65a048e12bb99/docs/P70_Auditoria_Seguridad.md). Nueve árboles, 127 SHA de metadatos, 13 diffs focalizados y 18 versiones de archivos consultadas. No se identificaron credenciales reales confirmadas en la muestra; quedan pendientes el escaneo integral (clon bloqueado por DNS), revisión de binarios, protección uniforme de configuración y revisión de evidencias con identificadores locales. No se declara ausencia de secretos ni aceptación final.

## 7. Escaneo automatizado local — 08/12/2026

[Informe actualizado](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/896e0080da05d0cef65bf1a38a2b6e8f464d382c/docs/P70_Auditoria_Seguridad.md). Gitleaks 8.30.1, git --all con ramas remotas actualizadas, 107 commits procesados, 611.12 KB, 2.76 s y cero hallazgos. Evidencia recortada pendiente de publicación. Pendiente verificar alcance de refs/historial frente al inventario de 127 SHA anterior, revisar binarios y realizar verificación final del candidato. No equivale a ausencia absoluta de secretos.


## 8. Actualización de cierre preliminar — 09/12/2026

| Control | Resultado verificable / siguiente acción |
|---|---|
| README de instalación | Actualizado a base M1/M2 y referencias de P46/P66/P67. Las versiones locales comprobadas anteriormente se conservan. |
| P46/P56 | Done en Linear; [PR #11](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/11) revisado, pendiente resolución de hora efectiva P08 y compilación del SHA corregido. |
| P66 | [CI exitosa](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48371257615), candidato preliminar 5d47fb1; arranque independiente y PRE-1006 reportados por Apaza. Falta cotejo hash y paquete final M1–M5. |
| P67 | In Progress; [acta preliminar](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/63b1821053d7d237a6df2bb9d0fe1ae0a0aed9be/docs/P67-acta-validacion-preliminar.md). RC-M5-01 bloquea aceptación; P58 pendiente. |
| M5 | Rama feature/reportes 7ee557b, base JDBC incorporada, ReporteService aún con datos ficticios; P38 figura Done por integración de base, no se acredita implementación. |
| Seguridad | Inventario focalizado de cuatro árboles actuales sin truncar; protección de archivos ampliada presente en P44 y reportes, no en P46/P66. Ver [auditoría](P70_Auditoria_Seguridad.md). No se certifica ausencia de secretos. |
| P65 / P68 / P69 | VPP consolidado y backup/restauración final pendientes. Confirmar versiones SQL de origen/destino; no inventar ruta, hash ni archivo. |
| P70 / P77 | Mantener P70 In Progress y P77 Todo; no tag ni merge a main. |

### Orden de liberación
1. Conciliar P44, correcciones M3, M4, M5 y cambios de empaquetado conservando contribuciones y reglas de protección. Registrar SHA de candidato; revisar permisos y ejecutar CI.
2. Completar P58 y P60–P64; ejecutar P66/P67 sobre el mismo SHA. Cotejar hashes y probar clon/paquete en equipo independiente.
3. Revisar VPP P65, backup P68 y restauración P69. Incorporar enlace, tamaño, hash y versiones de motor al README. Verificar acceso desde otra cuenta y datos ficticios.
4. Repetir Gitleaks con refs actualizados, revisar binarios/evidencias y contenido del paquete/backup. Resolver cualquier hallazgo antes de etiquetar versión.
5. Verificar README y cuatro entregables; adjuntar evidencias reales a P70 y comunicar al grupo. Solo tras conformidad coordinar merge final/tag y P77.

Esta actualización es documental y no declara ejecutada una nueva prueba SQL, un escaneo completo ni un clon independiente. No modificar la visibilidad del repositorio ni marcar aceptación final.
