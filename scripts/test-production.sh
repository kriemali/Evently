#!/bin/bash

# Script para probar la configuración de producción
echo "🧪 Probando configuración de producción..."

# Configurar variables de entorno
export DATABASE_URL="jdbc:postgresql://dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com:5432/evently_db"
export SPRING_DATASOURCE_USERNAME="evently_db_user"
export SPRING_DATASOURCE_PASSWORD="as7quOiUddX69LqVOOXPkXNNcYzDEAG2"
export SPRING_PROFILES_ACTIVE="production"

echo "🔧 Variables de entorno configuradas:"
echo "   - DATABASE_URL: $DATABASE_URL"
echo "   - SPRING_DATASOURCE_USERNAME: $SPRING_DATASOURCE_USERNAME"
echo "   - SPRING_DATASOURCE_PASSWORD: [OCULTA]"
echo "   - SPRING_PROFILES_ACTIVE: $SPRING_PROFILES_ACTIVE"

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

# Probar el script de inicio
echo "🚀 Probando script de inicio..."
./start.sh
