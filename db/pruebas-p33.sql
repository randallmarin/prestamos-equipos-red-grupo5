-- P33 | ING-43 | Grupo 5 | CIB02
-- Responsable: Jose Alejandro Velarde Espinal
-- Validacion de restricciones de SQL Server.
-- Ejecutar exclusivamente en la base de datos de pruebas.

USE PrestamosEquiposRed;
GO

SET NOCOUNT ON;
SET XACT_ABORT OFF;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET ARITHABORT ON;
SET NUMERIC_ROUNDABORT OFF;

DECLARE @aprobadas INT = 0;
DECLARE @fallidas INT = 0;

DECLARE @estudiante INT = (
    SELECT id_estudiante FROM dbo.Estudiante
    WHERE codigo_universitario = N'DEMO001'
);

DECLARE @usuario INT = (
    SELECT id_usuario FROM dbo.Usuario
    WHERE nombre_usuario = N'encargado_demo'
);

DECLARE @equipoLibre INT = (
    SELECT id_equipo FROM dbo.Equipo
    WHERE codigo_inventario = N'RT-001'
);

DECLARE @equipoOcupado INT = (
    SELECT id_equipo FROM dbo.Equipo
    WHERE codigo_inventario = N'SW-002'
);

DECLARE @ahora DATETIME2(0) = SYSDATETIME();

IF @estudiante IS NULL OR @usuario IS NULL
   OR @equipoLibre IS NULL OR @equipoOcupado IS NULL
    THROW 50010, N'Faltan los datos de prueba.', 1;

IF NOT EXISTS (
    SELECT 1 FROM dbo.Prestamo
    WHERE id_equipo = @equipoOcupado
    AND fecha_devolucion IS NULL
)
    THROW 50011, N'SW-002 debe tener un prestamo abierto.', 1;

IF EXISTS (
    SELECT 1 FROM dbo.Prestamo
    WHERE id_equipo = @equipoLibre
    AND fecha_devolucion IS NULL
)
    THROW 50012, N'RT-001 no debe tener un prestamo abierto.', 1;

PRINT '========================================';
PRINT 'PRUEBAS P33 - GRUPO 5';
PRINT '========================================';

-- PRUEBA 01: Estudiante duplicado.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Estudiante
        (codigo_universitario, nombres, apellidos)
    VALUES
        (N'DEMO001', N'Prueba', N'Duplicado');

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P01 FALLIDA: se permitio estudiante duplicado.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() IN (2601, 2627)
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P01 OK: estudiante duplicado rechazado.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P01 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- PRUEBA 02: Codigo de equipo duplicado.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Equipo
        (codigo_inventario, tipo, marca, modelo, estado_fisico)
    VALUES
        (N'RT-001', N'ROUTER', N'Prueba',
         N'Prueba', N'OPERATIVO');

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P02 FALLIDA: se permitio equipo duplicado.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() IN (2601, 2627)
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P02 OK: codigo duplicado rechazado.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P02 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- PRUEBA 03: Tipo de equipo invalido.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Equipo
        (codigo_inventario, tipo, marca, modelo, estado_fisico)
    VALUES
        (N'P33-TIPO', N'IMPRESORA', N'Prueba',
         N'Prueba', N'OPERATIVO');

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P03 FALLIDA: se permitio tipo invalido.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() = 547
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P03 OK: tipo invalido rechazado.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P03 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- PRUEBA 04: Estado fisico invalido.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Equipo
        (codigo_inventario, tipo, marca, modelo, estado_fisico)
    VALUES
        (N'P33-ESTADO', N'ROUTER', N'Prueba',
         N'Prueba', N'DESCONOCIDO');

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P04 FALLIDA: se permitio estado invalido.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() = 547
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P04 OK: estado invalido rechazado.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P04 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- PRUEBA 05: Clave foranea inexistente.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Prestamo
        (id_estudiante, id_equipo, id_usuario_prestamo,
         fecha_prestamo, fecha_prevista)
    VALUES
        (-1, @equipoLibre, @usuario,
         @ahora, DATEADD(day, 2, @ahora));

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P05 FALLIDA: se permitio estudiante inexistente.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() = 547
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P05 OK: clave foranea inexistente rechazada.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P05 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- PRUEBA 06: Prestamo abierto duplicado.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Prestamo
        (id_estudiante, id_equipo, id_usuario_prestamo,
         fecha_prestamo, fecha_prevista)
    VALUES
        (@estudiante, @equipoOcupado, @usuario,
         @ahora, DATEADD(day, 2, @ahora));

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P06 FALLIDA: se permitio segundo prestamo abierto.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() = 2601
       AND ERROR_MESSAGE() LIKE N'%UX_Prestamo_EquipoAbierto%'
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P06 OK: prestamo abierto duplicado rechazado.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P06 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- PRUEBA 07: Fecha prevista anterior al prestamo.

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT dbo.Prestamo
        (id_estudiante, id_equipo, id_usuario_prestamo,
         fecha_prestamo, fecha_prevista)
    VALUES
        (@estudiante, @equipoLibre, @usuario,
         @ahora, DATEADD(day, -1, @ahora));

    ROLLBACK TRANSACTION;
    SET @fallidas += 1;
    PRINT 'P07 FALLIDA: se permitio fecha invalida.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;

    IF ERROR_NUMBER() = 547
       AND ERROR_MESSAGE() LIKE N'%CK_Prestamo_Fechas%'
    BEGIN
        SET @aprobadas += 1;
        PRINT 'P07 OK: fecha invalida rechazada.';
    END
    ELSE
    BEGIN
        SET @fallidas += 1;
        PRINT 'P07 ERROR INESPERADO: ' + ERROR_MESSAGE();
    END;
END CATCH;

-- Resumen final.

PRINT '========================================';
PRINT 'RESULTADOS FINALES';
PRINT '========================================';

SELECT
    @aprobadas AS PruebasAprobadas,
    @fallidas AS PruebasFallidas,
    7 AS TotalPruebas;

-- Comprobar conservacion de datos.

SELECT
    (SELECT COUNT(*) FROM dbo.Usuario) AS Usuarios,
    (SELECT COUNT(*) FROM dbo.Estudiante) AS Estudiantes,
    (SELECT COUNT(*) FROM dbo.Equipo) AS Equipos,
    (SELECT COUNT(*) FROM dbo.Prestamo) AS Prestamos,
    (SELECT COUNT(*) FROM dbo.vw_DisponibilidadEquipos
     WHERE disponible = 1) AS Disponibles;

IF @fallidas > 0 OR @aprobadas <> 7
    THROW 50013, N'Existen pruebas fallidas.', 1;

PRINT 'VALIDACION P33 SATISFACTORIA: 7 DE 7.';
GO