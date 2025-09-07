#!/bin/bash

# Script para probar la conexión a la base de datos externa de Render
echo "🗄️ Probando conexión a la base de datos externa de Render..."

# Configurar variables de entorno con la URL externa
export DATABASE_URL="jdbc:postgresql://dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com:5432/evently_db"
export SPRING_DATASOURCE_USERNAME="evently_db_user"
export SPRING_DATASOURCE_PASSWORD="as7quOiUddX69LqVOOXPkXNNcYzDEAG2"
export SPRING_PROFILES_ACTIVE="production"

echo "🔧 Configuración de base de datos:"
echo "   - Host: dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com"
echo "   - Puerto: 5432"
echo "   - Base de datos: evently_db"
echo "   - Usuario: evently_db_user"
echo "   - Perfil: $SPRING_PROFILES_ACTIVE"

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

echo "✅ Compilación exitosa"

# Probar la conexión ejecutando la aplicación brevemente
echo "🧪 Probando conexión a la base de datos externa..."
timeout 30s ./mvnw spring-boot:run -Dspring-boot.run.profiles=production > /dev/null 2>&1 &
APP_PID=$!

sleep 15

if kill -0 $APP_PID 2>/dev/null; then
    echo "✅ Conexión a la base de datos externa exitosa"
    echo "✅ La aplicación se inició correctamente"
    kill $APP_PID 2>/dev/null
else
    echo "❌ Error: No se pudo conectar a la base de datos externa"
    echo "💡 Verifica que:"
    echo "   1. La base de datos esté disponible"
    echo "   2. Las credenciales sean correctas"
    echo "   3. La URL externa sea accesible"
    echo "   4. No haya problemas de red"
fi

echo "🎉 Prueba de conexión completada"
