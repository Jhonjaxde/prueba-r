# 📚 Índice de Documentación - Repasito

## Documentación General del Proyecto

### 🚀 [QUICK_REFERENCE.md](QUICK_REFERENCE.md)
**Guía rápida para empezar**
- Levantamiento de servicios (desarrollo vs producción)
- Endpoints disponibles
- Dashboards y accesos
- Troubleshooting rápido

### 🔧 [CONSUL_TRAEFIK_SETUP.md](CONSUL_TRAEFIK_SETUP.md)
**Configuración completa de Consul y Traefik**
- Descripción de componentes
- Service discovery con Consul
- Reverse proxy con Traefik
- Endpoints de servicios
- Health checks
- Service discovery manual

### 📄 [TRAEFIK_YAML_CONFIG.md](TRAEFIK_YAML_CONFIG.md)
**File provider YAML de Traefik**
- Estructura del archivo `traefik.yml`
- Routers, Services y Middlewares
- Flujo de solicitudes
- Load balancing
- Ventajas vs Docker Labels
- Ejemplos de extensiones (HTTPS, Health Checks, Rate Limiting)

### 🧪 [EXAMPLES_CURL.md](EXAMPLES_CURL.md)
**Ejemplos de prueba con curl**
- Endpoints de cada servicio
- Crear, leer, actualizar, eliminar (CRUD)
- Health checks
- Script de test automático
- Postman collection
- Debugging

---

## Archivos de Configuración

### Docker
- **docker-compose.yml** - Infraestructura básica (Consul, Traefik, PostgreSQL)
- **docker-compose.full.yml** - Con servicios Quarkus comentados
- **docker-compose.prod.yml** - Versión lista para producción con build automático

### Traefik
- **traefik.yml** - Configuración HTTP (routers, services, middlewares)

---

## Estructura del Proyecto

```
repasito/
├── clientes/             (Microservicio - Puerto 8010)
│   ├── src/main/java/uce/edu/
│   │   ├── rest/         → REST Endpoints
│   │   ├── db/           → Entidades JPA
│   │   ├── dto/          → DTOs
│   │   ├── repo/         → Repositories Panache
│   │   ├── servicios/    → Lógica de negocio
│   │   ├── config/       → Configuración (Consul, Flyway)
│   │   └── health/       → Health checks
│   ├── src/main/resources/
│   │   ├── application.properties  → Config Quarkus
│   │   └── db/migration/           → Scripts SQL Flyway
│   └── build.gradle.kts
│
├── prestamos/            (Microservicio - Puerto 8020)
│   ├── src/main/java/uce/edu/
│   │   ├── rest/
│   │   ├── db/
│   │   ├── dto/
│   │   ├── repo/
│   │   ├── servicios/    → Con ClienteClient (REST Client)
│   │   ├── config/
│   │   └── health/
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/
│   └── build.gradle.kts
│
├── pagos/                (Microservicio - Puerto 8030)
│   ├── src/main/java/uce/edu/
│   │   ├── rest/
│   │   ├── db/
│   │   ├── dto/
│   │   ├── repo/
│   │   ├── servicios/    → Con PrestamoClient (REST Client)
│   │   ├── config/
│   │   └── health/
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/
│   └── build.gradle.kts
│
├── docker-compose.yml
├── docker-compose.full.yml
├── docker-compose.prod.yml
├── traefik.yml
│
├── QUICK_REFERENCE.md              ← Empeza aquí
├── CONSUL_TRAEFIK_SETUP.md
├── TRAEFIK_YAML_CONFIG.md
├── EXAMPLES_CURL.md
├── DOCUMENTATION_INDEX.md           ← Este archivo
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🎯 Cómo Empezar

1. **Lee primero:** [QUICK_REFERENCE.md](QUICK_REFERENCE.md)
2. **Levanta servicios:** docker-compose up -d
3. **Prueba endpoints:** [EXAMPLES_CURL.md](EXAMPLES_CURL.md)
4. **Entiende la arquitectura:** [CONSUL_TRAEFIK_SETUP.md](CONSUL_TRAEFIK_SETUP.md)
5. **Personaliza Traefik:** [TRAEFIK_YAML_CONFIG.md](TRAEFIK_YAML_CONFIG.md)

---

## 🔄 Flujo de Datos

```
Cliente HTTP
    ↓
Traefik (localhost:80)
    ├─ PathPrefix(/clientes)  → Clientes (8010)
    ├─ PathPrefix(/prestamos) → Préstamos (8020)
    └─ PathPrefix(/pagos)     → Pagos (8030)
    ↓
Microservicio Quarkus
    ├─ Procesa solicitud
    ├─ Accede a PostgreSQL
    └─ Responde JSON
    ↓
Consul (Service Discovery)
    └─ Registra servicio, health checks
```

---

## 📊 Componentes

| Componente | Puerto | Función | Dashboard |
|-----------|--------|---------|-----------|
| **Traefik** | 80, 8080 | Reverse Proxy | http://localhost:8080 |
| **Consul** | 8500, 8600 | Service Discovery | http://localhost:8500 |
| **PostgreSQL** | 5432 | Base de Datos | pgAdmin (opcional) |
| **Clientes** | 8010 | API REST | /q/health |
| **Préstamos** | 8020 | API REST | /q/health |
| **Pagos** | 8030 | API REST | /q/health |

---

## 🐳 Docker Compose Variants

### `docker-compose.yml` (Recomendado para Desarrollo)
- Solo infraestructura (Consul, Traefik, PostgreSQL)
- Ejecutas servicios Quarkus en tu máquina con `./gradlew quarkusDev`
- Más rápido para desarrollo iterativo

### `docker-compose.full.yml` (Alternativa)
- Servicios Quarkus comentados
- Descomenta para agregar servicios a Docker

### `docker-compose.prod.yml` (Para Producción)
- Build automático de imágenes Docker
- Todos los servicios en contenedores
- Health checks configurados
- Labels de Traefik automáticos

**Uso:**
```bash
# Desarrollo
docker-compose up -d

# Producción con build automático
docker-compose -f docker-compose.prod.yml up -d --build
```

---

## 🔗 Endpoints por Módulo

### Clientes (8010)
| Método | Ruta | Descripción |
|--------|------|-----------|
| GET | /clientes | Listar todos |
| GET | /clientes/{id} | Obtener por ID |
| POST | /clientes | Crear |
| PUT | /clientes/{id} | Actualizar |
| DELETE | /clientes/{id} | Eliminar |
| GET | /q/health | Health check |

### Préstamos (8020)
| Método | Ruta | Descripción |
|--------|------|-----------|
| GET | /prestamos | Listar todos |
| GET | /prestamos/{id} | Obtener por ID |
| GET | /prestamos/cliente/{clienteId} | Por cliente |
| POST | /prestamos | Crear |
| PUT | /prestamos/{id} | Actualizar |
| DELETE | /prestamos/{id} | Eliminar |
| GET | /q/health | Health check |

### Pagos (8030)
| Método | Ruta | Descripción |
|--------|------|-----------|
| GET | /pagos | Listar todos |
| GET | /pagos/{id} | Obtener por ID |
| GET | /pagos/prestamo/{prestamoId} | Por préstamo |
| POST | /pagos | Crear |
| PUT | /pagos/{id} | Actualizar |
| DELETE | /pagos/{id} | Eliminar |
| GET | /q/health | Health check |

---

## 🛠️ Tecnologías

- **Framework:** Quarkus 3.31.3 (Java 21)
- **ORM:** Hibernate ORM + Panache
- **Base de Datos:** PostgreSQL 15
- **Service Discovery:** Consul + Smallrye Stork
- **Reverse Proxy:** Traefik v2
- **Migrations:** Flyway
- **Build:** Gradle
- **Logging:** SLF4J
- **Annotations:** Lombok

---

## 📝 Notas Importantes

1. **Consul:** Se registra automáticamente al iniciar cada servicio
2. **Traefik:** Lee configuración de `traefik.yml` automáticamente
3. **Health Checks:** Quarkus expone `/q/health` automáticamente
4. **Flyway:** Las migraciones SQL se ejecutan al iniciar el servicio
5. **Load Balancing:** Traefik distribuye automáticamente en `traefik.yml`

---

## ❓ Preguntas Frecuentes

**¿Cómo cambio el puerto de un servicio?**
- Edita `application.properties` → `quarkus.http.port=XXXX`
- Actualiza `traefik.yml` con el nuevo puerto

**¿Cómo agrego un nuevo servicio?**
- Crea nueva carpeta en `repasito/nuevo-modulo`
- Copia estructura de `clientes`
- Añade entrada en `settings.gradle.kts`
- Configura `traefik.yml`

**¿Cómo veo los logs?**
- `docker logs consul-server -f`
- `docker logs traefik-proxy -f`
- En terminal Quarkus: Ctrl+C para ver logs completos

**¿Cómo escalamos los servicios?**
- En `traefik.yml`: Añade más URLs en `servers:`
- Docker Compose: Usa `docker-compose up -d --scale clientes=3`

**¿Cuál es la relación entre módulos?**
```
Clientes (sin dependencias)
    ↓ (referencia)
Préstamos (llama a Clientes vía REST Client)
    ↓ (referencia)
Pagos (llama a Préstamos vía REST Client)
```

---

## 📞 Contacto y Soporte

Para problemas:
1. Revisa los logs: `docker logs <servicio>`
2. Verifica Traefik Dashboard: http://localhost:8080
3. Consul UI: http://localhost:8500

---

**Última actualización:** 2026-02-12
**Versión:** 1.0-SNAPSHOT
