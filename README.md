# fireShareU

Mini Google Drive - Sistema de almacenamiento y compartición de archivos con carpetas jerárquicas y permisos.

## Descripción

fireShareU es una aplicación web que permite a los usuarios:
- Registrarse y autenticarse con JWT
- Subir, descargar y eliminar archivos
- Organizar archivos en carpetas jerárquicas
- Compartir archivos con otros usuarios con permisos (lectura/escritura)
- Gestionar archivos compartidos

## Stack Tecnológico

- **Backend:** Java 17 + Spring Boot 3.2.5
- **Base de datos:** PostgreSQL 15
- **Servidor web:** NGINX (reverse proxy)
- **Containerización:** Docker + Docker Compose
- **Autenticación:** JWT (JSON Web Tokens)
- **ORM:** Spring Data JPA + Hibernate

## Arquitectura

```
Internet → NGINX (puerto 80) → Spring Boot (puerto 8080) → PostgreSQL (puerto 5432)
```

### Modelo de Base de Datos

- **users:** Usuarios del sistema
- **folders:** Carpetas con soporte de jerarquía (parentFolderId)
- **files:** Archivos con metadata y referencia a carpeta
- **file_permissions:** Permisos de compartir (READ/WRITE)

## API REST Endpoints

### Autenticación
- `POST /api/auth/register` - Registrar usuario
- `POST /api/auth/login` - Iniciar sesión (retorna JWT)

### Usuarios
- `GET /api/users/me` - Obtener usuario actual
- `GET /api/users/search?email=<email>` - Buscar usuarios

### Carpetas
- `POST /api/folders` - Crear carpeta
- `GET /api/folders` - Listar carpetas raíz
- `GET /api/folders/{id}` - Obtener carpeta
- `GET /api/folders/{id}/children` - Listar subcarpetas
- `DELETE /api/folders/{id}` - Eliminar carpeta

### Archivos
- `POST /api/files/upload` - Subir archivo (multipart/form-data)
- `GET /api/files` - Listar archivos del usuario
- `GET /api/files/{id}` - Obtener metadata de archivo
- `GET /api/files/{id}/download` - Descargar archivo
- `DELETE /api/files/{id}` - Eliminar archivo
- `PUT /api/files/{id}/move` - Mover archivo a otra carpeta
- `GET /api/files/shared-with-me` - Archivos compartidos conmigo

### Compartir Archivos
- `POST /api/files/{id}/share` - Compartir archivo
- `GET /api/files/{id}/permissions` - Ver permisos de archivo
- `DELETE /api/files/{id}/permissions/{permissionId}` - Revocar permiso

## Ejecución con Docker Compose (Recomendado)

### Prerrequisitos
- Docker 20.x o superior
- Docker Compose 2.x o superior

### Paso 1: Clonar el repositorio
```bash
git clone <repo-url>
cd fireShareU
```

### Paso 2: Ejecutar con Docker Compose
```bash
docker-compose up --build
```

Esto levantará 3 servicios:
1. **PostgreSQL** en puerto 5432
2. **Spring Boot** en puerto 8080
3. **NGINX** en puerto 80

### Acceso
- **API REST:** http://localhost (a través de NGINX)
- **API Directa:** http://localhost:8080 (Spring Boot directo)

### Detener servicios
```bash
docker-compose down
```

### Ver logs
```bash
docker-compose logs -f backend
docker-compose logs -f nginx
docker-compose logs -f postgres
```

## Ejecución en Desarrollo (sin Docker)

### Prerrequisitos
- Java 17
- Maven 3.6+
- PostgreSQL 15

### Paso 1: Configurar PostgreSQL
```bash
# Crear base de datos
createdb fireshareu

# O con psql
psql -U postgres
CREATE DATABASE fireshareu;
```

### Paso 2: Configurar application.yml
Editar `src/main/resources/application.yml` y establecer:
```yaml
spring:
  profiles:
    active: dev
  datasource:
    url: jdbc:postgresql://localhost:5432/fireshareu
    username: postgres
    password: <tu-password>
```

### Paso 3: Compilar y ejecutar
```bash
# Compilar
mvn clean package

# Ejecutar
java -jar target/fireshareu-1.0.0.jar

# O con Maven
mvn spring-boot:run
```

La aplicación estará disponible en http://localhost:8080

## Despliegue en VM Linux

### Opción 1: Con Docker Compose (Recomendado)

```bash
# 1. Instalar Docker y Docker Compose
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo apt install docker-compose

# 2. Clonar el proyecto
git clone <repo-url>
cd fireShareU

# 3. Ejecutar
sudo docker-compose up -d

# 4. Verificar
sudo docker-compose ps
```

### Opción 2: Solo con NGINX (sin Docker en backend)

```bash
# 1. Instalar Java 17
sudo apt update
sudo apt install openjdk-17-jre

# 2. Instalar PostgreSQL
sudo apt install postgresql postgresql-contrib
sudo -u postgres createdb fireshareu
sudo -u postgres psql
# ALTER USER postgres PASSWORD 'password';

# 3. Instalar NGINX
sudo apt install nginx

# 4. Configurar NGINX (/etc/nginx/sites-available/fireshareu)
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}

# 5. Habilitar sitio
sudo ln -s /etc/nginx/sites-available/fireshareu /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx

# 6. Compilar y ejecutar Spring Boot
mvn clean package
nohup java -jar target/fireshareu-1.0.0.jar &
```

## Estructura del Proyecto

```
fireShareU/
├── src/
│   ├── main/
│   │   ├── java/com/fireshareu/
│   │   │   ├── config/          # Configuraciones (Security, Storage)
│   │   │   ├── controller/      # Controllers REST
│   │   │   ├── dto/             # DTOs (Request/Response)
│   │   │   ├── entity/          # Entidades JPA
│   │   │   ├── repository/      # Repositorios Spring Data
│   │   │   ├── service/         # Lógica de negocio
│   │   │   ├── security/        # JWT y filtros de seguridad
│   │   │   └── exception/       # Manejo de excepciones
│   │   └── resources/
│   │       └── application.yml  # Configuración
│   └── test/
├── docker/
│   ├── Dockerfile              # Dockerfile multi-stage
│   └── nginx.conf              # Configuración NGINX
├── docker-compose.yml          # Orquestación de servicios
├── pom.xml                     # Dependencias Maven
└── README.md
```

## Características Técnicas

### Seguridad
- Autenticación basada en JWT
- Contraseñas encriptadas con BCrypt
- Validación de permisos en cada operación
- CORS configurado

### Almacenamiento de Archivos
- Archivos guardados en sistema de archivos
- Nombres únicos generados con UUID
- Metadata en base de datos
- Soporte para archivos grandes (hasta 100MB)

### Base de Datos
- PostgreSQL con Hibernate
- Relaciones JPA bien definidas
- Migraciones automáticas con `ddl-auto: update`

### Docker
- Dockerfile multi-stage para optimizar tamaño
- Volúmenes persistentes para datos
- Health checks en PostgreSQL
- Network bridge para comunicación entre servicios

## Testing de la API

### Ejemplo: Registrar usuario
```bash
curl -X POST http://localhost/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
  }'
```

### Ejemplo: Login
```bash
curl -X POST http://localhost/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

### Ejemplo: Subir archivo
```bash
TOKEN="<tu-jwt-token>"

curl -X POST http://localhost/api/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/path/to/file.pdf"
```

### Ejemplo: Compartir archivo
```bash
curl -X POST http://localhost/api/files/{fileId}/share \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userEmail": "jane@example.com",
    "permissionType": "READ"
  }'
```

## Troubleshooting

### Error: "Connection refused" a PostgreSQL
```bash
# Verificar que PostgreSQL esté corriendo
docker-compose ps
# Esperar a que el health check pase
docker-compose logs postgres
```

### Error: "Port 80 already in use"
```bash
# Cambiar puerto en docker-compose.yml
ports:
  - "8000:80"  # Usar puerto 8000 en lugar de 80
```

### Error: "Cannot upload file"
```bash
# Verificar permisos del directorio uploads
chmod -R 755 uploads/
```

## Autor

Proyecto desarrollado para práctica universitaria con tecnologías profesionales.

## Licencia

MIT License
