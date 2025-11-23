@echo off
REM Script para cargar datos de prueba para ana.torres@pontificia.edu
REM Ejecutar este archivo .bat para cargar los datos automáticamente

echo ========================================
echo Cargando datos de prueba para Ana Torres
echo ========================================
echo.

REM Buscar psql en ubicaciones comunes
SET PSQL_PATH=

REM PostgreSQL 16
IF EXIST "C:\Program Files\PostgreSQL\16\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\16\bin\psql.exe
)

REM PostgreSQL 15
IF EXIST "C:\Program Files\PostgreSQL\15\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\15\bin\psql.exe
)

REM PostgreSQL 14
IF EXIST "C:\Program Files\PostgreSQL\14\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\14\bin\psql.exe
)

REM PostgreSQL 13
IF EXIST "C:\Program Files\PostgreSQL\13\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\13\bin\psql.exe
)

REM Si no se encuentra psql, intentar desde PATH
IF "%PSQL_PATH%"=="" (
    WHERE psql >nul 2>&1
    IF %ERRORLEVEL% EQU 0 (
        SET PSQL_PATH=psql
    )
)

IF "%PSQL_PATH%"=="" (
    echo ERROR: No se encontro psql.exe
    echo Por favor, instale PostgreSQL o agregue psql al PATH
    echo.
    echo Alternativa: Ejecute el script manualmente en pgAdmin:
    echo 1. Abra pgAdmin
    echo 2. Conectese a la base de datos escuela_pontificia
    echo 3. Click derecho en la base de datos -^> Query Tool
    echo 4. Abra el archivo: DATOS_PRUEBA_ANA_TORRES.sql
    echo 5. Ejecute el script (F5)
    pause
    exit /b 1
)

echo Usando psql: %PSQL_PATH%
echo.

REM Solicitar contraseña
echo Ejecutando script SQL...
echo Ingrese la contraseña cuando se solicite (por defecto: root)
echo.

"%PSQL_PATH%" -U postgres -d escuela_pontificia -f "%~dp0DATOS_PRUEBA_ANA_TORRES.sql"

IF %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo Datos cargados exitosamente!
    echo ========================================
    echo.
    echo Ana Torres puede iniciar sesion con:
    echo Email: ana.torres@pontificia.edu
    echo Contrasena: (la misma configurada en el sistema)
    echo.
) ELSE (
    echo.
    echo ========================================
    echo Error al cargar los datos
    echo ========================================
    echo.
    echo Verifique:
    echo - PostgreSQL esta ejecutandose
    echo - La base de datos escuela_pontificia existe
    echo - Las credenciales son correctas
    echo.
)

pause






