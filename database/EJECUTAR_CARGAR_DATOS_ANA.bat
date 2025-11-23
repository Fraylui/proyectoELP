@echo off
chcp 65001 >nul
echo ============================================
echo Cargando datos para ana.torres@pontificia.edu
echo ============================================
echo.

REM Buscar psql en ubicaciones comunes
SET PSQL_PATH=

IF EXIST "C:\Program Files\PostgreSQL\16\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\16\bin\psql.exe
) ELSE IF EXIST "C:\Program Files\PostgreSQL\15\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\15\bin\psql.exe
) ELSE IF EXIST "C:\Program Files\PostgreSQL\14\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\14\bin\psql.exe
) ELSE IF EXIST "C:\Program Files\PostgreSQL\13\bin\psql.exe" (
    SET PSQL_PATH=C:\Program Files\PostgreSQL\13\bin\psql.exe
)

IF "%PSQL_PATH%"=="" (
    WHERE psql >nul 2>&1
    IF %ERRORLEVEL% EQU 0 (
        SET PSQL_PATH=psql
    )
)

IF "%PSQL_PATH%"=="" (
    echo ERROR: No se encontró psql.exe
    echo Por favor, instale PostgreSQL o agregue psql al PATH
    echo.
    echo Alternativa: Ejecute el script manualmente en pgAdmin:
    echo 1. Abra pgAdmin
    echo 2. Conéctese a la base de datos escuela_pontificia
    echo 3. Click derecho en la base de datos -^> Query Tool
    echo 4. Abra el archivo: DATOS_PRUEBA_ANA_TORRES.sql
    echo 5. Ejecute el script (F5)
    pause
    exit /b 1
)

echo Usando: %PSQL_PATH%
echo Base de datos: escuela_pontificia
echo Usuario: postgres
echo.
echo Ejecutando script SQL...
echo Ingrese la contraseña cuando se solicite (por defecto: root)
echo.

SET PGPASSWORD=root
"%PSQL_PATH%" -U postgres -d escuela_pontificia -f "%~dp0DATOS_PRUEBA_ANA_TORRES.sql"

IF %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo ✓ Datos cargados exitosamente!
    echo ============================================
    echo.
    echo Ana Torres puede iniciar sesión con:
    echo   Email: ana.torres@pontificia.edu
    echo   Contraseña: 123456 (o la configurada en el sistema)
    echo.
    echo Datos cargados:
    echo   - Periodo: 2025-I
    echo   - Cursos: POO, BD, IS, PW
    echo   - Horarios: 8 horarios configurados
    echo.
) ELSE (
    echo.
    echo ============================================
    echo ✗ Error al cargar los datos
    echo ============================================
    echo.
    echo Verifique:
    echo   - PostgreSQL está ejecutándose
    echo   - La base de datos escuela_pontificia existe
    echo   - Las credenciales son correctas
    echo   - El servidor está accesible
    echo.
)

pause






