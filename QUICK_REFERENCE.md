## RESUMEN - Configuración Consul y Traefik

### ✅ Archivos Creados

#### Configuración Docker
- `docker-compose.yml` - Servicios básicos (Consul, Traefik, PostgreSQL)
- `docker-compose.full.yml` - Incluye contenedores de los servicios Quarkus
- `docker-compose.prod.yml` - Producción con build automático

#### Configuración Traefik
- `traefik.yml` - Routers, Services, Middlewares en formato YAML

#### Documentación
- [CONSUL_TRAEFIK_SETUP.md](CONSUL_TRAEFIK_SETUP.md) - Guía completa
- [TRAEFIK_YAML_CONFIG.md](TRAEFIK_YAML_CONFIG.md) - Documentación Traefik YAML
- [QUICK_REFERENCE.md](QUICK_REFERENCE.md) - Esta referencia rápida

#### Clases Java (config/)
- `ConsulConfig.java` - En cada módulo (clientes, prestamos, pagos)
- `FlywayConfig.java` - En cada módulo

#### Configuración Actualizada (application.properties)
- `clientes/src/main/resources/application.properties`
- `prestamos/src/main/resources/application.properties`
- `pagos/src/main/resources/application.properties`

---

## 🚀 Levantamiento Rápido

### 1. Iniciar infraestructura (sin servicios Quarkus)
```bash
cd repasito
docker-compose up -d
```

**Alternativa:** Si quieres que Docker build y corra los servicios:
```bash
# Con servicios Quarkus en contenedores
docker-compose -f docker-compose.prod.yml up -d

# O si prefieres modo manual con builds
docker-compose -f docker-compose.full.yml up -d
```

### 2. Opción A: Ejecutar módulos en host (Desarrollo)
```bash
# Terminal 1 - Clientes (8010)
cd clientes
./gradlew quarkusDev

# Terminal 2 - Préstamos (8020)
cd prestamos
./gradlew quarkusDev

# Terminal 3 - Pagos (8030)
cd pagos
./gradlew quarkusDev
```

### 2. Opción B: Ejecutar en contenedores (Producción)
```bash
# Con docker-compose.prod.yml que tiene build automático
docker-compose -f docker-compose.prod.yml up -d
```

---

## 📊 Dashboards y Accesos

| Componente | URL | Credenciales |
|-----------|-----|--------------|
| **Consul UI** | http://localhost:8500 | - |
| **Traefik Dashboard** | http://localhost:8080 | - |
| **PostgreSQL** | localhost:5432 | postgres / jhonuce |

---

## 🔗 Endpoints de Servicios

### Direct (Sin Traefik)
```
Clientes:   http://localhost:8010/clientes
Préstamos:  http://localhost:8020/prestamos
Pagos:      http://localhost:8030/pagos
```

### Via Traefik (Producción)
```
Clientes:   http://localhost/clientes
Préstamos:  http://localhost/prestamos
Pagos:      http://localhost/pagos
```

### Health Checks
```
http://localhost:8010/q/health (clientes)
http://localhost:8020/q/health (prestamos)
http://localhost:8030/q/health (pagos)
```

---

## 🔧 Configuración Clave en application.properties

### Consul Service Discovery
```properties
# Registro en Consul
quarkus.application.name=<service-name>
quarkus.consul.enabled=true
quarkus.consul.host=127.0.0.1
quarkus.consul.port=8500

# Smallrye Stork (descubrimiento)
quarkus.stork.<service>.service-discovery.type=consul
quarkus.stork.<service>.service-discovery.consul-host=127.0.0.1
quarkus.stork.<service>.service-discovery.consul-port=8500
```

### Traefik Docker Labels
```properties
quarkus.container-image.labels."traefik.enable"=true
quarkus.container-image.labels."traefik.http.routers.<service>.rule"=...
quarkus.container-image.labels."traefik.http.services.<service>.loadbalancer.server.port"=...
```

## 📄 Archivo traefik.yml

El archivo `traefik.yml` contiene la configuración completa para Traefik:

### Estructura
```yaml
http:
  routers:          # Enrutamiento (PathPrefix)
  services:         # Load Balancer (servidores backend)
  middlewares:      # Procesamiento de solicitudes (stripPrefix, etc)
```

### Flujo de una solicitud
```
GET http://localhost/clientes/usuarios
    ↓
Traefik detecta PathPrefix `/clientes` (router: route-clientes)
    ↓
Envía a service-clientes (localhost:8010)
    ↓
Middleware clientes-stripprefix elimina `/clientes`
    ↓
GET http://localhost:8010/usuarios (enviado al servicio real)
```

### Load Balancing en traefik.yml
```yaml
services:
  service-clientes:
    loadBalancer:
      servers:
        - url: "http://instance-1:8010"
        - url: "http://instance-2:8011"
        - url: "http://instance-3:8012"
```

---

## 📝 Cambios por Módulo

### Clientes (Puerto 8010)
- ✅ ConsulConfig.java
- ✅ TraefikConfig.java
- ✅ application.properties con Consul + Traefik

### Préstamos (Puerto 8020)
- ✅ ConsulConfig.java
- ✅ TraefikConfig.java
- ✅ ClienteClient.java (comentarios de cómo usar Stork)
- ✅ application.properties con Consul + Traefik

### Pagos (Puerto 8030)
- ✅ ConsulConfig.java
- ✅ TraefikConfig.java
- ✅ PrestamoClient.java (comentarios de cómo usar Stork)
- ✅ application.properties con Consul + Traefik

---

## 🔄 Flujo de Comunicación

```
Cliente HTTP
    ↓
Traefik (80) → PathPrefix basado en ruta
    ↓
Servicio Quarkus (8010/8020/8030)
    ↓
Llama a otros servicios via ClienteClient/PrestamoClient
    ↓
Descubrimiento via Consul (Stork) - OPCIONAL
    ↓
Respuesta JSON
```

---

## ⚙️ Opcional: Usar Stork para Service Discovery

Para usar descubrimiento automático en Consul en lugar de URLs hardcodeadas:

1. En `prestamos/src/main/java/uce/edu/servicios/ClienteClient.java`:
   - Cambia: `@RegisterRestClient(baseUri = "stork://clientes-service")`

2. En `pagos/src/main/java/uce/edu/servicios/PrestamoClient.java`:
   - Cambia: `@RegisterRestClient(baseUri = "stork://prestamos-service")`

Esta configuración ya está en `application.properties`.

---

## � Cambiar Configuración de Traefik

### Opción 1: Archivo YAML (Recomendado - Actual)
- Archivo: `traefik.yml`
- Forma: Centralizada
- Ideal para: Desarrollo y Producción

Editar:
```bash
# Edita traefik.yml
vim traefik.yml

# Traefik recarga automáticamente
```

### Opción 2: Docker Labels (Alternativa)
En `docker-compose.prod.yml`, los servicios tienen labels:
```yaml
labels:
  - "traefik.enable=true"
  - "traefik.http.routers.clientes.rule=PathPrefix(`/clientes`)"
```

**Cambiar de YAML a Labels:**
1. Edita docker-compose
2. Elimina `--providers.file.filename=/traefik.yml` del comando traefik
3. Recompila servicios

---

## 🛑 Parar Servicios

```bash
# Docker
docker-compose down
# O si usas docker-compose.prod.yml
docker-compose -f docker-compose.prod.yml down

# Quarkus Dev (Ctrl+C en cada terminal)
```

---

## 📚 Documentación Útil

- [Consul Documentation](https://www.consul.io/docs)
- [Traefik Documentation](https://doc.traefik.io/)
- [Traefik File Provider YAML](https://doc.traefik.io/traefik/providers/file/)
- [Quarkus Service Discovery](https://quarkus.io/guides/stork)
- [Quarkus Consul](https://quarkus.io/guides/consul)
