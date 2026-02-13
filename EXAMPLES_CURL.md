# Ejemplos de Prueba - Curl Commands

## Prerequisitos
Asegúrate de que los servicios estén corriendo:
- Traefik: http://localhost:80
- Servicios: 8010, 8020, 8030

## Endpoints Disponibles

### 1. CLIENTES (Puerto 8010)

#### Via Traefik (Recomendado)
```bash
# Listar todos los clientes
curl -X GET http://localhost/clientes

# Crear cliente
curl -X POST http://localhost/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "cedula": "1234567890",
    "email": "cliente@example.com"
  }'

# Obtener cliente por ID
curl -X GET http://localhost/clientes/1

# Actualizar cliente
curl -X PUT http://localhost/clientes/1 \
  -H "Content-Type: application/json" \
  -d '{
    "cedula": "9876543210",
    "email": "cliente.nuevo@example.com"
  }'

# Eliminar cliente
curl -X DELETE http://localhost/clientes/1
```

#### Via Acceso Directo (Desarrollo)
```bash
# Cambiar `http://localhost` por `http://localhost:8010` en los comandos anteriores
curl -X GET http://localhost:8010/clientes
```

---

### 2. PRÉSTAMOS (Puerto 8020)

#### Via Traefik
```bash
# Listar todos los préstamos
curl -X GET http://localhost/prestamos

# Crear préstamo
curl -X POST http://localhost/prestamos \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 1,
    "montoTotal": 10000.00,
    "tasaInteres": 5.5
  }'

# Obtener préstamo por ID
curl -X GET http://localhost/prestamos/1

# Obtener préstamos de un cliente
curl -X GET http://localhost/prestamos/cliente/1

# Actualizar préstamo
curl -X PUT http://localhost/prestamos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 1,
    "montoTotal": 12000.00,
    "tasaInteres": 4.5
  }'

# Eliminar préstamo
curl -X DELETE http://localhost/prestamos/1
```

#### Via Acceso Directo
```bash
# Cambiar `http://localhost` por `http://localhost:8020` en los comandos anteriores
curl -X GET http://localhost:8020/prestamos
```

---

### 3. PAGOS (Puerto 8030)

#### Via Traefik
```bash
# Listar todos los pagos
curl -X GET http://localhost/pagos

# Crear pago
curl -X POST http://localhost/pagos \
  -H "Content-Type: application/json" \
  -d '{
    "prestamoId": 1,
    "fechaPago": "2026-02-12",
    "montoPago": 500.00
  }'

# Obtener pago por ID
curl -X GET http://localhost/pagos/1

# Obtener pagos de un préstamo
curl -X GET http://localhost/pagos/prestamo/1

# Actualizar pago
curl -X PUT http://localhost/pagos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "prestamoId": 1,
    "fechaPago": "2026-02-12",
    "montoPago": 600.00
  }'

# Eliminar pago
curl -X DELETE http://localhost/pagos/1
```

#### Via Acceso Directo
```bash
# Cambiar `http://localhost` por `http://localhost:8030` en los comandos anteriores
curl -X GET http://localhost:8030/pagos
```

---

## Health Checks

```bash
# Health de clientes
curl -X GET http://localhost:8010/q/health

# Health de préstamos
curl -X GET http://localhost:8020/q/health

# Health de pagos
curl -X GET http://localhost:8030/q/health
```

---

## Test Automático (Bash Script)

Copia en un archivo `test-endpoints.sh`:

```bash
#!/bin/bash

BASE_URL="http://localhost"

echo "========== TESTING CLIENTES =========="
echo "GET /clientes"
curl -s -X GET "$BASE_URL/clientes" | jq .

echo -e "\n========== TESTING PRESTAMOS =========="
echo "GET /prestamos"
curl -s -X GET "$BASE_URL/prestamos" | jq .

echo -e "\n========== TESTING PAGOS =========="
echo "GET /pagos"
curl -s -X GET "$BASE_URL/pagos" | jq .

echo -e "\n========== TESTING HEALTH =========="
echo "GET /q/health (clientes)"
curl -s -X GET "http://localhost:8010/q/health" | jq .
```

Ejecutar:
```bash
chmod +x test-endpoints.sh
./test-endpoints.sh
```

---

## Postman Collection (JSON)

Importa en Postman:

```json
{
  "info": {
    "name": "Repasito Microservicios",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Clientes",
      "item": [
        {
          "name": "Listar",
          "request": {
            "method": "GET",
            "url": "{{BASE_URL}}/clientes"
          }
        }
      ]
    }
  ],
  "variable": [
    {
      "key": "BASE_URL",
      "value": "http://localhost"
    }
  ]
}
```

---

## Debugging

### Ver logs de un servicio
```bash
# Clientes
docker logs clientes-service -f

# Traefik
docker logs traefik-proxy -f

# Consul
docker logs consul-server -f
```

### Ver configuración de Traefik
```bash
# Dashboard: http://localhost:8080
# Muestra routers, servicios y health status
```

### Test de conectividad
```bash
# ¿Traefik está escuchando?
curl -v http://localhost/clientes

# ¿PostgreSQL está disponible?
psql -h localhost -U postgres -d books-db -c "SELECT 1"

# ¿Consul está disponible?
curl http://localhost:8500/v1/status/leader
```

---

## Variables de Entorno (Postman/Insomnia)

```
BASE_URL=http://localhost
CLIENTE_ID=1
PRESTAMO_ID=1
PAGO_ID=1
```

## Headers Recomendados

```
Content-Type: application/json
Accept: application/json
```
