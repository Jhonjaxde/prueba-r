# Configuración Consul y Traefik

## Descripción

Este proyecto utiliza **Consul** para service discovery y **Traefik** como reverse proxy/load balancer en una arquitectura de microservicios.

## Componentes

### Consul (Service Discovery)
- **Puerto**: 8500 (HTTP API)
- **Puerto**: 8600 (DNS)
- Registro automático de servicios desde Quarkus
- Health checks cada 10 segundos en `/q/health`

### Traefik (Reverse Proxy)
- **Puerto**: 80 (HTTP)
- **Puerto**: 8080 (Dashboard)
- Enrutamiento basado en PathPrefix
- Balanceo de carga automático

### Servicios Registrados

| Servicio | Nombre Consul | Puerto | Traefik Rule |
|----------|---------------|--------|--------------|
| Clientes | clientes-service | 8010 | PathPrefix(`/clientes`) |
| Préstamos | prestamos-service | 8020 | PathPrefix(`/prestamos`) |
| Pagos | pagos-service | 8030 | PathPrefix(`/pagos`) |

## Requisitos

- Docker y Docker Compose
- PostgreSQL 15 (o usar el contenedor en docker-compose.yml)
- Java 21
- Gradle

## Levantamiento del Entorno

### 1. Iniciar Consul, Traefik y PostgreSQL

```bash
cd repasito
docker-compose up -d
```

Verifica que los servicios estén corriendo:
- Consul UI: http://localhost:8500
- Traefik Dashboard: http://localhost:8080
- PostgreSQL: localhost:5432

### 2. Compilar y ejecutar cada módulo

```bash
# Módulo clientes (puerto 8010)
cd clientes
./gradlew quarkusDev

# En otra terminal - Módulo prestamos (puerto 8020)
cd prestamos
./gradlew quarkusDev

# En otra terminal - Módulo pagos (puerto 8030)
cd pagos
./gradlew quarkusDev
```

## Configuración Clave

### Consul Registration (application.properties)
```properties
quarkus.application.name=<service-name>
quarkus.consul.enabled=true
quarkus.consul.host=127.0.0.1
quarkus.consul.port=8500
quarkus.consul.register-health-check=true
quarkus.consul.health-check-path=/q/health
quarkus.consul.health-check-interval=10s
```

### Smallrye Stork Service Discovery (application.properties)
```properties
quarkus.stork.<service-name>.service-discovery.type=consul
quarkus.stork.<service-name>.service-discovery.consul-host=127.0.0.1
quarkus.stork.<service-name>.service-discovery.consul-port=8500
```

### Traefik Labels (application.properties)
```properties
quarkus.container-image.labels."traefik.enable"=true
quarkus.container-image.labels."traefik.http.routers.<service>.rule"=...
quarkus.container-image.labels."traefik.http.services.<service>.loadbalancer.server.port"=...
```

## Endpoints

### A través de Traefik (Recomendado en producción)
```bash
# Clientes
curl http://localhost/clientes

# Préstamos
curl http://localhost/prestamos

# Pagos
curl http://localhost/pagos
```

### Acceso Directo a Servicios
```bash
# Clientes (8010)
curl http://localhost:8010/clientes

# Préstamos (8020)
curl http://localhost:8020/prestamos

# Pagos (8030)
curl http://localhost:8030/pagos
```

## Health Checks

```bash
# Health de clientes
curl http://localhost:8010/q/health

# Health de prestamos
curl http://localhost:8020/q/health

# Health de pagos
curl http://localhost:8030/q/health
```

## Service Discovery

Los clientes REST en cada módulo descubren automáticamente los servicios a través de Consul:

- **PrestamoClient** descubre `prestamos-service` en Consul
- **PagoClient** descubre `pagos-service` en Consul

## Logs

Para ver logs de configuración de Consul y Traefik:

```bash
# En cada módulo verás mensajes como:
# === Consul Configuration Initialized ===
# === Traefik Configuration Initialized ===
```

## Parar el Entorno

```bash
# Para Docker Compose
docker-compose down

# Para los servicios Quarkus
# Presiona Ctrl+C en cada terminal
```

## Troubleshooting

**Consul no se registra**
- Verifica que Consul está corriendo: `docker ps | grep consul`
- Revisa logs: `docker logs consul-server`

**Traefik no redirige**
- Verifica el dashboard: http://localhost:8080
- Asegúrate de que PathPrefix es correcto en las rutas

**Health check falla**
- Verifica: `curl http://localhost:8010/q/health`
- Revisa logs del servicio

## Documentación Adicional

- [Consul](https://www.consul.io/)
- [Traefik](https://traefik.io/)
- [Quarkus Service Discovery](https://quarkus.io/guides/stork)
