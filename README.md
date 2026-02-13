# 📚 Repasito - Microservicios Quarkus

Sistema de microservicios para gestión de clientes, préstamos y pagos.

## 🚀 Inicio Rápido

### 1. Requisitos
- Docker y Docker Compose
- Java 21
- Gradle
- PostgreSQL 15 (o usar contenedor)

### 2. Levantamiento

```bash
# Iniciar infraestructura (Consul, Traefik, PostgreSQL)
docker-compose up -d

# En 3 terminales diferentes, ejecutar cada módulo
cd clientes  && ./gradlew quarkusDev   # Puerto 8010
cd prestamos && ./gradlew quarkusDev   # Puerto 8020
cd pagos     && ./gradlew quarkusDev   # Puerto 8030
```

### 3. Acceso a Servicios

```bash
# Via Traefik (Recomendado)
curl http://localhost/clientes
curl http://localhost/prestamos
curl http://localhost/pagos

# Acceso Directo
curl http://localhost:8010/clientes
curl http://localhost:8020/prestamos
curl http://localhost:8030/pagos
```

---

## 📖 Documentación

- **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** - Guía rápida de inicio ⭐ **EMPEZAR AQUÍ**
- **[DOCUMENTATION_INDEX.md](DOCUMENTATION_INDEX.md)** - Índice completo de toda la documentación
- **[CONSUL_TRAEFIK_SETUP.md](CONSUL_TRAEFIK_SETUP.md)** - Configuración detallada
- **[TRAEFIK_YAML_CONFIG.md](TRAEFIK_YAML_CONFIG.md)** - Configuración de Traefik
- **[EXAMPLES_CURL.md](EXAMPLES_CURL.md)** - Ejemplos de prueba con curl

---

## 🏗️ Arquitectura

```
┌─────────────────────────────────────────┐
│         Cliente HTTP (Puerto 80)        │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│    Traefik (Reverse Proxy + LB)        │
│   - PathPrefix(/clientes) → 8010       │
│   - PathPrefix(/prestamos) → 8020      │
│   - PathPrefix(/pagos) → 8030          │
└──────┬──────────┬──────────┬────────────┘
       │          │          │
   ┌───▼───┐  ┌───▼───┐  ┌──▼────┐
   │Cliente│  │Préstam│  │ Pagos │
   │Service│  │ Service  │Service│
   │ :8010 │  │ :8020 │  │ :8030 │
   └───┬───┘  └───┬───┘  └──┬────┘
       │          │          │
       └──────────┼──────────┘
                  │
           ┌──────▼──────┐
           │ PostgreSQL  │
           │   :5432     │
           └─────────────┘
                  │
           ┌──────▼──────┐
           │   Consul    │
           │   :8500 UI  │
           └─────────────┘
```

---

## 🔗 Componentes

### Servicios Quarkus

| Servicio | Puerto | Ruta | Funcionalidad |
|----------|--------|------|--------------|
| **Clientes** | 8010 | /clientes | Gestión de clientes |
| **Préstamos** | 8020 | /prestamos | Gestión de préstamos (referencia a clientes) |
| **Pagos** | 8030 | /pagos | Gestión de pagos (referencia a préstamos) |

### Infraestructura

| Componente | Puerto | Función |
|-----------|--------|---------|
| **Traefik** | 80, 8080 | Reverse Proxy + Dashboard |
| **Consul** | 8500, 8600 | Service Discovery |
| **PostgreSQL** | 5432 | Base de Datos |

---

## 📊 Dashboards

- **Traefik:** http://localhost:8080
- **Consul:** http://localhost:8500
- **Clientes Dev UI:** http://localhost:8010/q/dev
- **Préstamos Dev UI:** http://localhost:8020/q/dev
- **Pagos Dev UI:** http://localhost:8030/q/dev

---

## 🔄 Relaciones entre Servicios

```
Cliente (8010)
    ↓ (referencia clienteId)
Préstamo (8020) [Llama a ClienteClient]
    ↓ (referencia prestamoId)
Pago (8030) [Llama a PrestamoClient]
```

---

## 📁 Estructura de Carpetas

```
repasito/
├── clientes/           # Microservicio 1
├── prestamos/          # Microservicio 2  
├── pagos/             # Microservicio 3
│
├── traefik.yml        # Configuración Traefik (routers, services, middlewares)
├── docker-compose.yml # Infraestructura
├── docker-compose.prod.yml # Con servicios Quarkus
│
├── DOCUMENTATION_INDEX.md  # Índice de docs
├── QUICK_REFERENCE.md      # Guía rápida
├── EXAMPLES_CURL.md        # Ejemplos de prueba
├── CONSUL_TRAEFIK_SETUP.md # Configuración
└── TRAEFIK_YAML_CONFIG.md  # Traefik YAML
```

---

## 🎯 Endpoints

### CRUD de Clientes
```bash
GET    /clientes         # Listar todos
POST   /clientes         # Crear
GET    /clientes/{id}    # Obtener por ID
PUT    /clientes/{id}    # Actualizar
DELETE /clientes/{id}    # Eliminar
```

### CRUD de Préstamos
```bash
GET    /prestamos                    # Listar todos
POST   /prestamos                    # Crear
GET    /prestamos/{id}               # Obtener por ID
GET    /prestamos/cliente/{clienteId} # Por cliente
PUT    /prestamos/{id}               # Actualizar
DELETE /prestamos/{id}               # Eliminar
```

### CRUD de Pagos
```bash
GET    /pagos                        # Listar todos
POST   /pagos                        # Crear
GET    /pagos/{id}                   # Obtener por ID
GET    /pagos/prestamo/{prestamoId}  # Por préstamo
PUT    /pagos/{id}                   # Actualizar
DELETE /pagos/{id}                   # Eliminar
```

### Health Checks
```bash
GET /q/health           # Health de cada servicio
```

---

## 🛠️ Desarrollo

### Ejecutar un módulo
```bash
cd clientes
./gradlew quarkusDev
```

### Compilar todo
```bash
./gradlew build
```

### Detener servicios
```bash
docker-compose down
# Ctrl+C en cada terminal de Quarkus
```

---

## 🐳 Docker

### Opción 1: Desarrollo (Recomendado)
Solo infraestructura en Docker, servicios en host:
```bash
docker-compose up -d
./gradlew quarkusDev  # En cada módulo
```

### Opción 2: Producción
Todos los servicios en contenedores:
```bash
docker-compose -f docker-compose.prod.yml up -d --build
```

---

## 🔑 Variables de Entorno

PostgreSQL:
- **Usuario:** postgres
- **Contraseña:** jhonuce
- **BD:** books-db
- **Puerto:** 5432

Consul:
- **Host:** 127.0.0.1
- **Puerto:** 8500

---

## 📊 Base de Datos

Migraciones SQL automáticas via Flyway:

```sql
clientes {id, cedula, email}
  ↓ (cliente_id)
prestamos {id, monto_total, tasa_interes, cliente_id}
  ↓ (prestamo_id)
pagos {id, fecha_pago, monto_pago, prestamo_id}
```

---

## 🧪 Testing

Ver [EXAMPLES_CURL.md](EXAMPLES_CURL.md) para ejemplos de curl.

```bash
# Ejemplo: Crear un cliente
curl -X POST http://localhost/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "cedula": "1234567890",
    "email": "cliente@example.com"
  }'
```

---

## 🔍 Troubleshooting

### ¿Los servicios no aparecen en Consul?
- Verifica: `curl http://localhost:8500/v1/catalog/services`
- Revisa logs: `docker logs consul-server`

### ¿Traefik no enruta correctamente?
- Abre Dashboard: http://localhost:8080
- Verifica routers y servicios
- Revisa logs: `docker logs traefik-proxy`

### ¿Conexión a PostgreSQL falla?
- Verifica: `docker ps | grep postgres`
- Conecta directamente: `psql -h localhost -U postgres`

---

## 📚 Tecnologías

- **Quarkus 3.31.3** - Framework Java
- **Java 21** - Lenguaje
- **Hibernate ORM + Panache** - ORM
- **PostgreSQL** - Base de Datos
- **Consul** - Service Discovery
- **Traefik** - Reverse Proxy
- **Flyway** - Migraciones SQL
- **Gradle** - Build Tool

---

## 📖 Más Información

- [Sitio oficial de Quarkus](https://quarkus.io/)
- [Documentación de Consul](https://www.consul.io/docs)
- [Documentación de Traefik](https://doc.traefik.io/)

---

## 📝 Notas

- Todos los servicios se registran automáticamente en Consul
- Traefik lee `traefik.yml` automáticamente
- Las migraciones Flyway se ejecutan al iniciar cada servicio
- Los health checks se validan cada 10 segundos

---

**Versión:** 1.0-SNAPSHOT  
**Última actualización:** 2026-02-12  
**Estado:** ✅ Desarrollo Activo
