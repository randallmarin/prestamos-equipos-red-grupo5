# P66 / ING-76 — Empaquetado preliminar M1

Grupo 5 · 06/12/2026 · Rama feature/usuarios · Versión Maven 1.0-SNAPSHOT.

## Alcance
Primera distribución de M1, no versión final de cinco módulos. El perfil Maven p66 genera un JAR con Main-Class Launcher y Class-Path relativo a lib/. JavaFX 21.0.6 y JDBC SQL Server 13.6.2.jre11 se copian como dependencias de ejecución; Maven resuelve las bibliotecas nativas de JavaFX para la plataforma de compilación. Generar en Windows de arquitectura compatible con el equipo de destino. No es un JAR autónomo sin Java ni un instalador. No reemplaza la ejecución javafx:run ni modifica el código de módulos.

## Construcción en Windows
Requisitos: JDK 21, Maven Wrapper del repo, acceso a dependencias Maven en la primera compilación y una base demo del esquema P33 con configuración JDBC local. Desde la raíz del proyecto:

```powershell
java -version
.\mvnw.cmd -Pp66 -DskipTests clean package
Get-Item target/prestamos-equipos-red-grupo5-1.0-SNAPSHOT.jar
Get-ChildItem target/lib -Filter *.jar
java -jar target/prestamos-equipos-red-grupo5-1.0-SNAPSHOT.jar
```

El comando de empaquetado omite la ejecución de tests para aislar esta comprobación; los resultados de pruebas se registran en P53 y no se deducen del BUILD SUCCESS. La primera compilación puede descargar plugins y dependencias.

## Distribución fuera del IDE
Conservar juntos el JAR y su carpeta lib. Para probar desde una carpeta independiente, copiar solo el JAR y lib desde target a una nueva carpeta de prueba. Crear allí db/ y configurar manualmente db/conexion.properties en cada equipo autorizado. No copiar el archivo privado desde el repositorio ni incluir contraseñas en el paquete. ConexionBD busca db/conexion.properties en el directorio de trabajo. Ejecutar desde la raíz de esa distribución:

```powershell
java -jar prestamos-equipos-red-grupo5-1.0-SNAPSHOT.jar
```

La base de datos debe estar instalada o accesible por JDBC con el esquema y las cuentas demo de P33. El JAR por sí solo no contiene SQL Server. Se conserva el archivo de configuración fuera del JAR y de lib. No distribuir target completo.

## Validación
- [ ] BUILD SUCCESS con perfil p66 y JAR generado.
- [ ] Verificar manifiesto Main-Class y Class-Path, y bibliotecas de ejecución en lib/.
- [ ] Abrir login ejecutando java -jar desde terminal, sin arrancar mediante IntelliJ.
- [ ] Comprobar login y consulta M1 usando la configuración local de SQL Server.
- [ ] Registrar capturas, commit, versión de Java y resultado real.
- [ ] Preparar distribución sin credenciales, probar en un segundo equipo con JDK 21 y SQL accesible.
- [ ] Repetir con los cinco módulos integrados y correcciones P60–P64; verificar P67.

Estado inicial: perfil y procedimiento preparados. Construcción y arranque pendientes de ejecución local. No se declara cumplida P66 ni se publica un binario sin probar. Los archivos target están ignorados; se decidirá la publicación de la distribución final tras revisión de P70.
