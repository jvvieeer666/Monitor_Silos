# 🚜 Monitor de Silos

Aplicación móvil Android (Kotlin + Jetpack Compose) para monitorear y gestionar el alimento almacenado en silos de distintas granjas. Se conecta a **dos microservicios propios en Spring Boot** y consume una **API externa de clima**.

---

## 1. Nombre del proyecto
**Monitor de Silos** — Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC.

## 2. Integrantes
| Integrante | Rol en el equipo |
|---|---|
| [Kevin Andres Rojas Perez] | [Ej: App móvil / UI] |
| [Javies Alexis Santander Escobar] | [Ej: Microservicios / pruebas] |

- **Repositorio app:** [https://github.com/jvvieeer666/Monitor_Silos]
- **Repositorio microservicios:** [URL GitHub del backend]

---

## 3. Funcionalidades
- **Autenticación contra el microservicio** (`POST /api/auth/login`, contraseñas con BCrypt), **registro**, **recuperación de contraseña** por pregunta secreta y **edición de perfil**.
- **4 roles** con privilegios distintos: Operario, Supervisor, Jefatura y Administrador (gestiona usuarios y roles).
- **Sesión persistente** (SharedPreferences): al abrir la app se entra directo a la pantalla del rol.
- **Operario:** registra cargas / consumos de alimento → `POST` al microservicio (el servidor descuenta o suma el nivel del silo y genera alertas automáticas si queda en nivel crítico).
- **Supervisor:** ve alertas, coordina reposición (`PATCH`) y elimina alertas (`DELETE`).
- **Jefatura:** resumen general, historial de movimientos con **editar** (`PUT`) y **eliminar** (`DELETE`).
- **Granjas y silos:** niveles animados desde el microservicio + **clima actual de cada granja** (API externa Open-Meteo).
- **Recursos nativos:** notificaciones del sistema y estado de conectividad.
- **Manejo de errores de red:** pantalla de carga, mensaje de error y botón *Reintentar*.
- **Pruebas unitarias** (JUnit + MockK) sobre ViewModels y Repositories.

### CRUD cubierto desde la interfaz
| Operación | Pantalla | Endpoint |
|---|---|---|
| Create | Operario | `POST /api/movimientos` |
| Read | Granjas / Alertas / Jefatura | `GET /api/granjas`, `GET /api/alertas`, `GET /api/movimientos` |
| Update | Jefatura / Supervisor | `PUT /api/movimientos/{id}`, `PATCH /api/alertas/{id}/atender` |
| Delete | Jefatura / Supervisor | `DELETE /api/movimientos/{id}`, `DELETE /api/alertas/{id}` |

---

## 4. Endpoints utilizados

### 4.1 Microservicio `silos-service` — `http://localhost:9098`
| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/granjas` | Lista granjas con sus silos |
| GET | `/api/granjas/{id}` | Detalle de una granja |
| POST | `/api/granjas` | Crea una granja |
| PUT | `/api/granjas/{id}` | Actualiza una granja |
| DELETE | `/api/granjas/{id}` | Elimina granja y sus silos |
| GET | `/api/silos` (`?granjaId=`) | Lista silos |
| GET | `/api/silos/{id}` | Detalle de un silo |
| POST | `/api/silos` | Crea un silo |
| PUT | `/api/silos/{id}` | Actualiza un silo |
| PATCH | `/api/silos/{id}/nivel?delta=` | Suma/resta kilos al nivel (lo usa `movimientos-service`) |
| DELETE | `/api/silos/{id}` | Elimina un silo |

### 4.1b Autenticación y usuarios (`silos-service`)
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Inicia sesión (nombre + contraseña) |
| POST | `/api/auth/registro` | Registra un usuario (rol Operario) |
| GET | `/api/auth/pregunta?nombre=` | Pregunta secreta del usuario |
| POST | `/api/auth/recuperar` | Cambia la contraseña con la respuesta secreta |
| GET | `/api/usuarios` | Lista usuarios (panel Administrador) |
| PUT | `/api/usuarios/{id}` | Modifica perfil (nombre / contraseña) |
| PATCH | `/api/usuarios/{id}/rol?rol=` | Cambia el rol |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario |

### 4.2 Microservicio `movimientos-service` — `http://localhost:9097`
| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/movimientos` (`?siloId=`) | Lista movimientos |
| GET | `/api/movimientos/{id}` | Detalle |
| POST | `/api/movimientos` | Registra movimiento (y actualiza el silo vía `silos-service`) |
| PUT | `/api/movimientos/{id}` | Actualiza movimiento |
| DELETE | `/api/movimientos/{id}` | Elimina movimiento |
| GET | `/api/alertas` (`?atendida=`) | Lista alertas |
| POST | `/api/alertas` | Crea alerta |
| PUT | `/api/alertas/{id}` | Actualiza alerta |
| PATCH | `/api/alertas/{id}/atender` | Marca alerta como atendida |
| DELETE | `/api/alertas/{id}` | Elimina alerta |

### 4.3 API externa — Open-Meteo (clima)
```
GET https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,wind_speed_10m
```
Documentación: https://open-meteo.com/en/docs (gratuita, sin API key).

---

## 5. Pasos para ejecutar

### Requisitos
- Android Studio (Iguana o superior) y emulador API 24+.
- JDK 17 y Maven (o IntelliJ / VS Code con soporte Spring Boot) para los microservicios.

### A) Levantar los microservicios (primero)
```bash
# Terminal 1
cd Monitor_Silos_Backend/silos-service
mvn spring-boot:run          # http://localhost:9098

# Terminal 2
cd Monitor_Silos_Backend/movimientos-service
mvn spring-boot:run          # http://localhost:9097
```
Al iniciar cargan datos de ejemplo automáticamente (base de datos H2 en archivo, carpeta `data/`).
Consola de BD: `http://localhost:9098/h2-console` y `http://localhost:9097/h2-console`
(JDBC URL: `jdbc:h2:file:./data/silosdb` y `jdbc:h2:file:./data/movimientosdb`, usuario `sa`, sin contraseña).

### B) Ejecutar la app
1. Abrir `Monitor_Silos` en Android Studio y esperar el *Gradle Sync*.
2. En `data/remote/ApiConfig.kt` las URLs usan `10.0.2.2` (el localhost del PC visto desde el **emulador**). En un **celular físico** reemplazar por la IP del PC (ej: `192.168.1.50`).
3. Presionar **Run ▶**.

### C) Ejecutar pruebas unitarias
```bash
./gradlew testDebugUnitTest
```
Cobertura: en Android Studio, clic derecho sobre `app/src/test` → **Run Tests with Coverage**.

### D) Generar APK firmado
```bash
./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```
(o Android Studio → *Build → Generate Signed App Bundle / APK*, usando `monitor-silos.jks`).

### Credenciales de prueba
| Usuario | Rol |
|---|---|
Clave de todos: `silos123` (respuesta secreta: `Talca`)

| Usuario | Rol |
|---|---|
| Juan Pérez | Operario |
| Carlos Silva | Supervisor |
| Ana Morales | Jefatura |
| Admin | Administrador |

---

## 6. APK firmado y llave (.jks)
- Keystore: [`monitor-silos.jks`](monitor-silos.jks) — alias `monitorsilos`.
- Configuración de firma: `signingConfigs` en [`app/build.gradle.kts`](app/build.gradle.kts).
- APK firmado: [`app/release/app-release.apk`](app/release/app-release.apk)

**Capturas:**

> _(Pegar aquí: captura del APK en `app/build/outputs/apk/release/`, captura del `.jks` en el repositorio y captura de `keytool -list -v -keystore monitor-silos.jks`)_

`![APK firmado](docs/apk-firmado.png)`
`![Keystore](docs/jks.png)`

---

## Evidencia de gestión
- **Trello:** tablero con listas *Backlog / En progreso / En revisión / Hecho* y tareas asignadas a cada integrante: [URL]
- **GitHub:** historial de commits por integrante en ambos repositorios.
