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

# Configurar variables de entorno para producción
export SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE:-production}

# Mostrar configuración de base de datos (sin mostrar contraseña)
echo "🔧 Configuración de base de datos:"
echo "   - URL: ${DATABASE_URL:-'No configurada'}"
echo "   - Usuario: ${SPRING_DATASOURCE_USERNAME:-'No configurado'}"
echo "   - Perfil: $SPRING_PROFILES_ACTIVE"

# Ejecutar la aplicación
echo "🎯 Ejecutando: java -jar $JAR_FILE"
exec java -jar "$JAR_FILE"
