#!/bin/bash

# Script de despliegue para Evently
# Este script automatiza el proceso de despliegue en Render

echo "🚀 Iniciando proceso de despliegue de Evently (Java 21)..."

# Verificar que estamos en el directorio correcto
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: No se encontró pom.xml. Asegúrate de estar en el directorio raíz del proyecto."
    exit 1
fi

# Verificar que Java está instalado
if ! command -v java &> /dev/null; then
    echo "❌ Error: Java no está instalado o no está en el PATH."
    exit 1
fi

# Verificar que Maven está instalado
if ! command -v mvn &> /dev/null; then
    echo "❌ Error: Maven no está instalado o no está en el PATH."
    exit 1
fi

echo "✅ Verificaciones previas completadas"

# Limpiar y compilar el proyecto
echo "🔨 Compilando el proyecto..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Error: La compilación falló."
    exit 1
fi

echo "✅ Compilación exitosa"

# Verificar que el JAR se generó correctamente
if [ ! -f "target/main-0.0.1-SNAPSHOT.jar" ]; then
    echo "❌ Error: No se generó el archivo JAR."
    exit 1
fi

echo "✅ Archivo JAR generado correctamente"

# Mostrar información del despliegue
echo ""
echo "📋 Información del despliegue:"
echo "   - Archivo JAR: target/main-0.0.1-SNAPSHOT.jar"
echo "   - Puerto: 8080"
echo "   - Perfil: production"
echo ""

# Instrucciones para GitLab
echo "📝 Pasos para subir a GitLab:"
echo "   1. git add ."
echo "   2. git commit -m 'Preparar aplicación para despliegue'"
echo "   3. git push origin main"
echo ""

# Instrucciones para Render
echo "📝 Pasos para desplegar en Render:"
echo "   1. Conecta tu repositorio de GitLab a Render"
echo "   2. Render detectará automáticamente el archivo render.yaml"
echo "   3. La base de datos se configurará automáticamente"
echo "   4. La aplicación se desplegará automáticamente"
echo ""

echo "🎉 ¡Preparación para despliegue completada!"
