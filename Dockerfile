# Usar OpenJDK 21 como base
FROM openjdk:21-jdk-slim

# Instalar Maven y herramientas necesarias
RUN apt-get update && apt-get install -y maven curl && rm -rf /var/lib/apt/lists/*

# Configurar variables de entorno para Java
ENV JAVA_HOME=/usr/local/openjdk-21
ENV PATH=$JAVA_HOME/bin:$PATH

# Establecer directorio de trabajo
WORKDIR /app

# Copiar archivos de configuración de Maven
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Hacer el script mvnw ejecutable
RUN chmod +x mvnw

# Descargar dependencias (esto se cachea si pom.xml no cambia)
RUN ./mvnw dependency:go-offline -B || mvn dependency:go-offline -B

# Copiar código fuente
COPY src ./src

# Copiar script de inicio
COPY start.sh .

# Hacer el script ejecutable
RUN chmod +x start.sh

# Compilar la aplicación
RUN ./mvnw clean package -DskipTests || mvn clean package -DskipTests

# Exponer puerto
EXPOSE 8080

# Comando para ejecutar la aplicación
CMD ["./start.sh"]
