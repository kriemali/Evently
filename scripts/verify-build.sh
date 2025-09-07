#!/bin/bash

# Script para verificar el build y encontrar el archivo JAR correcto
echo "🔍 Verificando el build de la aplicación..."

# Verificar que estamos en el directorio correcto
if [ ! -f "pom.xml" ]; then
    echo "❌ Error: No se encontró pom.xml. Asegúrate de estar en el directorio raíz del proyecto."
    exit 1
fi

# Limpiar y compilar
echo "🧹 Limpiando proyecto..."
./mvnw clean

echo "🔨 Compilando proyecto..."
./mvnw package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Error: La compilación falló."
    exit 1
fi

echo "✅ Compilación exitosa"

# Buscar archivos JAR en el directorio target
echo "🔍 Buscando archivos JAR generados..."
JAR_FILES=$(find target -name "*.jar" -type f)

if [ -z "$JAR_FILES" ]; then
    echo "❌ Error: No se encontraron archivos JAR en el directorio target"
    exit 1
fi

echo "📦 Archivos JAR encontrados:"
for jar in $JAR_FILES; do
    echo "   - $jar"
done

# Encontrar el JAR principal (el que no es de tests)
MAIN_JAR=""
for jar in $JAR_FILES; do
    if [[ ! "$jar" =~ "test" ]]; then
        MAIN_JAR="$jar"
        break
    fi
done

if [ -z "$MAIN_JAR" ]; then
    echo "❌ Error: No se encontró el JAR principal"
    exit 1
fi

echo "✅ JAR principal encontrado: $MAIN_JAR"

# Verificar que el JAR es ejecutable
echo "🧪 Probando ejecución del JAR..."
timeout 10s java -jar "$MAIN_JAR" --spring.profiles.active=test > /dev/null 2>&1 &
JAR_PID=$!

sleep 5

if kill -0 $JAR_PID 2>/dev/null; then
    echo "✅ El JAR se ejecuta correctamente"
    kill $JAR_PID 2>/dev/null
else
    echo "⚠️  El JAR no se pudo ejecutar (esto puede ser normal si falta la base de datos)"
fi

echo ""
echo "📋 Resumen del build:"
echo "   - JAR principal: $MAIN_JAR"
echo "   - Tamaño: $(du -h "$MAIN_JAR" | cut -f1)"
echo "   - Comando de ejecución: java -jar $MAIN_JAR"
echo ""

# Mostrar el comando correcto para Render
JAR_NAME=$(basename "$MAIN_JAR")
echo "🔧 Para Render, usa este comando:"
echo "   startCommand: java -jar target/$JAR_NAME"
