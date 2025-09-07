#!/bin/bash

# Script para probar la conexión a la base de datos
echo "🗄️ Probando conexión a la base de datos..."

# Verificar variables de entorno
echo "🔍 Variables de entorno:"
echo "   - DATABASE_URL: ${DATABASE_URL:-'No configurada'}"
echo "   - SPRING_DATASOURCE_USERNAME: ${SPRING_DATASOURCE_USERNAME:-'No configurado'}"
echo "   - SPRING_DATASOURCE_PASSWORD: ${SPRING_DATASOURCE_PASSWORD:-'No configurado'}"
echo "   - SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-'No configurado'}"

# Verificar que estamos en el directorio correcto
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: No se encontró pom.xml. Asegúrate de estar en el directorio raíz del proyecto."
    exit 1
fi

# Compilar la aplicación
echo "🔨 Compilando aplicación..."
./mvnw clean compile -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Error: La compilación falló."
    exit 1
fi

# Probar la conexión con un perfil de test
echo "🧪 Probando conexión con perfil de test..."
export SPRING_PROFILES_ACTIVE=test
export DATABASE_URL=${DATABASE_URL:-"jdbc:postgresql://localhost:5432/test"}
export SPRING_DATASOURCE_USERNAME=${SPRING_DATASOURCE_USERNAME:-"test"}
export SPRING_DATASOURCE_PASSWORD=${SPRING_DATASOURCE_PASSWORD:-"test"}

# Ejecutar la aplicación en modo test (solo para verificar la conexión)
timeout 30s ./mvnw spring-boot:run -Dspring-boot.run.profiles=test > /dev/null 2>&1 &
APP_PID=$!

sleep 10

if kill -0 $APP_PID 2>/dev/null; then
    echo "✅ La aplicación se inició correctamente"
    kill $APP_PID 2>/dev/null
else
    echo "❌ La aplicación no pudo iniciarse"
    echo "💡 Verifica que:"
    echo "   1. La base de datos esté disponible"
    echo "   2. Las credenciales sean correctas"
    echo "   3. La URL de conexión sea válida"
fi

echo "🎉 Prueba de conexión completada"
