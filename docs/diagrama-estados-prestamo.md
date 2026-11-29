# P29 — Diagrama de estados y tabla de transiciones de un préstamo

**Proyecto:** Sistema de Gestión y Control de Préstamos de Equipos de Red de Laboratorio  
**Módulo / Tarea:** G5-06 — P29 (Dependencias: P03, P04, P08)

## 1. Diferenciación entre estado persistido y situación calculada

Conforme a `docs/reglas-negocio.md` (P04), el sistema no almacena una columna separada para el vencimiento:

| Nivel | Estado / Situación | Condición en BD (`Prestamo`) | Naturaleza |
|---|---|---|---|
| **Persistido** | `ABIERTO` | `fecha_devolucion IS NULL` | Almacenado (registro activo en curso) |
| **Persistido** | `DEVUELTO` | `fecha_devolucion IS NOT NULL` | Almacenado (préstamo cerrado en historial) |
| **Calculado** | `ACTIVO` | `fecha_devolucion IS NULL` y `fecha_prevista >= ahora` | Derivado en consulta |
| **Calculado** | `VENCIDO` | `fecha_devolucion IS NULL` y `fecha_prevista < ahora` | Derivado en consulta (sin modificar BD) |

## 2. Tabla de transiciones válidas

| Estado origen | Evento / Operación | Condición de guarda (Reglas P04) | Estado destino | Efecto en BD |
|---|---|---|---|---|
| *(Inicial)* | `registrarPrestamo` (OP-04) | Usuario autorizado; estudiante y equipo existen (RN-02); equipo activo, operativo y sin préstamo abierto (RN-03, RN-06); `fecha_prevista >= fecha_prestamo` (RN-04). | `ABIERTO` (`ACTIVO`) | Inserta fila en `Prestamo` con `fecha_devolucion = NULL`. |
| `ABIERTO` (`ACTIVO`) | `when(ahora > fecha_prevista)` | `fecha_devolucion IS NULL` y la fecha/hora actual supera `fecha_prevista`. | `ABIERTO` (`VENCIDO`) | Ninguno (cálculo dinámico en consulta). |
| `ABIERTO` (`ACTIVO`) | `cerrarPrestamo` (OP-05) | Préstamo abierto; usuario autorizado; `fecha_devolucion >= fecha_prestamo`; `condicion_retorno` válida (`OPERATIVO`, `DANADO`, `MANTENIMIENTO`). | `DEVUELTO` | Actualiza `fecha_devolucion`, `condicion_retorno`, `observaciones_retorno`, `id_usuario_devolucion` y `Equipo.estado_fisico`. |
| `ABIERTO` (`VENCIDO`) | `cerrarPrestamo` (OP-05) | Mismas precondiciones de cierre (OP-05); un préstamo vencido sigue abierto hasta su devolución real. | `DEVUELTO` | Igual al cierre desde `ACTIVO`; conserva el registro en historial (RN-07). |

## 3. Transiciones inválidas (bloqueadas por contrato)

| Estado origen | Intento / Evento inválido | Motivo de rechazo | Regla asociada |
|---|---|---|---|
| *(Inicial)* | `registrarPrestamo` con `fecha_prevista < fecha_prestamo` | Fechas incoherentes. | RN-04 |
| `ABIERTO` (`ACTIVO` o `VENCIDO`) | Nuevo `registrarPrestamo` sobre el mismo equipo | Un equipo no puede tener más de un préstamo abierto simultáneo. | RN-03, RN-06 |
| `DEVUELTO` | `cerrarPrestamo` (segundo cierre) | Un préstamo solo puede cerrarse una vez; se preserva la devolución original. | RN-05 |
| `DEVUELTO` | Reabrir préstamo (`ABIERTO`) o eliminar registro | El estado `DEVUELTO` es terminal; el historial debe conservarse. | RN-07 |
| `ABIERTO` (`VENCIDO`) | Volver a `ACTIVO` sin cerrar | La fecha prevista vencida no se revierte; solo se cierra con `cerrarPrestamo`. | P04 / OP-05 |

## 4. Archivos del entregable

- **Editable Visual Paradigm:** `docs/diagrama-estados-prestamo.vpp`
- **Exportación visual:** `docs/diagrama-estados-prestamo.png`