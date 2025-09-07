#!/bin/bash

# Script para verificar la configuración de la base de datos de Render
echo "🗄️ Verificando configuración de base de datos de Render..."

# Verificar que estamos en el directorio correcto
if [ ! -f "render.yaml" ]; then
    echo "❌ Error: No se encontró render.yaml. Asegúrate de estar en el directorio raíz del proyecto."
    exit 1
fi

echo "✅ Archivo render.yaml encontrado"

# Verificar configuración de la base de datos en render.yaml
echo "🔍 Verificando configuración de base de datos..."

# Verificar que existe la sección de base de datos
if grep -q "databases:" render.yaml; then
    echo "✅ Sección de base de datos encontrada"
else
    echo "❌ Error: No se encontró la sección de base de datos en render.yaml"
    exit 1
fi

# Verificar nombre de la base de datos
DB_NAME=$(grep -A 5 "databases:" render.yaml | grep "name:" | awk '{print $2}')
if [ "$DB_NAME" = "evently-db" ]; then
    echo "✅ Nombre de base de datos correcto: $DB_NAME"
else
    echo "❌ Error: Nombre de base de datos incorrecto: $DB_NAME (debería ser evently-db)"
    exit 1
fi

# Verificar script de inicialización
INIT_SCRIPT=$(grep -A 5 "databases:" render.yaml | grep "initScript:" | awk '{print $2}')
if [ "$INIT_SCRIPT" = "scripts/init-db.sql" ]; then
    echo "✅ Script de inicialización correcto: $INIT_SCRIPT"
else
    echo "❌ Error: Script de inicialización incorrecto: $INIT_SCRIPT"
    exit 1
fi

# Verificar que el script de inicialización existe
if [ -f "scripts/init-db.sql" ]; then
    echo "✅ Archivo de inicialización existe"
else
    echo "❌ Error: No se encontró scripts/init-db.sql"
    exit 1
fi

# Verificar variables de entorno
echo "🔍 Verificando variables de entorno..."

if grep -q "DATABASE_URL" render.yaml; then
    echo "✅ Variable DATABASE_URL configurada"
else
    echo "❌ Error: Variable DATABASE_URL no configurada"
    exit 1
fi

if grep -q "SPRING_DATASOURCE_USERNAME" render.yaml; then
    echo "✅ Variable SPRING_DATASOURCE_USERNAME configurada"
else
    echo "❌ Error: Variable SPRING_DATASOURCE_USERNAME no configurada"
    exit 1
fi

if grep -q "SPRING_DATASOURCE_PASSWORD" render.yaml; then
    echo "✅ Variable SPRING_DATASOURCE_PASSWORD configurada"
else
    echo "❌ Error: Variable SPRING_DATASOURCE_PASSWORD no configurada"
    exit 1
fi

echo ""
echo "🎉 ¡Configuración de base de datos de Render verificada correctamente!"
echo ""
echo "📋 Resumen de la configuración:"
echo "   - Base de datos: $DB_NAME"
echo "   - Script de inicialización: $INIT_SCRIPT"
echo "   - Variables de entorno: Configuradas automáticamente"
echo "   - Plan: Free (gratuito)"
echo ""
echo "🚀 Tu aplicación está lista para desplegarse en Render con base de datos interna"
