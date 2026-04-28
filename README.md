# search-service

Microservicio de búsqueda de disponibilidad del sistema **Stayly**. Implementa el patrón **cache-aside con Redis** para responder búsquedas de habitaciones disponibles con mínima latencia, y consume eventos de `booking-service` via SQS para mantener el caché consistente.

---

## ¿Cómo encaja en Stayly?
hotel-service → search-service → booking-service → payment-service → notification-service

`search-service` es la capa de lectura optimizada del sistema. Es el primer punto de contacto del usuario con el inventario de habitaciones disponibles.

---

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/search` | Buscar habitaciones disponibles por hotel y fechas |

**Query params:**
GET /api/v1/search?hotelId=UUID&checkIn=YYYY-MM-DD&checkOut=YYYY-MM-DD
---

## Flujo de caché (cache-aside)
Cliente → search-service → Redis
↓ HIT → respuesta directa
↓ MISS → GET hotel-service/rooms?status=AVAILABLE
→ SET en Redis con TTL 300s
→ respuesta al cliente

**Clave Redis:**
availability:hotel:{hotelId}:{checkIn}:{checkOut}

**TTL:** 300 segundos como fallback de expiración natural.

---

## Decisiones de diseño

**Sin base de datos propia** — `search-service` no tiene DB propia. Los datos viven en `hotel-service` que es el owner del dominio. Acceder directamente a `hotel-db` violaría el principio de autonomía de microservicios.

**RestClient sobre WebClient** — El servicio usa Spring MVC (no WebFlux), por lo que `RestClient` es la elección correcta. Más simple y sin complejidad reactiva innecesaria.

**Cache-aside manual sobre @Cacheable** — Se implementó el patrón manualmente con `RedisTemplate` para tener control explícito sobre las claves, el TTL y la invalidación. `@Cacheable` de Spring abstrae demasiado para un caso donde necesitamos visibilidad total.

**DTOs propios** — `search-service` define su propio `RoomAvailabilityResponse` en lugar de compartir DTOs con `hotel-service`. Cada servicio es independiente y no debe acoplarse a las clases de otro.

---

## Retos y problemas resueltos

**`roomId` llegaba null** — El campo en `RoomAvailabilityResponse` se llamaba `roomId` pero `hotel-service` lo serializa como `id`. Se resolvió con `@JsonProperty("id")` para mapear correctamente sin renombrar el campo interno.

**`RedisTemplate` bean no encontrado** — Spring no autoconfigura `RedisTemplate<String, Object>` automáticamente. Se resolvió creando `RedisConfig` con serialización explícita — keys como `String` y values como JSON con `GenericJackson2JsonRedisSerializer`.

---

## Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.x |
| Caché | Redis 7 |
| HTTP Client | RestClient (Spring 3.2) |
| Contenedor | Docker |
| Registry | Amazon ECR Public |
| CI/CD | GitHub Actions |

---

## Correr localmente

**1. Levantar Redis:**
```bash
docker-compose up -d
```

**2. Asegurarse que `hotel-service` esté corriendo en `http://localhost:8080`**

**3. Correr la aplicación:**
```bash
./mvnw spring-boot:run
```

La app corre en `http://localhost:8081`.

---

## CI/CD

Cada push a `main` ejecuta el pipeline en GitHub Actions que:
1. Compila el proyecto con Maven
2. Construye la imagen Docker
3. Hace push a Amazon ECR Public con dos tags: `latest` y el SHA del commit