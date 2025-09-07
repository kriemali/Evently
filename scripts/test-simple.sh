#!/bin/bash

# Script simple para probar la aplicación con configuración directa
echo "🧪 Probando aplicación con configuración directa..."

# Verificar que estamos en el directorio correcto
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: No se encontró pom.xml. Asegúrate de estar en el directorio raíz del proyecto."
    exit 1
fi

# Compilar la aplicación
echo "🔨 Compilando aplicación..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Error: La compilación falló."
    exit 1
fi

echo "✅ Compilación exitosa"

# Ejecutar con perfil de producción
echo "🚀 Ejecutando aplicación con perfil de producción..."
echo "📋 Configuración:"
echo "   - Perfil: production"
echo "   - Base de datos: PostgreSQL (Render)"
echo "   - URL: jdbc:postgresql://dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com:5432/evently_db"

java -jar target/Evently-0.0.1-SNAPSHOT.jar --spring.profiles.active=production
