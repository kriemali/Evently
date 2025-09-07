#!/bin/bash

# Script de inicio para Render
# Encuentra automáticamente el JAR correcto y lo ejecuta

echo "🚀 Iniciando aplicación Evently..."

# Buscar el JAR principal
JAR_FILE=$(find target -name "*.jar" -not -name "*test*" | head -1)

if [ -z "$JAR_FILE" ]; then
    echo "❌ Error: No se encontró el archivo JAR principal"
    echo "📁 Contenido del directorio target:"
    ls -la target/ || echo "El directorio target no existe"
    exit 1
fi

echo "✅ JAR encontrado: $JAR_FILE"

# Verificar que el archivo existe y es ejecutable
if [ ! -f "$JAR_FILE" ]; then
    echo "❌ Error: El archivo JAR no existe: $JAR_FILE"
    exit 1
fi

echo "📦 Tamaño del JAR: $(du -h "$JAR_FILE" | cut -f1)"

# Verificar que las variables de entorno estén configuradas
if [ -z "$DATABASE_URL" ] || [ -z "$SPRING_DATASOURCE_USERNAME" ] || [ -z "$SPRING_DATASOURCE_PASSWORD" ]; then
    echo "❌ Error: Variables de entorno de base de datos no configuradas"
    echo "💡 La aplicación requiere conexión a base de datos para funcionar"
    echo "🔍 Variables encontradas:"
    echo "   - DATABASE_URL: ${DATABASE_URL:-'NO CONFIGURADA'}"
    echo "   - SPRING_DATASOURCE_USERNAME: ${SPRING_DATASOURCE_USERNAME:-'NO CONFIGURADA'}"
    echo "   - SPRING_DATASOURCE_PASSWORD: ${SPRING_DATASOURCE_PASSWORD:-'NO CONFIGURADA'}"
    exit 1
fi

echo "✅ Variables de entorno de base de datos configuradas"
export SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE:-production}

# Mostrar configuración de base de datos (sin mostrar contraseña)
echo "🔧 Configuración de base de datos:"
echo "   - URL: ${DATABASE_URL}"
echo "   - Usuario: ${SPRING_DATASOURCE_USERNAME}"
echo "   - Perfil: $SPRING_PROFILES_ACTIVE"

# Ejecutar la aplicación
echo "🎯 Ejecutando: java -jar $JAR_FILE"
exec java -jar "$JAR_FILE"
