# fireShareU - Documentación de Arquitectura

## Índice
1. [Visión General](#visión-general)
2. [Arquitectura del Sistema](#arquitectura-del-sistema)
3. [Arquitectura de Backend](#arquitectura-de-backend)
4. [Arquitectura de Frontend](#arquitectura-de-frontend)
5. [Modelo de Datos](#modelo-de-datos)
6. [Flujo de Datos](#flujo-de-datos)
7. [Seguridad](#seguridad)
8. [Despliegue](#despliegue)
9. [Infraestructura](#infraestructura)
10. [Escalabilidad y Rendimiento](#escalabilidad-y-rendimiento)

---

## Visión General

fireShareU es una plataforma de compartición de archivos similar a Google Drive, construida con una arquitectura moderna de microservicios containerizados.

### Características Principales
- Sistema de autenticación basado en JWT
- Gestión de archivos con jerarquía de carpetas
- Compartición de archivos con permisos granulares (READ/WRITE)
- Almacenamiento persistente de archivos
- API RESTful completa
- Interfaz web responsiva

### Stack Tecnológico

```
┌─────────────────────────────────────────────────────────┐
│                    FRONTEND                              │
│  HTML5 + Tailwind CSS + Vanilla JavaScript              │
│  (SPA - Single Page Application)                        │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                  NGINX (Reverse Proxy)                   │
│  - Load Balancing                                        │
│  - SSL Termination (en producción)                      │
│  - Static File Serving                                   │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│               BACKEND (Spring Boot 3.2.5)                │
│  - Java 17                                               │
│  - Spring Security + JWT                                 │
│  - Spring Data JPA                                       │
│  - RESTful API                                           │
└─────────────────────────────────────────────────────────┘
                          │
                    ┌─────┴─────┐
                    │           │
                    ▼           ▼
        ┌───────────────┐   ┌──────────────┐
        │  PostgreSQL   │   │ File System  │
        │   Database    │   │   Storage    │
        │  (Metadata)   │   │   (Binary)   │
        └───────────────┘   └──────────────┘
```

---

## Arquitectura del Sistema

### Diagrama de Arquitectura de Alto Nivel

```
                        Internet
                           │
                           ▼
                  ┌────────────────┐
                  │   Port 80/443  │
                  │     NGINX      │
                  │  Reverse Proxy │
                  └────────┬───────┘
                           │
              ┌────────────┼────────────┐
              │                         │
              ▼                         ▼
    ┌──────────────────┐      ┌──────────────────┐
    │  Static Content  │      │   Backend API    │
    │   (Frontend)     │      │   Spring Boot    │
    │   Port 3000      │      │   Port 8080      │
    └──────────────────┘      └────────┬─────────┘
                                       │
                       ┌───────────────┼───────────────┐
                       │                               │
                       ▼                               ▼
              ┌─────────────────┐           ┌──────────────────┐
              │   PostgreSQL    │           │  File Storage    │
              │   Port 5432     │           │  /app/uploads    │
              │                 │           │   (Volume)       │
              │  - users        │           │                  │
              │  - files        │           │  UUID-named      │
              │  - folders      │           │  binary files    │
              │  - permissions  │           │                  │
              └─────────────────┘           └──────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                     Docker Network                           │
│                  fireshareu-network                          │
│                    (Bridge Mode)                             │
└─────────────────────────────────────────────────────────────┘
```

### Componentes del Sistema

| Componente | Tecnología | Puerto | Función |
|------------|-----------|--------|---------|
| Frontend | HTML/CSS/JS | 3000 | Interfaz de usuario |
| NGINX | nginx:alpine | 80 | Reverse proxy y balanceo |
| Backend | Spring Boot 3.2.5 | 8080 | API REST y lógica de negocio |
| Base de Datos | PostgreSQL 15 | 5432 | Almacenamiento de metadata |
| File Storage | Docker Volume | N/A | Almacenamiento de binarios |

---

## Arquitectura de Backend

### Arquitectura en Capas (Layered Architecture)

```
┌──────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                        │
│                        (Controllers)                          │
│                                                               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │    Auth     │  │    File     │  │   Folder    │         │
│  │ Controller  │  │ Controller  │  │  Controller │         │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘         │
│         │                │                │                  │
└─────────┼────────────────┼────────────────┼──────────────────┘
          │                │                │
          ▼                ▼                ▼
┌──────────────────────────────────────────────────────────────┐
│                      SECURITY LAYER                           │
│                                                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │        JWT Authentication Filter                       │   │
│  │  - Validates JWT tokens                               │   │
│  │  - Extracts user information                          │   │
│  │  - Sets SecurityContext                               │   │
│  └────────────────────────┬───────────────────────────────┘   │
│                           │                                   │
└───────────────────────────┼───────────────────────────────────┘
                            │
                            ▼
┌──────────────────────────────────────────────────────────────┐
│                      BUSINESS LAYER                           │
│                        (Services)                             │
│                                                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │    Auth      │  │    File      │  │   Folder     │      │
│  │   Service    │  │   Service    │  │   Service    │      │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘      │
│         │                 │                 │                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │    User      │  │  Permission  │  │   Storage    │      │
│  │   Service    │  │   Service    │  │   Service    │      │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘      │
│         │                 │                 │                │
└─────────┼─────────────────┼─────────────────┼────────────────┘
          │                 │                 │
          ▼                 ▼                 ▼
┌──────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                          │
│                      (Repositories)                           │
│                                                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │    User      │  │    File      │  │   Folder     │      │
│  │  Repository  │  │  Repository  │  │  Repository  │      │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘      │
│         │                 │                 │                │
│  ┌──────────────────────────────────────────┐               │
│  │        FilePermissionRepository          │               │
│  └──────────────────┬───────────────────────┘               │
│                     │                                         │
└─────────────────────┼─────────────────────────────────────────┘
                      │
                      ▼
              ┌──────────────┐
              │  Spring Data │
              │      JPA     │
              │   Hibernate  │
              └──────┬───────┘
                     │
                     ▼
              ┌──────────────┐
              │  PostgreSQL  │
              │   Database   │
              └──────────────┘
```

### Estructura de Paquetes del Backend

```
com.fireshareu/
│
├── config/                      # Configuración de la aplicación
│   ├── SecurityConfig.java      # Spring Security + JWT config
│   └── StorageConfig.java       # File storage configuration
│
├── controller/                  # REST Controllers (Endpoints)
│   ├── AuthController.java      # /api/auth/** endpoints
│   ├── FileController.java      # /api/files/** endpoints
│   ├── FolderController.java    # /api/folders/** endpoints
│   └── UserController.java      # /api/users/** endpoints
│
├── service/                     # Business Logic
│   ├── AuthService.java         # Authentication & registration
│   ├── FileService.java         # File management
│   ├── FolderService.java       # Folder operations
│   ├── UserService.java         # User management
│   ├── FilePermissionService.java # Sharing & permissions
│   └── StorageService.java      # File system operations
│
├── repository/                  # Data Access Layer (Spring Data JPA)
│   ├── UserRepository.java
│   ├── FileRepository.java
│   ├── FolderRepository.java
│   └── FilePermissionRepository.java
│
├── entity/                      # JPA Entities (Domain Model)
│   ├── User.java
│   ├── File.java
│   ├── Folder.java
│   ├── FilePermission.java
│   └── PermissionType.java      # Enum: READ, WRITE
│
├── dto/                         # Data Transfer Objects
│   ├── request/                 # Request DTOs
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── ShareFileRequest.java
│   │   ├── MoveFileRequest.java
│   │   └── CreateFolderRequest.java
│   │
│   └── response/                # Response DTOs
│       ├── AuthResponse.java
│       ├── FileResponse.java
│       ├── FolderResponse.java
│       ├── UserResponse.java
│       └── FilePermissionResponse.java
│
├── security/                    # Security components
│   ├── JwtTokenProvider.java   # JWT generation & validation
│   └── JwtAuthenticationFilter.java # JWT filter for requests
│
├── exception/                   # Exception handling
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── UnauthorizedException.java
│   └── BadRequestException.java
│
└── FireShareUApplication.java  # Main Spring Boot application
```

### Endpoints de la API REST

#### Autenticación (`/api/auth`)
```
POST   /api/auth/register      # Registrar nuevo usuario
POST   /api/auth/login         # Iniciar sesión (retorna JWT)
```

#### Usuarios (`/api/users`)
```
GET    /api/users/me           # Obtener usuario actual
GET    /api/users/search       # Buscar usuarios por email
```

#### Archivos (`/api/files`)
```
POST   /api/files/upload                    # Subir archivo
GET    /api/files                           # Listar archivos del usuario
GET    /api/files/{id}                      # Obtener metadata de archivo
GET    /api/files/{id}/download             # Descargar archivo
DELETE /api/files/{id}                      # Eliminar archivo
PUT    /api/files/{id}/move                 # Mover archivo a carpeta
GET    /api/files/shared-with-me            # Archivos compartidos conmigo
POST   /api/files/{id}/share                # Compartir archivo
GET    /api/files/{id}/permissions          # Ver permisos de archivo
DELETE /api/files/{id}/permissions/{permId} # Revocar permiso
```

#### Carpetas (`/api/folders`)
```
POST   /api/folders                # Crear carpeta
GET    /api/folders                # Listar carpetas raíz
GET    /api/folders/{id}           # Obtener carpeta
GET    /api/folders/{id}/children  # Listar subcarpetas
DELETE /api/folders/{id}           # Eliminar carpeta
```

---

## Arquitectura de Frontend

### Single Page Application (SPA)

```
┌─────────────────────────────────────────────────────────────┐
│                     index.html                               │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │              HTML Structure                         │    │
│  │                                                     │    │
│  │  ├── Authentication Section                        │    │
│  │  │   ├── Login Form                                │    │
│  │  │   └── Register Form                             │    │
│  │  │                                                  │    │
│  │  ├── Main Application (hidden until auth)          │    │
│  │  │   ├── Header (user info, logout)                │    │
│  │  │   ├── Tab Navigation                            │    │
│  │  │   │   ├── My Files Tab                          │    │
│  │  │   │   └── Shared with Me Tab                    │    │
│  │  │   │                                              │    │
│  │  │   ├── File Upload Section                       │    │
│  │  │   ├── Files List                                │    │
│  │  │   │   └── File Cards                            │    │
│  │  │   │       ├── Download Button                   │    │
│  │  │   │       ├── Share Button                      │    │
│  │  │   │       ├── Permissions Button                │    │
│  │  │   │       └── Delete Button                     │    │
│  │  │   │                                              │    │
│  │  │   └── Modals                                    │    │
│  │  │       ├── Share File Modal                      │    │
│  │  │       └── View Permissions Modal                │    │
│  │  └──                                               │    │
│  └────────────────────────────────────────────────────┘    │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │            JavaScript Logic                         │    │
│  │                                                     │    │
│  │  ├── Authentication Flow                           │    │
│  │  │   ├── login()                                   │    │
│  │  │   ├── register()                                │    │
│  │  │   ├── logout()                                  │    │
│  │  │   └── checkAuth()                               │    │
│  │  │                                                  │    │
│  │  ├── File Management                               │    │
│  │  │   ├── uploadFile()                              │    │
│  │  │   ├── downloadFile()                            │    │
│  │  │   ├── deleteFile()                              │    │
│  │  │   ├── loadUserFiles()                           │    │
│  │  │   └── loadSharedFiles()                         │    │
│  │  │                                                  │    │
│  │  ├── Sharing Features                              │    │
│  │  │   ├── shareFile()                               │    │
│  │  │   ├── viewPermissions()                         │    │
│  │  │   ├── revokePermission()                        │    │
│  │  │   └── searchUsers()                             │    │
│  │  │                                                  │    │
│  │  ├── UI Utilities                                  │    │
│  │  │   ├── showModal()                               │    │
│  │  │   ├── hideModal()                               │    │
│  │  │   ├── formatFileSize()                          │    │
│  │  │   ├── formatDate()                              │    │
│  │  │   └── showNotification()                        │    │
│  │  │                                                  │    │
│  │  └── API Communication                             │    │
│  │      ├── getAuthHeaders()                          │    │
│  │      └── fetch() calls to backend API              │    │
│  └────────────────────────────────────────────────────┘    │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │            Tailwind CSS Styling                     │    │
│  │  - Responsive design                                │    │
│  │  - Modern UI components                             │    │
│  │  - Dark/Light theme ready                           │    │
│  └────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────┘
```

### Estado de la Aplicación (Frontend State Management)

```
┌─────────────────────────────────────────────┐
│         Browser Local Storage               │
│                                             │
│  {                                          │
│    "token": "eyJhbGciOiJIUzI1...",         │
│    "user": {                                │
│      "id": "uuid",                          │
│      "email": "user@example.com",          │
│      "name": "John Doe"                    │
│    }                                        │
│  }                                          │
└─────────────────────────────────────────────┘
           │
           │ (persisted across sessions)
           │
           ▼
┌─────────────────────────────────────────────┐
│        JavaScript Memory State              │
│                                             │
│  - currentUser                              │
│  - currentTab (myFiles | sharedWithMe)     │
│  - filesList                                │
│  - sharedFilesList                          │
│  - currentFileForAction                     │
│  - modalState                               │
└─────────────────────────────────────────────┘
```

---

## Modelo de Datos

### Diagrama Entidad-Relación (ERD)

```
┌─────────────────────────┐
│        USERS            │
│─────────────────────────│
│ PK  id (UUID)           │
│     email (unique)      │
│     password (bcrypt)   │
│     name                │
│     created_at          │
└───────────┬─────────────┘
            │
            │ (1:N)
            │
            ├────────────────────────────────────────┐
            │                                         │
            │                                         │
            ▼                                         ▼
┌─────────────────────────┐              ┌─────────────────────────┐
│       FOLDERS           │              │        FILES            │
│─────────────────────────│              │─────────────────────────│
│ PK  id (UUID)           │              │ PK  id (UUID)           │
│     name                │              │     name                │
│     parent_folder_id    │◄─────┐       │     size (bytes)        │
│ FK  owner_id ──────────►│      │       │     mime_type           │
│     created_at          │      │       │     storage_path (UUID) │
└─────────────────────────┘      │       │ FK  folder_id           │
            │                     │       │ FK  owner_id ──────────►│
            │ (self-reference)    │       │     uploaded_at         │
            └─────────────────────┘       └───────────┬─────────────┘
                                                      │
                  ┌───────────────────────────────────┘
                  │ (1:N)
                  │
                  ▼
┌─────────────────────────────────────────┐
│        FILE_PERMISSIONS                 │
│─────────────────────────────────────────│
│ PK  id (UUID)                           │
│ FK  file_id ──────────────────────┐     │
│ FK  user_id (who has access) ─────┼───► │
│ FK  shared_by (who shared) ───────┼───► │
│     permission_type (READ/WRITE)  │     │
│     shared_at                     │     │
└───────────────────────────────────┴─────┘

Legend:
  PK = Primary Key
  FK = Foreign Key
  ──► = Foreign Key relationship
```

### Entidades Detalladas

#### 1. User Entity
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;  // BCrypt hashed

    @Column(nullable = false)
    private String name;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
```

**Relaciones:**
- 1:N con Folder (un usuario tiene muchas carpetas)
- 1:N con File (un usuario posee muchos archivos)
- 1:N con FilePermission (un usuario puede tener permisos sobre muchos archivos)

#### 2. Folder Entity
```java
@Entity
@Table(name = "folders")
public class Folder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "parent_folder_id")
    private UUID parentFolderId;  // Self-reference for hierarchy

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
```

**Características:**
- Soporta jerarquía mediante `parentFolderId` (auto-referencia)
- `parentFolderId = null` indica carpeta raíz
- Relación N:1 con User (propietario)

#### 3. File Entity
```java
@Entity
@Table(name = "files")
public class File {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;  // Original filename

    @Column(nullable = false)
    private Long size;    // In bytes

    @Column(name = "mime_type", nullable = false)
    private String mimeType;

    @Column(name = "storage_path", nullable = false)
    private String storagePath;  // UUID-based filename on disk

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id")
    private Folder folder;  // Can be null (root level)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @CreationTimestamp
    private LocalDateTime uploadedAt;
}
```

**Almacenamiento:**
- Metadata en PostgreSQL
- Archivos binarios en filesystem con nombre UUID
- Relación opcional con Folder (puede estar en raíz)

#### 4. FilePermission Entity
```java
@Entity
@Table(name = "file_permissions")
public class FilePermission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private File file;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;  // Usuario que recibe el permiso

    @Enumerated(EnumType.STRING)
    @Column(name = "permission_type", nullable = false)
    private PermissionType permissionType;  // READ or WRITE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shared_by", nullable = false)
    private User sharedBy;  // Usuario que compartió

    @CreationTimestamp
    private LocalDateTime sharedAt;
}
```

#### 5. PermissionType Enum
```java
public enum PermissionType {
    READ,   // Can view and download
    WRITE   // Can view, download, modify, delete
}
```

### Índices de Base de Datos

```sql
-- Índices automáticos por JPA
CREATE INDEX idx_files_owner ON files(owner_id);
CREATE INDEX idx_files_folder ON files(folder_id);
CREATE INDEX idx_folders_owner ON folders(owner_id);
CREATE INDEX idx_folders_parent ON folders(parent_folder_id);
CREATE INDEX idx_permissions_file ON file_permissions(file_id);
CREATE INDEX idx_permissions_user ON file_permissions(user_id);

-- Índices de unicidad
CREATE UNIQUE INDEX idx_users_email ON users(email);
```

---

## Flujo de Datos

### 1. Flujo de Autenticación (Login)

```
┌──────────┐                                ┌──────────┐
│ Frontend │                                │ Backend  │
└─────┬────┘                                └────┬─────┘
      │                                          │
      │  POST /api/auth/login                    │
      │  { email, password }                     │
      ├─────────────────────────────────────────►│
      │                                          │
      │                            ┌─────────────▼────────────┐
      │                            │  AuthController.login()  │
      │                            └─────────────┬────────────┘
      │                                          │
      │                            ┌─────────────▼────────────┐
      │                            │   AuthService.login()    │
      │                            │  1. Find user by email   │
      │                            │  2. Verify BCrypt pass   │
      │                            └─────────────┬────────────┘
      │                                          │
      │                            ┌─────────────▼────────────┐
      │                            │  JwtTokenProvider        │
      │                            │  generateToken(userId)   │
      │                            │  - Signs with secret     │
      │                            │  - 24h expiration        │
      │                            └─────────────┬────────────┘
      │                                          │
      │  200 OK                                  │
      │  { token, user }                         │
      │◄─────────────────────────────────────────┤
      │                                          │
┌─────▼──────────────────┐                      │
│  localStorage.setItem  │                      │
│  ("token", jwt)        │                      │
│  ("user", userInfo)    │                      │
└────────────────────────┘                      │
```

### 2. Flujo de Subida de Archivo

```
┌──────────┐              ┌─────────┐              ┌────────┐        ┌──────────┐
│ Frontend │              │  NGINX  │              │Backend │        │PostgreSQL│
└────┬─────┘              └────┬────┘              └───┬────┘        └────┬─────┘
     │                         │                       │                  │
     │ 1. Select file          │                       │                  │
     │    (input type=file)    │                       │                  │
     │                         │                       │                  │
     │ 2. FormData + JWT       │                       │                  │
     ├────────────────────────►│                       │                  │
     │                         │                       │                  │
     │                         │ 3. Proxy to backend   │                  │
     │                         ├──────────────────────►│                  │
     │                         │                       │                  │
     │                         │        ┌──────────────▼───────────────┐  │
     │                         │        │  JwtAuthenticationFilter      │  │
     │                         │        │  - Validates token            │  │
     │                         │        │  - Extracts userId            │  │
     │                         │        └──────────────┬───────────────┘  │
     │                         │                       │                  │
     │                         │        ┌──────────────▼───────────────┐  │
     │                         │        │  FileController.uploadFile() │  │
     │                         │        └──────────────┬───────────────┘  │
     │                         │                       │                  │
     │                         │        ┌──────────────▼───────────────┐  │
     │                         │        │  FileService.uploadFile()    │  │
     │                         │        │  1. Validate file            │  │
     │                         │        │  2. Generate UUID filename   │  │
     │                         │        └──────────────┬───────────────┘  │
     │                         │                       │                  │
     │                         │        ┌──────────────▼───────────────┐  │
     │                         │        │  StorageService              │  │
     │                         │        │  - Save to /app/uploads/     │  │
     │                         │        │  - Return storage path       │  │
     │                         │        └──────────────┬───────────────┘  │
     │                         │                       │                  │
     │                         │                       │  4. Save metadata│
     │                         │                       ├─────────────────►│
     │                         │                       │  INSERT INTO     │
     │                         │                       │  files (...)     │
     │                         │                       │                  │
     │                         │                       │  5. File entity  │
     │                         │                       │◄─────────────────┤
     │                         │                       │                  │
     │                         │  6. FileResponse      │                  │
     │                         │◄──────────────────────┤                  │
     │                         │                       │                  │
     │  7. 200 OK + file info  │                       │                  │
     │◄────────────────────────┤                       │                  │
     │                         │                       │                  │
     │ 8. Update UI            │                       │                  │
     │    (add file to list)   │                       │                  │
     │                         │                       │                  │

Storage Layout:
/app/uploads/
  ├── 550e8400-e29b-41d4-a716-446655440000  (actual file 1)
  ├── 660f9511-f39c-52e5-b827-557766551111  (actual file 2)
  └── ...
```

### 3. Flujo de Compartición de Archivo

```
┌──────────┐              ┌────────┐              ┌──────────┐
│ Frontend │              │Backend │              │PostgreSQL│
└────┬─────┘              └───┬────┘              └────┬─────┘
     │                        │                        │
     │ 1. Click "Share"       │                        │
     │    on file             │                        │
     │                        │                        │
     │ 2. POST /api/files/    │                        │
     │    {id}/share          │                        │
     │    {                   │                        │
     │      userEmail,        │                        │
     │      permissionType    │                        │
     │    }                   │                        │
     ├───────────────────────►│                        │
     │                        │                        │
     │         ┌──────────────▼────────────────┐       │
     │         │  FileController.shareFile()   │       │
     │         └──────────────┬────────────────┘       │
     │                        │                        │
     │         ┌──────────────▼──────────────────────┐ │
     │         │  FilePermissionService.shareFile()  │ │
     │         │  1. Validate file exists            │ │
     │         │  2. Check user is owner             │ │
     │         │  3. Find target user by email       │─┤
     │         │  4. Check not sharing with self     │ │
     │         │  5. Check no duplicate permission   │ │
     │         └──────────────┬──────────────────────┘ │
     │                        │                        │
     │                        │  6. Create permission  │
     │                        ├───────────────────────►│
     │                        │  INSERT INTO           │
     │                        │  file_permissions      │
     │                        │                        │
     │                        │  7. Permission created │
     │                        │◄───────────────────────┤
     │                        │                        │
     │  8. 200 OK             │                        │
     │  { permission info }   │                        │
     │◄───────────────────────┤                        │
     │                        │                        │
     │ 9. Show success        │                        │
     │    notification        │                        │
     │                        │                        │

Now the target user can:
- See the file in "Shared with Me" tab
- Download the file
- Modify/delete (if WRITE permission)
```

### 4. Flujo de Descarga de Archivo

```
┌──────────┐              ┌────────┐              ┌──────────┐       ┌──────────┐
│ Frontend │              │Backend │              │PostgreSQL│       │FileSystem│
└────┬─────┘              └───┬────┘              └────┬─────┘       └────┬─────┘
     │                        │                        │                  │
     │ GET /api/files/        │                        │                  │
     │ {id}/download          │                        │                  │
     ├───────────────────────►│                        │                  │
     │                        │                        │                  │
     │         ┌──────────────▼────────────────┐       │                  │
     │         │ FileController.downloadFile() │       │                  │
     │         └──────────────┬────────────────┘       │                  │
     │                        │                        │                  │
     │         ┌──────────────▼──────────────────────┐ │                  │
     │         │  FileService.downloadFile()         │ │                  │
     │         │  1. Check if user is owner OR       │ │                  │
     │         │  2. Check if user has permission    │─┤                  │
     │         │  3. Get file metadata               │ │                  │
     │         └──────────────┬──────────────────────┘ │                  │
     │                        │                        │                  │
     │         ┌──────────────▼──────────────────────┐ │                  │
     │         │  StorageService.loadFile()          │ │                  │
     │         │  - Read from storage path           │─┼─────────────────►│
     │         │  - Return Resource                  │ │                  │
     │         └──────────────┬──────────────────────┘ │                  │
     │                        │                        │                  │
     │  200 OK                │                        │                  │
     │  Content-Disposition:  │                        │                  │
     │  attachment            │                        │                  │
     │  Binary file stream    │                        │                  │
     │◄───────────────────────┤                        │                  │
     │                        │                        │                  │
     │ Browser downloads file │                        │                  │
     │                        │                        │                  │
```

---

## Seguridad

### Arquitectura de Seguridad

```
┌─────────────────────────────────────────────────────────────┐
│                    Security Layers                           │
└─────────────────────────────────────────────────────────────┘

Layer 1: Network Security (NGINX)
┌─────────────────────────────────────────────────────────────┐
│  - Reverse proxy (hides backend)                             │
│  - Rate limiting (configurable)                              │
│  - Request size limits (100MB max)                           │
│  - SSL/TLS termination (production)                          │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
Layer 2: Authentication (JWT)
┌─────────────────────────────────────────────────────────────┐
│  JwtAuthenticationFilter                                     │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  1. Extract JWT from Authorization header           │   │
│  │  2. Validate token signature                        │   │
│  │  3. Check expiration (24 hours)                     │   │
│  │  4. Extract userId from claims                      │   │
│  │  5. Set SecurityContext                             │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
Layer 3: Authorization (Spring Security)
┌─────────────────────────────────────────────────────────────┐
│  SecurityConfig                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  Public endpoints:                                  │   │
│  │    - POST /api/auth/login                           │   │
│  │    - POST /api/auth/register                        │   │
│  │                                                      │   │
│  │  Protected endpoints:                               │   │
│  │    - ALL other /api/** (requires valid JWT)         │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
Layer 4: Business Logic Authorization
┌─────────────────────────────────────────────────────────────┐
│  Service Layer Checks                                        │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  FileService:                                       │   │
│  │    - Can only delete own files                      │   │
│  │    - Can only share own files                       │   │
│  │    - Can access file if owner OR has permission     │   │
│  │                                                      │   │
│  │  FilePermissionService:                             │   │
│  │    - Only owner can share files                     │   │
│  │    - Only owner can revoke permissions              │   │
│  │    - Cannot share with self                         │   │
│  │    - Cannot create duplicate permissions            │   │
│  │                                                      │   │
│  │  FolderService:                                     │   │
│  │    - Can only access own folders                    │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
Layer 5: Data Security
┌─────────────────────────────────────────────────────────────┐
│  - BCrypt password hashing (strength 10)                     │
│  - JWT signed with HS256 + secret key                        │
│  - SQL injection prevention (JPA Prepared Statements)        │
│  - CORS configuration (allow all origins in dev)             │
│  - Stateless sessions (no server-side session)               │
└─────────────────────────────────────────────────────────────┘
```

### JWT Token Structure

```
Header:
{
  "alg": "HS256",
  "typ": "JWT"
}

Payload (Claims):
{
  "sub": "550e8400-e29b-41d4-a716-446655440000",  # User ID
  "iat": 1699564800,                              # Issued at
  "exp": 1699651200                               # Expiration (24h)
}

Signature:
HMACSHA256(
  base64UrlEncode(header) + "." + base64UrlEncode(payload),
  secret_key
)

Full Token:
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.
eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAiLCJpYXQiOjE2OTk1NjQ4MDAsImV4cCI6MTY5OTY1MTIwMH0.
signature_hash
```

### Security Best Practices Implementadas

✅ **Implementado:**
- JWT authentication
- BCrypt password hashing (cost factor 10)
- CORS configuration
- SQL injection prevention (JPA/Hibernate)
- Permission-based access control
- Stateless sessions
- Input validation (@Valid annotations)
- Exception handling (no stack traces to client)

⚠️ **Recomendado para Producción:**
- Cambiar JWT secret key a valor robusto
- Implementar HTTPS (SSL/TLS)
- Rate limiting en NGINX
- Validación de tipos de archivo
- Escaneo de virus en archivos subidos
- Refresh tokens para renovación
- 2FA (Two-Factor Authentication)
- Audit logging
- Backup automático de datos

---

## Despliegue

### Arquitectura de Despliegue con Docker Compose

```
┌─────────────────────────────────────────────────────────────┐
│                      Host Machine                            │
│                     (Linux/MacOS/Windows)                    │
│                                                              │
│  ┌────────────────────────────────────────────────────────┐ │
│  │              Docker Compose Stack                       │ │
│  │                                                         │ │
│  │  ┌──────────────────────────────────────────────────┐  │ │
│  │  │  Container: fireshareu-nginx                     │  │ │
│  │  │  Image: nginx:alpine                             │  │ │
│  │  │  Ports: 0.0.0.0:80 -> 80                         │  │ │
│  │  │  Volumes:                                        │  │ │
│  │  │    - ./docker/nginx.conf:/etc/nginx/nginx.conf  │  │ │
│  │  │  Network: fireshareu-network                     │  │ │
│  │  └────────────────┬─────────────────────────────────┘  │ │
│  │                   │                                     │ │
│  │                   │ (proxies to)                        │ │
│  │                   ▼                                     │ │
│  │  ┌──────────────────────────────────────────────────┐  │ │
│  │  │  Container: fireshareu-backend                   │  │ │
│  │  │  Build: docker/Dockerfile (Multi-stage)          │  │ │
│  │  │  Ports: 0.0.0.0:8081 -> 8080                     │  │ │
│  │  │  Environment:                                    │  │ │
│  │  │    SPRING_PROFILES_ACTIVE=docker                 │  │ │
│  │  │  Volumes:                                        │  │ │
│  │  │    - uploads_data:/app/uploads                   │  │ │
│  │  │  Network: fireshareu-network                     │  │ │
│  │  │  Depends on: postgres (healthy)                  │  │ │
│  │  └────────────────┬─────────────────────────────────┘  │ │
│  │                   │                                     │ │
│  │                   │ (connects to)                       │ │
│  │                   ▼                                     │ │
│  │  ┌──────────────────────────────────────────────────┐  │ │
│  │  │  Container: fireshareu-postgres                  │  │ │
│  │  │  Image: postgres:15-alpine                       │  │ │
│  │  │  Ports: 0.0.0.0:5432 -> 5432                     │  │ │
│  │  │  Environment:                                    │  │ │
│  │  │    POSTGRES_DB=fireshareu                        │  │ │
│  │  │    POSTGRES_USER=fireshareu                      │  │ │
│  │  │    POSTGRES_PASSWORD=fireshareu                  │  │ │
│  │  │  Volumes:                                        │  │ │
│  │  │    - postgres_data:/var/lib/postgresql/data      │  │ │
│  │  │  Network: fireshareu-network                     │  │ │
│  │  │  Health Check: pg_isready every 10s              │  │ │
│  │  └──────────────────────────────────────────────────┘  │ │
│  │                                                         │ │
│  └─────────────────────────────────────────────────────────┘ │
│                                                              │
│  ┌─────────────────────────────────────────────────────────┐│
│  │              Docker Volumes (Persistent)                 ││
│  │  - postgres_data    (Database files)                     ││
│  │  - uploads_data     (Uploaded files)                     ││
│  └─────────────────────────────────────────────────────────┘│
│                                                              │
│  ┌─────────────────────────────────────────────────────────┐│
│  │              Docker Network                              ││
│  │  - fireshareu-network (Bridge driver)                    ││
│  │    Allows inter-container communication by name          ││
│  └─────────────────────────────────────────────────────────┘│
└──────────────────────────────────────────────────────────────┘
```

### Proceso de Build Multi-Stage (Dockerfile)

```
Stage 1: BUILD
┌─────────────────────────────────────────────────────────────┐
│  Base Image: maven:3.9.6-eclipse-temurin-17                 │
│                                                              │
│  Steps:                                                      │
│  1. WORKDIR /app                                             │
│  2. COPY pom.xml .                                           │
│  3. RUN mvn dependency:go-offline    # Cache dependencies   │
│  4. COPY src ./src                                           │
│  5. RUN mvn clean package -DskipTests                        │
│                                                              │
│  Output: /app/target/fireshareu-1.0.0.jar                    │
└─────────────────────────────────────────────────────────────┘
                          │
                          │ (copy artifact to stage 2)
                          ▼
Stage 2: RUNTIME
┌─────────────────────────────────────────────────────────────┐
│  Base Image: eclipse-temurin:17-jre-alpine  # Smaller!      │
│                                                              │
│  Steps:                                                      │
│  1. WORKDIR /app                                             │
│  2. COPY --from=build /app/target/*.jar app.jar              │
│  3. RUN mkdir -p /app/uploads                                │
│  4. EXPOSE 8080                                              │
│  5. ENTRYPOINT ["java", "-jar", "app.jar",                   │
│                 "--spring.profiles.active=docker"]           │
│                                                              │
│  Final Image Size: ~250MB (vs ~800MB single-stage)          │
└─────────────────────────────────────────────────────────────┘
```

### Flujo de Despliegue

```
Developer Machine                          Production Server
┌─────────────────┐                       ┌─────────────────┐
│                 │                       │                 │
│  1. git clone   │                       │                 │
│                 │                       │                 │
│  2. Edit code   │                       │                 │
│                 │                       │                 │
│  3. git commit  │                       │                 │
│                 │                       │                 │
│  4. git push    │──────────────────────►│ 5. git pull     │
│                 │                       │                 │
└─────────────────┘                       │ 6. docker-compose│
                                          │    up --build   │
                                          │                 │
                                          │ ┌─────────────┐ │
                                          │ │ Build Image │ │
                                          │ │ (Maven)     │ │
                                          │ └─────┬───────┘ │
                                          │       │         │
                                          │ ┌─────▼───────┐ │
                                          │ │  Start      │ │
                                          │ │ Containers  │ │
                                          │ └─────┬───────┘ │
                                          │       │         │
                                          │ ┌─────▼───────┐ │
                                          │ │ Health Check│ │
                                          │ │ PostgreSQL  │ │
                                          │ └─────┬───────┘ │
                                          │       │         │
                                          │ ┌─────▼───────┐ │
                                          │ │  Service    │ │
                                          │ │   Ready     │ │
                                          │ └─────────────┘ │
                                          │                 │
                                          └─────────────────┘
```

### Comandos de Despliegue

#### Desarrollo Local
```bash
# 1. Iniciar todos los servicios
docker-compose up --build -d

# 2. Ver logs
docker-compose logs -f backend
docker-compose logs -f postgres
docker-compose logs -f nginx

# 3. Ver estado
docker-compose ps

# 4. Detener servicios
docker-compose down

# 5. Detener y eliminar volúmenes (⚠️ BORRA DATOS)
docker-compose down -v
```

#### Producción (VM Linux)
```bash
# Opción 1: Con Docker Compose
sudo apt update
sudo apt install docker.io docker-compose
git clone <repo-url>
cd fireShareU
sudo docker-compose up -d

# Opción 2: Sin Docker (Nativo)
# Ver sección "Despliegue Nativo" más abajo
```

### Variables de Entorno

#### Desarrollo (`application.yml` profile: dev)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fireshareu
    username: postgres
    password: postgres

file:
  upload-dir: ./uploads

jwt:
  secret: fireShareU-super-secret-key-change-in-production-2024-minimum-256-bits-for-HS256-algorithm
  expiration: 86400000  # 24 hours
```

#### Docker (`application.yml` profile: docker)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://postgres:5432/fireshareu  # Container name
    username: fireshareu
    password: fireshareu

file:
  upload-dir: /app/uploads  # Container path
```

#### Producción (Recomendado)
```bash
# Usar variables de entorno en lugar de hardcode
export DB_URL=jdbc:postgresql://db-server:5432/fireshareu
export DB_USER=prod_user
export DB_PASS=strong_password_here
export JWT_SECRET=very_long_random_secret_at_least_256_bits
export UPLOAD_DIR=/var/fireshareu/uploads
```

### Despliegue Nativo (Sin Docker)

```
┌─────────────────────────────────────────────────────────────┐
│                    Linux Server (VM)                         │
│                                                              │
│  1. PostgreSQL Service                                       │
│     systemctl start postgresql                               │
│     Port: 5432                                               │
│                                                              │
│  2. Spring Boot Application                                  │
│     nohup java -jar fireshareu.jar &                         │
│     Port: 8080                                               │
│                                                              │
│  3. NGINX Service                                            │
│     systemctl start nginx                                    │
│     Port: 80/443                                             │
│                                                              │
│  4. Frontend Server                                          │
│     python3 -m http.server 3000                              │
│     Port: 3000                                               │
└─────────────────────────────────────────────────────────────┘
```

Configuración NGINX para producción (`/etc/nginx/sites-available/fireshareu`):
```nginx
server {
    listen 80;
    server_name your-domain.com;

    # Redirect to HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;

    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;

    # Frontend
    location / {
        proxy_pass http://localhost:3000;
    }

    # Backend API
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        client_max_body_size 100M;
    }
}
```

---

## Infraestructura

### Red de Contenedores (Docker Network)

```
┌─────────────────────────────────────────────────────────────┐
│           Docker Network: fireshareu-network                 │
│                    Type: Bridge                              │
│                                                              │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐  │
│  │   nginx      │───►│   backend    │───►│  postgres    │  │
│  │ 172.18.0.2   │    │ 172.18.0.3   │    │ 172.18.0.4   │  │
│  └──────────────┘    └──────────────┘    └──────────────┘  │
│                                                              │
│  DNS Resolution:                                             │
│    nginx      -> 172.18.0.2                                  │
│    backend    -> 172.18.0.3                                  │
│    postgres   -> 172.18.0.4                                  │
│                                                              │
│  Comunicación:                                               │
│    nginx puede hacer: http://backend:8080                    │
│    backend puede hacer: jdbc:postgresql://postgres:5432     │
└─────────────────────────────────────────────────────────────┘
```

### Volúmenes Persistentes

```
Host Filesystem                     Docker Volumes
┌─────────────────┐                ┌─────────────────────┐
│                 │                │  postgres_data      │
│ /var/lib/docker/│                │                     │
│   volumes/      │                │  /var/lib/          │
│                 │                │  postgresql/data/   │
│   ├─ postgres_  │◄──────────────►│                     │
│   │  data/      │                │  - Tables           │
│   │             │                │  - Indexes          │
│   │             │                │  - WAL logs         │
│   │             │                │                     │
│   └─ uploads_   │                └─────────────────────┘
│      data/      │                ┌─────────────────────┐
│                 │                │  uploads_data       │
│                 │◄──────────────►│                     │
│                 │                │  /app/uploads/      │
│                 │                │                     │
│                 │                │  - UUID files       │
│                 │                │                     │
└─────────────────┘                └─────────────────────┘

Persistence:
  - Volumes survive container restarts
  - Volumes survive container deletion
  - Must explicitly delete with: docker-compose down -v
```

### Health Checks

```
PostgreSQL Health Check:
┌─────────────────────────────────────────────────────────────┐
│  Test: pg_isready -U fireshareu                              │
│  Interval: 10s                                               │
│  Timeout: 5s                                                 │
│  Retries: 5                                                  │
│                                                              │
│  Flow:                                                       │
│  1. Container starts                                         │
│  2. Wait 10s                                                 │
│  3. Run pg_isready                                           │
│  4. If fails, retry up to 5 times                            │
│  5. Mark as healthy when succeeds                            │
│                                                              │
│  Backend waits for:                                          │
│    depends_on:                                               │
│      postgres:                                               │
│        condition: service_healthy                            │
└─────────────────────────────────────────────────────────────┘
```

---

## Escalabilidad y Rendimiento

### Optimizaciones Actuales

#### 1. Multi-Stage Docker Build
- Imagen final: ~250MB (vs ~800MB)
- Build cache de dependencias Maven
- Solo JRE en runtime (no JDK completo)

#### 2. Database
- Índices en foreign keys
- Connection pooling (HikariCP - default Spring Boot)
- Lazy loading de relaciones JPA (`FetchType.LAZY`)
- Prepared statements (previene SQL injection + performance)

#### 3. File Storage
- Archivos fuera de base de datos
- Streaming de archivos (no carga todo en memoria)
- UUID naming (evita colisiones)

#### 4. API
- Stateless JWT (no sesiones en servidor)
- CORS habilitado
- Compression (NGINX)

### Escalabilidad Horizontal (Futuro)

```
Load Balancer (NGINX)
         │
    ┌────┴────┬─────────┬─────────┐
    ▼         ▼         ▼         ▼
Backend-1 Backend-2 Backend-3 Backend-N
    │         │         │         │
    └─────────┴─────────┴─────────┘
              │
              ▼
         PostgreSQL
         (Single)
              │
              ▼
      Shared Storage
      (NFS/S3/GCS)
```

Cambios necesarios:
1. **Load Balancer:** NGINX upstream con múltiples backends
2. **Shared Storage:** Reemplazar volumen local con NFS/S3
3. **Database:** PostgreSQL replicación (master-slave)
4. **Session:** Ya stateless (JWT) ✅
5. **Cache:** Agregar Redis para metadata

### Monitoreo

```
┌─────────────────────────────────────────────────────────────┐
│                     Monitoring Stack                         │
│                                                              │
│  Application Metrics:                                        │
│    - Spring Boot Actuator (/actuator/health)                │
│    - Custom metrics (file uploads, downloads)                │
│                                                              │
│  Infrastructure Metrics:                                     │
│    - Docker stats (CPU, Memory, Network)                     │
│    - NGINX access logs                                       │
│    - PostgreSQL query logs                                   │
│                                                              │
│  Future Integration:                                         │
│    - Prometheus (metrics collection)                         │
│    - Grafana (dashboards)                                    │
│    - ELK Stack (logs aggregation)                            │
└─────────────────────────────────────────────────────────────┘
```

### Límites y Configuración

| Resource | Limit | Configurable |
|----------|-------|--------------|
| File Upload Size | 100MB | `spring.servlet.multipart.max-file-size` |
| Request Size | 100MB | `spring.servlet.multipart.max-request-size` |
| NGINX Client Body | 100MB | `client_max_body_size` |
| JWT Expiration | 24 hours | `jwt.expiration` |
| PostgreSQL Connections | 100 (default) | `spring.datasource.hikari.maximum-pool-size` |

---

## Apéndice

### Comandos Útiles

#### Docker
```bash
# Ver logs en tiempo real
docker-compose logs -f

# Reiniciar un servicio
docker-compose restart backend

# Ejecutar comando en contenedor
docker-compose exec backend bash
docker-compose exec postgres psql -U fireshareu

# Limpiar todo (⚠️ BORRA DATOS)
docker-compose down -v
docker system prune -a
```

#### Base de Datos
```bash
# Conectar a PostgreSQL
docker-compose exec postgres psql -U fireshareu -d fireshareu

# Listar tablas
\dt

# Ver esquema de tabla
\d users

# Query de ejemplo
SELECT u.email, COUNT(f.id) as file_count
FROM users u
LEFT JOIN files f ON u.id = f.owner_id
GROUP BY u.email;
```

#### Backend
```bash
# Compilar sin Docker
mvn clean package

# Ejecutar localmente
java -jar target/fireshareu-1.0.0.jar

# Con perfil específico
java -jar target/fireshareu-1.0.0.jar --spring.profiles.active=dev
```

### Troubleshooting

#### Error: "Connection refused" a PostgreSQL
```bash
# 1. Verificar que PostgreSQL está corriendo
docker-compose ps

# 2. Ver logs de PostgreSQL
docker-compose logs postgres

# 3. Esperar a que health check pase
docker-compose up --wait
```

#### Error: "Port 80 already in use"
```bash
# Opción 1: Cambiar puerto en docker-compose.yml
ports:
  - "8000:80"

# Opción 2: Detener servicio que usa puerto 80
sudo systemctl stop apache2
```

#### Error: "Cannot upload file"
```bash
# Verificar permisos del directorio
ls -la uploads/

# Arreglar permisos
chmod -R 755 uploads/
```

---

## Glosario

| Término | Definición |
|---------|-----------|
| **JWT** | JSON Web Token - Token de autenticación firmado |
| **BCrypt** | Algoritmo de hashing para passwords |
| **JPA** | Java Persistence API - ORM estándar de Java |
| **ORM** | Object-Relational Mapping - Mapeo objeto-relacional |
| **CORS** | Cross-Origin Resource Sharing |
| **DTO** | Data Transfer Object - Objeto para transferir datos |
| **UUID** | Universally Unique Identifier |
| **Multi-stage Build** | Dockerfile con múltiples etapas de build |
| **Lazy Loading** | Carga diferida de relaciones JPA |
| **Health Check** | Verificación de salud de servicios |
| **Reverse Proxy** | Servidor que redirige peticiones a backend |

---

**Última actualización:** 2025-11-15
**Versión:** 1.0.0
**Autor:** fireShareU Development Team
