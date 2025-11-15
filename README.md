# fireShareU

Mini Google Drive - File storage and sharing system with hierarchical folders and permissions.

## Description

fireShareU is a web application that allows users to:
- Register and authenticate with JWT
- Upload, download and delete files
- Organize files in hierarchical folders
- **Share files with other users** with permissions (read/write)
- View files shared with you
- Manage file permissions (grant and revoke access)
- Manage shared files

## Technology Stack

- **Backend:** Java 17 + Spring Boot 3.2.5
- **Database:** PostgreSQL 15
- **Web Server:** NGINX (reverse proxy)
- **Containerization:** Docker + Docker Compose
- **Authentication:** JWT (JSON Web Tokens)
- **ORM:** Spring Data JPA + Hibernate
- **Frontend:** HTML + Tailwind CSS + Vanilla JavaScript

## Architecture

```
Internet → NGINX (port 80) → Spring Boot (port 8080) → PostgreSQL (port 5432)
```

### Database Model

- **users:** System users
- **folders:** Folders with hierarchy support (parentFolderId)
- **files:** Files with metadata and folder reference
- **file_permissions:** Sharing permissions (READ/WRITE)

## Features

### 🔐 Authentication
- User registration with name, email and password
- Login with JWT token
- BCrypt password encryption
- 24-hour token expiration
- Secure session management

### 📁 File Management
- Upload files (up to 100MB)
- Download files
- Delete files
- Move files between folders
- List all your files with metadata

### 🗂️ Hierarchical Folders
- Create folders
- Organize folders in tree structure
- Parent-child folder relationships
- Root folders (no parent)
- Navigate folder contents

### 🤝 **File Sharing (NEW)**
- **Share files with users** by email
- **READ permission:** View and download only
- **WRITE permission:** Full access (read, modify, delete)
- **View shared files:** See files others shared with you
- **Manage permissions:** View who has access to your files
- **Revoke access:** Remove permissions from users
- **Email validation:** Only share with registered users

## REST API Endpoints

### Authentication
- `POST /api/auth/register` - Register user
- `POST /api/auth/login` - Login (returns JWT)

### Users
- `GET /api/users/me` - Get current user
- `GET /api/users/search?email=<email>` - Search users by email

### Folders
- `POST /api/folders` - Create folder
- `GET /api/folders` - List root folders
- `GET /api/folders/{id}` - Get folder
- `GET /api/folders/{id}/children` - List subfolders
- `DELETE /api/folders/{id}` - Delete folder

### Files
- `POST /api/files/upload` - Upload file (multipart/form-data)
- `GET /api/files` - List user files
- `GET /api/files/{id}` - Get file metadata
- `GET /api/files/{id}/download` - Download file
- `DELETE /api/files/{id}` - Delete file
- `PUT /api/files/{id}/move` - Move file to another folder
- `GET /api/files/shared-with-me` - Files shared with me

### **File Sharing (NEW)**
- `POST /api/files/{id}/share` - Share file with user
- `GET /api/files/{id}/permissions` - View file permissions
- `DELETE /api/files/{id}/permissions/{permissionId}` - Revoke permission

## Running with Docker Compose (Recommended)

### Prerequisites
- Docker 20.x or higher
- Docker Compose 2.x or higher

### Step 1: Clone repository
```bash
git clone <repo-url>
cd fireShareU
```

### Step 2: Run with Docker Compose
```bash
docker-compose up --build -d
```

This will start 3 services:
1. **PostgreSQL** on port 5432
2. **Spring Boot** on port 8081 (mapped from 8080)
3. **NGINX** on port 80

### Step 3: Start Frontend
```bash
cd frontend
python3 -m http.server 3000
```

### Access
- **Frontend:** http://localhost:3000
- **API REST (NGINX):** http://localhost
- **API Direct:** http://localhost:8081 (Spring Boot direct)
- **Database:** localhost:5432 (PostgreSQL)

### Stop services
```bash
docker-compose down
```

### View logs
```bash
docker-compose logs -f backend
docker-compose logs -f nginx
docker-compose logs -f postgres
```

## Development Setup (without Docker)

### Prerequisites
- Java 17
- Maven 3.6+
- PostgreSQL 15
- Python 3 (for frontend server)

### Step 1: Configure PostgreSQL
```bash
# Create database
createdb fireshareu

# Or with psql
psql -U postgres
CREATE DATABASE fireshareu;
```

### Step 2: Configure application.yml
Edit `src/main/resources/application.yml` and set:
```yaml
spring:
  profiles:
    active: dev
  datasource:
    url: jdbc:postgresql://localhost:5432/fireshareu
    username: postgres
    password: <your-password>
```

### Step 3: Compile and run
```bash
# Compile
mvn clean package

# Run
java -jar target/fireshareu-1.0.0.jar

# Or with Maven
mvn spring-boot:run
```

The application will be available at http://localhost:8080

### Step 4: Run Frontend
```bash
cd frontend
python3 -m http.server 3000
```

Access the application at http://localhost:3000

## Project Structure

```
fireShareU/
├── src/
│   ├── main/
│   │   ├── java/com/fireshareu/
│   │   │   ├── config/          # Configurations (Security, Storage)
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── dto/             # DTOs (Request/Response)
│   │   │   ├── entity/          # JPA Entities
│   │   │   ├── repository/      # Spring Data Repositories
│   │   │   ├── service/         # Business Logic
│   │   │   ├── security/        # JWT and security filters
│   │   │   └── exception/       # Exception handling
│   │   └── resources/
│   │       └── application.yml  # Configuration
│   └── test/
├── frontend/
│   └── index.html              # Single-page application
├── docker/
│   ├── Dockerfile              # Multi-stage Dockerfile
│   └── nginx.conf              # NGINX configuration
├── docker-compose.yml          # Service orchestration
├── pom.xml                     # Maven dependencies
└── README.md
```

## Technical Features

### Security
- JWT-based authentication
- BCrypt encrypted passwords
- Permission validation on each operation
- CORS configured
- Stateless session management

### File Storage
- Files saved on filesystem
- Unique names generated with UUID
- Metadata in database
- Support for large files (up to 100MB)
- Physical storage in Docker volume

### Database
- PostgreSQL with Hibernate
- Well-defined JPA relationships
- Automatic migrations with `ddl-auto: update`
- Indexed queries for performance

### Docker
- Multi-stage Dockerfile to optimize image size
- Persistent volumes for data
- Health checks on PostgreSQL
- Bridge network for inter-service communication

## Frontend Features

### User Interface
- Clean, modern design with Tailwind CSS
- Responsive layout
- Tab navigation (My Files / Shared with Me)
- Modal dialogs for actions

### File Operations
- Upload files with progress feedback
- Download files with one click
- Delete files with confirmation
- View file metadata (size, date)

### **Sharing Features (NEW)**
- **Share button** on each file
- **Share modal** with email input and permission selection
- **Permissions modal** to view and manage access
- **Shared with Me tab** to see files others shared with you
- **Revoke access** with confirmation
- Real-time feedback on share actions

## API Testing Examples

### Example: Register user
```bash
curl -X POST http://localhost/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
  }'
```

### Example: Login
```bash
curl -X POST http://localhost/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

### Example: Upload file
```bash
TOKEN="<your-jwt-token>"

curl -X POST http://localhost/api/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/path/to/file.pdf"
```

### **Example: Share file (NEW)**
```bash
curl -X POST http://localhost/api/files/{fileId}/share \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userEmail": "jane@example.com",
    "permissionType": "READ"
  }'
```

### **Example: View file permissions (NEW)**
```bash
curl -X GET http://localhost/api/files/{fileId}/permissions \
  -H "Authorization: Bearer $TOKEN"
```

### **Example: View shared files (NEW)**
```bash
curl -X GET http://localhost/api/files/shared-with-me \
  -H "Authorization: Bearer $TOKEN"
```

### **Example: Revoke permission (NEW)**
```bash
curl -X DELETE http://localhost/api/files/{fileId}/permissions/{permissionId} \
  -H "Authorization: Bearer $TOKEN"
```

## How File Sharing Works

### Sharing Flow
1. User A uploads a file
2. User A clicks "Share" button
3. User A enters User B's email
4. User A selects permission type (READ or WRITE)
5. System validates that User B exists
6. System creates permission record
7. User B can now see the file in "Shared with Me" tab
8. User B can download the file (always)
9. User B can modify/delete the file (only with WRITE permission)

### Permission Types
- **READ:** User can view and download the file
- **WRITE:** User can view, download, modify, and delete the file

### Security
- Only file owner can share files
- Only file owner can revoke permissions
- Users can only share with registered users
- Cannot share file with yourself
- Cannot create duplicate permissions

## Troubleshooting

### Error: "Connection refused" to PostgreSQL
```bash
# Verify PostgreSQL is running
docker-compose ps
# Wait for health check to pass
docker-compose logs postgres
```

### Error: "Port 80 already in use"
```bash
# Change port in docker-compose.yml
ports:
  - "8000:80"  # Use port 8000 instead of 80
```

### Error: "Cannot upload file"
```bash
# Check upload directory permissions
chmod -R 755 uploads/
```

### Frontend not loading
```bash
# Check if frontend server is running
lsof -i :3000

# Restart frontend server
cd frontend
python3 -m http.server 3000
```

## Production Deployment

### VM Linux Deployment

#### Option 1: With Docker Compose (Recommended)
```bash
# 1. Install Docker and Docker Compose
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo apt install docker-compose

# 2. Clone project
git clone <repo-url>
cd fireShareU

# 3. Run
sudo docker-compose up -d

# 4. Verify
sudo docker-compose ps
```

#### Option 2: Without Docker
```bash
# 1. Install Java 17
sudo apt update
sudo apt install openjdk-17-jre

# 2. Install PostgreSQL
sudo apt install postgresql postgresql-contrib
sudo -u postgres createdb fireshareu

# 3. Install NGINX
sudo apt install nginx

# 4. Configure NGINX (/etc/nginx/sites-available/fireshareu)
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}

# 5. Enable site
sudo ln -s /etc/nginx/sites-available/fireshareu /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx

# 6. Compile and run Spring Boot
mvn clean package
nohup java -jar target/fireshareu-1.0.0.jar &
```

## Performance & Scalability

### File Storage
- Files stored with UUID names to prevent collisions
- Metadata in database for fast queries
- Physical files in persistent Docker volume
- Support for large files (100MB configurable)

### Database
- Indexed foreign keys for performance
- Connection pooling
- Prepared statements to prevent SQL injection

### Caching
- JWT token stored in browser localStorage
- Reduces authentication overhead
- 24-hour token expiration

## Security Best Practices

### Implemented
✅ JWT authentication
✅ BCrypt password hashing
✅ CORS configuration
✅ SQL injection prevention (JPA)
✅ File permission validation
✅ Email validation
✅ Stateless sessions

### Recommended for Production
⚠️ Change JWT secret key
⚠️ Use HTTPS (SSL/TLS)
⚠️ Add rate limiting
⚠️ Implement file type validation
⚠️ Add virus scanning
⚠️ Set up backup system
⚠️ Configure firewall rules

## Future Enhancements

- [ ] Folder sharing
- [ ] Public file links with expiration
- [ ] File versioning
- [ ] Trash/Recycle bin
- [ ] Search files by name/content
- [ ] File previews (images, PDFs)
- [ ] Drag & drop upload
- [ ] Progress bars for uploads
- [ ] Email notifications
- [ ] Activity logs
- [ ] Storage quota per user
- [ ] Admin dashboard

## Contributing

This is a university project for learning purposes. Feel free to fork and enhance!

## License

MIT License

## Author

Developed as a university practice project using professional technologies.

---

## Quick Start Summary

```bash
# 1. Start backend with Docker
docker-compose up -d

# 2. Start frontend
cd frontend && python3 -m http.server 3000

# 3. Open browser
http://localhost:3000

# 4. Create account and start using!
```

**Enjoy using fireShareU! 🚀**
