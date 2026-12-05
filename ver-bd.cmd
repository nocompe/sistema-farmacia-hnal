@echo off
rem Abre la consola web de H2 para ver la base de datos local (data\farmacia_hnal.mv.db).
rem Funciona con la aplicacion corriendo o detenida. Ejecutar la app al menos una vez antes.
setlocal
set H2_JAR=
for /r "%USERPROFILE%\.m2\repository\com\h2database\h2" %%f in (h2-*.jar) do set H2_JAR=%%f
if "%H2_JAR%"=="" (
  echo No se encontro el driver de H2. Ejecute primero: mvnw.cmd spring-boot:run
  exit /b 1
)
if not exist "%~dp0data\farmacia_hnal.mv.db" (
  echo Aun no existe la base. Ejecute primero: mvnw.cmd spring-boot:run
  exit /b 1
)

rem Conexion guardada para que la consola abra con los datos ya cargados
set RUTA=%~dp0
set RUTA=%RUTA:\=/%
set URL=jdbc:h2:file:%RUTA%data/farmacia_hnal;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE;IFEXISTS=TRUE
set CONF=%TEMP%\h2-farmacia-hnal
if not exist "%CONF%" mkdir "%CONF%"
> "%CONF%\.h2.server.properties" (
  echo webPort=8082
  echo webAllowOthers=false
  echo webSSL=false
  echo 0=Farmacia HNAL^|org.h2.Driver^|%URL%^|sa
)

echo.
echo  Consola de la base de datos: http://localhost:8082
echo  JDBC URL : %URL%
echo  Usuario  : sa
echo  Clave    : (vacia)
echo.
echo  En el navegador pulse "Connect". Ctrl+C aqui para cerrar la consola.
java -cp "%H2_JAR%" org.h2.tools.Server -web -webPort 8082 -browser -properties "%CONF%"
