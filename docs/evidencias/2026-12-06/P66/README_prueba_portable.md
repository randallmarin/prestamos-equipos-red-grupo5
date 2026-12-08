# P66 — Validación portable local (06/12/2026)

Versión del código: 9e5fd22db2f749cac97b52359a97ca229f99c029. Windows, Java 21, JavaFX y SQL Server. Se generó el JAR con el perfil p66 y se probó en una carpeta independiente. El error inicial de PATH se corrigió en Ejecutar.bat. La advertencia de JavaFX por carga desde classpath persistió, sin impedir el arranque, la autenticación ni la consulta de estudiantes.

- [08_error_java_no_reconocido.png](08_error_java_no_reconocido.png): Error inicial al abrir Ejecutar.bat: Java no estaba disponible en PATH de Windows.
- [09_correccion_ejecutar_bat.png](09_correccion_ejecutar_bat.png): Corrección del BAT: búsqueda en JAVA_HOME, JDK local y PATH.
- [10_arranque_bat_correcto.png](10_arranque_bat_correcto.png): Arranque por doble clic tras la corrección, sin configuración JDBC.
- [11_arranque_copia_prueba_local.png](11_arranque_copia_prueba_local.png): Arranque de la copia independiente de prueba con configuración JDBC local.
- [12_login_portable_correcto.png](12_login_portable_correcto.png): Acceso al menú principal desde la copia local.
- [13_consulta_sql_portable.png](13_consulta_sql_portable.png): Carga correcta de los cuatro estudiantes ficticios desde la copia local.

La copia PruebaLocal contiene configuración JDBC privada y no se distribuye. Las capturas no muestran el contenido de conexion.properties. Pendiente: prueba en otro equipo, validación de distribución limpia y empaquetado final de los cinco módulos integrados.
