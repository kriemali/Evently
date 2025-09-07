# Evently - Aplicación de Eventos

Evently es una aplicación web desarrollada con Spring Boot que permite a los usuarios crear, gestionar y participar en eventos.

## Características

- Gestión de usuarios y autenticación
- Creación y gestión de eventos
- Sistema de categorías
- Mensajería entre usuarios
- Publicaciones y comentarios
- WebSocket para chat en tiempo real
- Gestión de imágenes

## Tecnologías

- **Backend**: Spring Boot 3.5.3, Java 21
- **Base de datos**: PostgreSQL
- **Frontend**: Thymeleaf, HTML, CSS
- **WebSocket**: Spring WebSocket
- **Build**: Maven

## Configuración Local

### Prerrequisitos

- Java 21 o superior
- Maven 3.6+
- PostgreSQL 12+

### Instalación

1. Clona el repositorio:
```bash
git clone <url-del-repositorio>
cd evently-app
```

2. Configura la base de datos:
   - Crea una base de datos PostgreSQL llamada `evently`
   - Ejecuta el script `src/main/resources/ModeloDatosEvently.sql`

3. Configura las variables de entorno:
```bash
# En src/main/resources/application.yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/evently
    username: tu_usuario
    password: tu_contraseña
```

4. Ejecuta la aplicación:
```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## Despliegue en Render

### Configuración Automática

1. Conecta tu repositorio de GitLab a Render
2. Render detectará automáticamente el archivo `render.yaml`
3. **Base de datos interna**: Render creará automáticamente una base de datos PostgreSQL
4. **Inicialización automática**: El script `scripts/init-db.sql` creará las tablas
5. Desplegará la aplicación con todas las variables de entorno configuradas

### Solución de Problemas

#### Error: ".mvn directory not found"
Si encuentras este error durante el build:
1. Asegúrate de que el directorio `.mvn` esté en el repositorio
2. El archivo `.mvn/maven-wrapper.properties` debe estar presente
3. Si falta, ejecuta: `mkdir .mvn && echo "distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip" > .mvn/maven-wrapper.properties`

#### Error: "Maven wrapper not found"
El Dockerfile incluye Maven como fallback, pero es recomendable tener el wrapper:
1. Ejecuta `./mvnw clean package` localmente para generar el wrapper
2. Asegúrate de que `mvnw` y `mvnw.cmd` estén en el repositorio

#### Error: "Java version not supported"
Si encuentras errores de versión de Java:
1. Asegúrate de tener Java 21 instalado
2. Verifica que `JAVA_HOME` esté configurado correctamente
3. Ejecuta `./scripts/test-java21.sh` para verificar la configuración

#### Error: "Unable to access jarfile"
Si encuentras este error en Render:
1. El script `start.sh` encuentra automáticamente el JAR correcto
2. Verifica que el build se complete exitosamente
3. El JAR se genera como `target/Evently-0.0.1-SNAPSHOT.jar`
4. Ejecuta `./scripts/verify-build.sh` para verificar el build local

#### Error: "Connection to localhost:5433 refused"
Si encuentras este error de base de datos:
1. La aplicación está usando configuración local en lugar de las variables de Render
2. Verifica que `SPRING_PROFILES_ACTIVE=production` esté configurado
3. Las variables `DATABASE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` deben estar configuradas
4. Ejecuta `./scripts/test-db-connection.sh` para verificar la conexión local

#### Error: "Failed to determine DatabaseDriver" o "Driver claims to not accept jdbcUrl"
Si encuentras este error:
1. **Verifica el perfil activo**: Debe ser `production` para usar la base de datos de Render
2. **Configuración directa**: Los datos están en `application-prod.yaml` (no variables de entorno)
3. **URL externa**: `jdbc:postgresql://dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com:5432/evently_db`
4. **Prueba local**: `./scripts/test-prod-profile.sh`

### Base de Datos Interna de Render

La aplicación está configurada para usar la **base de datos PostgreSQL interna de Render**:

- ✅ **Creación automática**: Render crea la base de datos automáticamente
- ✅ **Inicialización automática**: Las tablas se crean con `scripts/init-db.sql`
- ✅ **Variables de entorno**: Se configuran automáticamente
- ✅ **Backup automático**: Render maneja los backups
- ✅ **Escalabilidad**: Incluida en el plan

**Configuración de la base de datos (en `application-prod.yaml`):**
- **Hostname**: `dpg-d2uqo5juibrs73fv9910-a.frankfurt-postgres.render.com`
- **Puerto**: `5432`
- **Base de datos**: `evently_db`
- **Usuario**: `evently_db_user`
- **Plan**: Free (gratuito)
- **Configuración**: Directa en el archivo YAML (sin variables de entorno)

### Configuración Manual

Si prefieres configurar manualmente:

1. **Crear un nuevo servicio Web Service en Render**
2. **Configurar el Build Command**: `./mvnw clean package -DskipTests`
3. **Configurar el Start Command**: `java -jar target/Evently-0.0.1-SNAPSHOT.jar --spring.profiles.active=production`
4. **Crear una base de datos PostgreSQL** en Render
5. **Configurar variables de entorno**:
   - `SPRING_PROFILES_ACTIVE`: `production`
6. **Configurar el Health Check Path**: `/actuator/health`

**Nota**: 
- **Desarrollo**: Usa `application.yaml` con valores por defecto locales
- **Producción**: Usa `application-prod.yaml` con datos directos de Render
- **Sin variables de entorno**: Configuración directa en archivos YAML

## Estructura del Proyecto

```
evently-app/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/Evently/main/
│       │       ├── bo/          # Business Objects (Entidades)
│       │       ├── ctrl/        # Controladores
│       │       ├── dao/         # Data Access Objects
│       │       ├── srv/         # Servicios
│       │       ├── config/      # Configuraciones
│       │       └── websocket/   # WebSocket Handlers
│       └── resources/
│           ├── templates/       # Plantillas Thymeleaf
│           ├── static/         # Archivos estáticos (CSS, JS)
│           └── application*.yaml # Configuraciones
├── pom.xml
├── Dockerfile
├── render.yaml
└── README.md
```

## Variables de Entorno

### Desarrollo
- `SPRING_DATASOURCE_URL`: URL de la base de datos local
- `SPRING_DATASOURCE_USERNAME`: Usuario de la base de datos
- `SPRING_DATASOURCE_PASSWORD`: Contraseña de la base de datos

### Producción (Render)
- `DATABASE_URL`: URL completa de la base de datos (configurada automáticamente)
- `SPRING_DATASOURCE_USERNAME`: Usuario de la base de datos (configurado automáticamente)
- `SPRING_DATASOURCE_PASSWORD`: Contraseña de la base de datos (configurada automáticamente)
- `SPRING_PROFILES_ACTIVE`: `production`

## Base de Datos

La aplicación utiliza PostgreSQL con las siguientes tablas principales:
- `USUARIO`: Información de usuarios
- `EVENTO`: Eventos creados
- `CATEGORIA`: Categorías de eventos
- `PUBLICACION`: Publicaciones relacionadas con eventos
- `MENSAJE`: Mensajes entre usuarios
- `IMAGEN`: Almacenamiento de imágenes

## API Endpoints

- `GET /`: Página principal
- `GET /login`: Página de login
- `POST /login`: Procesar login
- `GET /register`: Página de registro
- `POST /register`: Procesar registro
- `GET /feed`: Feed de publicaciones
- `GET /evento/{id}`: Detalles de evento
- `POST /crear-evento`: Crear nuevo evento
- `GET /perfil`: Perfil del usuario
- `GET /mensajeria`: Chat de mensajería

## Contribución

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.
