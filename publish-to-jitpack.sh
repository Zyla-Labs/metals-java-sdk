#!/bin/bash

# Script para publicar Metals-API Java Client en JitPack
# Uso: ./publish-to-jitpack.sh [versión]

VERSION=${1:-"0.1.0"}
REPO_NAME="metals-api-java-client"

echo "🚀 Publicando Metals-API Java Client v${VERSION} a JitPack"
echo ""

# Verificar que estamos en un repositorio Git
if [ ! -d ".git" ]; then
    echo "❌ Error: No se encontró un repositorio Git."
    echo "   Ejecuta: git init"
    exit 1
fi

# Verificar que pom.xml existe
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: No se encontró pom.xml"
    exit 1
fi

# Verificar que la versión en pom.xml coincide
POM_VERSION=$(grep -m 1 "<version>" pom.xml | sed 's/.*<version>\(.*\)<\/version>.*/\1/' | tr -d ' ')
if [ "$POM_VERSION" != "$VERSION" ]; then
    echo "⚠️  Advertencia: La versión en pom.xml ($POM_VERSION) no coincide con la versión del tag ($VERSION)"
    read -p "¿Continuar de todos modos? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# Verificar que hay cambios para commitear
if [ -n "$(git status --porcelain)" ]; then
    echo "📝 Hay cambios sin commitear. ¿Deseas hacer commit?"
    read -p "¿Hacer commit de los cambios? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        git add .
        git commit -m "Release v${VERSION}"
    fi
fi

# Verificar si el tag ya existe
if git rev-parse "v${VERSION}" >/dev/null 2>&1 || git rev-parse "${VERSION}" >/dev/null 2>&1; then
    echo "⚠️  El tag ${VERSION} ya existe."
    read -p "¿Eliminar y recrear el tag? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        git tag -d "v${VERSION}" 2>/dev/null
        git tag -d "${VERSION}" 2>/dev/null
        git push origin ":refs/tags/v${VERSION}" 2>/dev/null
        git push origin ":refs/tags/${VERSION}" 2>/dev/null
    else
        echo "❌ Abortado."
        exit 1
    fi
fi

# Crear tag
echo "🏷️  Creando tag v${VERSION}..."
git tag "v${VERSION}"

# Push del código (si hay cambios)
echo "📤 Subiendo código a GitHub..."
git push

# Push del tag
echo "📤 Subiendo tag v${VERSION}..."
git push origin "v${VERSION}"

echo ""
echo "✅ ¡Listo! El tag v${VERSION} ha sido creado y subido."
echo ""
echo "📋 Próximos pasos:"
echo "   1. Ve a https://jitpack.io"
echo "   2. Pega la URL de tu repositorio"
echo "   3. Haz clic en 'Look up'"
echo "   4. Espera a que JitPack construya el proyecto"
echo ""
echo "📦 Para usar la dependencia:"
echo "   Gradle: implementation 'com.github.TU-USUARIO:${REPO_NAME}:${VERSION}'"
echo "   Maven:  <groupId>com.github.TU-USUARIO</groupId>"
echo "          <artifactId>${REPO_NAME}</artifactId>"
echo "          <version>${VERSION}</version>"
echo ""
echo "⚠️  Reemplaza 'TU-USUARIO' con tu usuario/organización de GitHub"
