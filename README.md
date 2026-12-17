# Monitor de Silos — Microservicios (Spring Boot)

Dos microservicios independientes, cada uno con su propia base de datos H2:

| Servicio | Puerto | Responsabilidad | BD |
|---|---|---|---|
| `silos-service` | 9098 | Granjas y silos | `./data/silosdb` |
| `movimientos-service` | 9097 | Movimientos y alertas | `./data/movimientosdb` |

`movimientos-service` llama a `silos-service` (`PATCH /api/silos/{id}/nivel`) cada vez que se registra un movimiento, y crea una alerta automática si el silo queda en nivel crítico o de advertencia.

## Ejecutar
```bash
cd silos-service && mvn spring-boot:run
cd movimientos-service && mvn spring-boot:run     # en otra terminal
```
Requiere JDK 17+ y Maven. Los datos de ejemplo se cargan solos la primera vez.

## Probar rápido
```bash
curl http://localhost:9098/api/granjas
curl http://localhost:9097/api/alertas
curl -X POST http://localhost:9097/api/movimientos -H "Content-Type: application/json" \
  -d '{"siloId":3,"tipo":"CARGA","cantidadKg":2000,"operario":"Juan Pérez"}'
```

Endpoints completos: ver `README.md` de la app.

## Usuarios (silos-service, puerto 9098)
`POST /api/auth/registro`, `POST /api/auth/login`, `GET /api/auth/pregunta`, `POST /api/auth/recuperar`,
`GET /api/usuarios`, `PUT /api/usuarios/{id}`, `PATCH /api/usuarios/{id}/rol`, `DELETE /api/usuarios/{id}`

Usuarios de prueba (clave `silos123`, respuesta secreta `Talca`): Juan Pérez, Carlos Silva, Ana Morales, Admin.
