#!/bin/bash

# Script simple para probar la aplicación
echo "🧪 Probando aplicación Evently..."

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

# Ejecutar la aplicación
echo "🚀 Ejecutando aplicación..."
echo "📋 Configuración:"
echo "   - Base de datos: PostgreSQL (Render)"
echo "   - URL: jdbc:postgresql://dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com:5432/evently_db"
echo "   - Usuario: evently_db_user"
echo "   - Sin perfiles: Configuración directa"

java -jar target/Evently-0.0.1-SNAPSHOT.jar