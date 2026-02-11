@echo off
REM Script para publicar Metals-API Java Client en JitPack (Windows)
REM Uso: publish-to-jitpack.bat [versión]

setlocal enabledelayedexpansion

set VERSION=%1
if "%VERSION%"=="" set VERSION=0.1.0
set REPO_NAME=metals-api-java-client

echo 🚀 Publicando Metals-API Java Client v%VERSION% a JitPack
echo.

REM Verificar que estamos en un repositorio Git
if not exist ".git" (
    echo ❌ Error: No se encontró un repositorio Git.
    echo    Ejecuta: git init
    exit /b 1
)

REM Verificar que pom.xml existe
if not exist "pom.xml" (
    echo ❌ Error: No se encontró pom.xml
    exit /b 1
)

REM Verificar si el tag ya existe
git rev-parse "v%VERSION%" >nul 2>&1
if %errorlevel% equ 0 (
    echo ⚠️  El tag v%VERSION% ya existe.
    set /p DELETE_TAG="¿Eliminar y recrear el tag? (y/n): "
    if /i "!DELETE_TAG!"=="y" (
        git tag -d "v%VERSION%" 2>nul
        git push origin ":refs/tags/v%VERSION%" 2>nul
    ) else (
        echo ❌ Abortado.
        exit /b 1
    )
)

REM Verificar cambios sin commitear
git diff --quiet
if %errorlevel% neq 0 (
    echo 📝 Hay cambios sin commitear.
    set /p COMMIT_CHANGES="¿Hacer commit de los cambios? (y/n): "
    if /i "!COMMIT_CHANGES!"=="y" (
        git add .
        git commit -m "Release v%VERSION%"
    )
)

REM Crear tag
echo 🏷️  Creando tag v%VERSION%...
git tag "v%VERSION%"

REM Push del código
echo 📤 Subiendo código a GitHub...
git push

REM Push del tag
echo 📤 Subiendo tag v%VERSION%...
git push origin "v%VERSION%"

echo.
echo ✅ ¡Listo! El tag v%VERSION% ha sido creado y subido.
echo.
echo 📋 Próximos pasos:
echo    1. Ve a https://jitpack.io
echo    2. Pega la URL de tu repositorio
echo    3. Haz clic en 'Look up'
echo    4. Espera a que JitPack construya el proyecto
echo.
echo 📦 Para usar la dependencia:
echo    Gradle: implementation 'com.github.TU-USUARIO:%REPO_NAME%:%VERSION%'
echo    Maven:  ^<groupId^>com.github.TU-USUARIO^</groupId^>
echo           ^<artifactId^>%REPO_NAME%^</artifactId^>
echo           ^<version^>%VERSION%^</version^>
echo.
echo ⚠️  Reemplaza 'TU-USUARIO' con tu usuario/organización de GitHub

endlocal
