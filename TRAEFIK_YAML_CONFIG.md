# Configuración Traefik con archivo YAML

## Descripción

El archivo `traefik.yml` contiene toda la configuración de Traefik para enrutamiento, balanceo de carga y middlewares de los tres servicios.

## Estructura del archivo traefik.yml

### Routers
Define cómo Traefik enruta las solicitudes HTTP en función de la regla (PathPrefix en este caso).

```yaml
routers:
  route-clientes:
    rule: PathPrefix(`/clientes`)      # Ruta que detecta
    service: service-clientes           # Servicio destino
    middlewares:
      - clientes-stripprefix            # Middleware a aplicar
```

### Services
Define los servidores backend (load balancer) para cada servicio.

```yaml
services:
  service-clientes:
    loadBalancer:
      servers:
        - url: "http://localhost:8010"  # Servidor 1
        - url: "http://localhost:8011"  # Servidor 2 (opcional)
```

### Middlewares
Procesa las solicitudes antes de enviarlas al backend.

**stripPrefix**: Elimina el prefijo de la ruta antes de enviarla al servicio.

Ejemplo:
- Solicitud:  `GET /clientes/usuarios`
- Traefik recibe: `/clientes/usuarios` con prefijo `/clientes`
- Traefik envía a servicio: `GET /usuarios` (sin prefijo)

## Rutas Configuradas

| Ruta | Service | Puerto | Middleware |
|------|---------|--------|-----------|
| `/clientes` | localhost:8010 | 8010 | clientes-stripprefix |
| `/prestamos` | localhost:8020 | 8020 | prestamos-stripprefix |
| `/pagos` | localhost:8030 | 8030 | pagos-stripprefix |

## Ejemplo de Flujo de Solicitud

```
Cliente HTTP
    ↓
GET http://localhost/clientes/usuarios
    ↓
Traefik detecta PathPrefix `/clientes`
    ↓
route-clientes → service-clientes
    ↓
Middleware clientes-stripprefix elimina `/clientes`
    ↓
GET http://localhost:8010/usuarios  (enviado al servicio real)
    ↓
Respuesta del servicio
```

## Load Balancing

El archivo YAML soporta múltiples servidores por servicio:

```yaml
service-clientes:
  loadBalancer:
    servers:
      - url: "http://instance-1:8010"  # Round-robin 1
      - url: "http://instance-2:8011"  # Round-robin 2
      - url: "http://instance-3:8012"  # Round-robin 3
```

Traefik distribuirá automáticamente las solicitudes entre los servidores.

## Ventajas del archivo YAML vs Docker Labels

| Aspecto | YAML | Docker Labels |
|--------|------|---|
| **Centralización** | ✅ Un solo archivo | ❌ Distribuido en contenedores |
| **Escalabilidad** | ✅ Fácil agregar routers | ⚠️ Más difícil |
| **Versionado** | ✅ Control de cambios | ⚠️ En Dockerfile |
| **Ambiente Dev** | ✅ Sin Docker necesario | ❌ Requiere contenedores |
| **Dinámico** | ❌ Requiere reload | ✅ Se actualiza automáticamente |

## Recargar configuración

Si cambias `traefik.yml` mientras Traefik está corriendo:

```bash
# Traefik detecta cambios automáticamente (si watch está habilitado)
# O reinicia Traefik:
docker-compose restart traefik
```

## Enlace con Docker Compose

En `docker-compose.yml`, la configuración YAML se monta así:

```yaml
volumes:
  - ./traefik.yml:/traefik.yml:ro  # Read-only
```

Y Traefik recibe el path:

```yaml
command:
  - "--providers.file.filename=/traefik.yml"
```

## Extensiones Futuras

### Añadir HTTPS

```yaml
entryPoints:
  https:
    address: ":443"

routers:
  route-clientes:
    rule: PathPrefix(`/clientes`)
    service: service-clientes
    tls: {}  # Habilita TLS
```

### Agregar Health Checks

```yaml
services:
  service-clientes:
    loadBalancer:
      servers:
        - url: "http://localhost:8010"
      healthCheck:
        path: /q/health
        interval: 10s
```

### Rate Limiting

```yaml
middlewares:
  ratelimit:
    rateLimit:
      average: 100
      period: 1m
```

## Monitoreo

Verifica la configuración en Traefik Dashboard: **http://localhost:8080**

- HTTP routers activos
- Servicios backend
- Health status de servidores
- Errores y logs
