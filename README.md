# Intelligent Workflow Platform (IWP)

**Curso:** CS 2031 Desarrollo Basado en Plataforma  
**Proyecto:** Backend para automatización inteligente de flujos de trabajo  
**Integrantes:** Carlos Condor y equipo  
**Fecha:** Semana 10

## Índice

1. [Introducción](#introducción)
2. [Problema o necesidad](#problema-o-necesidad)
3. [Descripción de la solución](#descripción-de-la-solución)
4. [Tecnologías utilizadas](#tecnologías-utilizadas)
5. [Modelo de entidades](#modelo-de-entidades)
6. [Arquitectura](#arquitectura)
7. [API REST](#api-rest)
8. [Testing y manejo de errores](#testing-y-manejo-de-errores)
9. [Seguridad](#seguridad)
10. [Eventos y asincronía](#eventos-y-asincronía)
11. [GitHub, gestión y DevOps](#github-gestión-y-devops)
12. [Ejecución local](#ejecución-local)
13. [Conclusión](#conclusión)
14. [Apéndices](#apéndices)

## Introducción

Intelligent Workflow Platform (IWP) es una plataforma backend para automatizar flujos de trabajo empresariales mediante una estructura basada en grafos. El objetivo principal es permitir que una organización modele procesos como una secuencia de nodos conectados, valide que el flujo sea correcto y ejecute simulaciones con apoyo de inteligencia artificial. La propuesta está pensada para negocios que necesitan responder solicitudes, procesar información o coordinar tareas repetitivas sin construir una solución desde cero para cada proceso.

El sistema fue desarrollado como un backend REST con Spring Boot y PostgreSQL. Su diseño prioriza separación de responsabilidades, seguridad mediante JWT, persistencia con JPA, documentación con Swagger/OpenAPI, pruebas automatizadas y preparación para ejecución local con Docker Compose usando PostgreSQL. Además, incorpora eventos de dominio y procesamiento asíncrono para desacoplar operaciones secundarias, como correos y notificaciones, del flujo principal de la aplicación.

## Problema o necesidad

Muchas empresas pequeñas y medianas gestionan procesos internos de manera manual: atención al cliente, seguimiento de pedidos, revisión de solicitudes, confirmaciones por correo o toma de decisiones simples. Esto genera demoras, errores humanos y dependencia excesiva de personas específicas. También suele ser difícil adaptar estos procesos cuando cambian las reglas de negocio.

IWP busca resolver esta necesidad ofreciendo un backend capaz de representar procesos como grafos. Cada nodo cumple una función clara, por ejemplo inicio, entrada, procesamiento con IA, condición, integración externa o salida. Esta representación facilita modificar el flujo sin rediseñar toda la aplicación. La plataforma también permite validar los flujos antes de ejecutarlos, evitando ciclos y errores de conexión entre nodos.

## Descripción de la solución

La solución implementa autenticación, gestión de proyectos, gestión de flujos, validación de grafos, simulación de ejecución, consulta de ejecuciones e integraciones externas. Un usuario puede registrarse, iniciar sesión, crear proyectos y definir flujos dentro de cada proyecto. Al crear un flujo se genera un grafo base con nodos START, INPUT, AI y OUTPUT. Luego, el flujo puede guardarse con una estructura personalizada y validarse antes de ser ejecutado.

Durante la simulación, el sistema calcula un orden topológico de los nodos usando una estrategia compatible con el algoritmo de Kahn. Esto permite ejecutar el grafo en una secuencia válida siempre que no existan ciclos. El nodo de IA usa `CopilotClient`, que actualmente entrega una respuesta de respaldo orientada a asistencia comercial. La arquitectura deja preparado el punto de integración para proveedores como GitHub Models.

También se implementaron integraciones configurables. El backend incluye endpoints para guardar una API key de GitHub Models, probar esa integración y registrar configuraciones genéricas como calendario (`calendar`). Esto deja una base funcional para extender el sistema hacia casos de uso reales como agenda, notificaciones o automatización con servicios externos.

## Tecnologías utilizadas

- **Java 21** y **Spring Boot 3.4.5**
- **Spring Web** para API REST
- **Spring Security** con JWT y BCrypt
- **Spring Data JPA** con PostgreSQL
- **MapStruct** para mapeo entidad-DTO
- **Lombok** para reducir código repetitivo
- **Spring Mail** y **Thymeleaf** para correos HTML
- **JUnit 5**, **Mockito**, **MockMvc** y **TestContainers** para pruebas
- **Springdoc OpenAPI / Swagger** para documentación
- **Docker Compose** para entorno local

## Modelo de entidades

```text
User ─────────────── ProjectMember ─────────── Project
 │                                                 │
 └── RefreshToken                      ┌──────────┼──────────┐
                                   Workflow   ProjectMember  ProjectIntegration
                                       │
                              ┌────────┼────────┐
                             Node  NodeConnection  WorkflowExecution
                                                        │
                                               NodeExecutionResult
```

Las entidades principales son `User`, `RefreshToken`, `Project`, `ProjectMember`, `ProjectIntegration`, `Workflow`, `Node`, `NodeConnection`, `WorkflowExecution` y `NodeExecutionResult`. `User` representa a los usuarios autenticados y almacena roles. `RefreshToken` permite renovar sesiones de forma segura. `Project` agrupa flujos e integraciones. `ProjectMember` define la relación entre usuarios y proyectos con roles como OWNER, EDITOR o VIEWER. `Workflow` representa un flujo de trabajo. `Node` y `NodeConnection` modelan el grafo. `WorkflowExecution` registra cada ejecución y `NodeExecutionResult` almacena el resultado por nodo.

## Arquitectura

El proyecto sigue una arquitectura por capas:

```text
Controller → Service → Repository
     ↓           ↓
   DTOs       Domain Events
               Async Listeners
```

Los controladores reciben solicitudes HTTP, validan DTOs y delegan la lógica a servicios. Los servicios contienen la lógica de negocio: creación de proyectos, validación de grafos, simulación de flujos, autenticación e integraciones. Los repositorios encapsulan el acceso a datos mediante Spring Data JPA. Las entidades de dominio se mantienen separadas de los DTOs para evitar exponer datos sensibles y mantener una API estable.

## API REST

La API está versionada mediante el context path `/api/v1`.

### Autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/register` | Registro de usuario |
| POST | `/auth/login` | Login y emisión de JWT |
| POST | `/auth/refresh` | Renovación de access token |
| POST | `/auth/logout` | Revocación de refresh token |
| GET | `/auth/me` | Perfil del usuario autenticado |

### Proyectos y flujos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/projects` | Lista proyectos del usuario |
| POST | `/projects` | Crea un proyecto |
| GET | `/projects/{projectId}` | Obtiene detalle de proyecto |
| PATCH | `/projects/{projectId}` | Actualiza proyecto |
| GET | `/projects/{projectId}/flows` | Lista flujos |
| POST | `/projects/{projectId}/flows` | Crea flujo |
| PUT | `/projects/{projectId}/flows/{flowId}` | Guarda grafo |
| POST | `/projects/{projectId}/flows/{flowId}/validate` | Valida grafo |

### Ejecuciones e integraciones

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/projects/{projectId}/flows/{flowId}/simulate` | Ejecuta simulación |
| GET | `/projects/{projectId}/executions` | Lista ejecuciones |
| GET | `/projects/{projectId}/executions/{executionId}` | Detalle de ejecución |
| GET | `/projects/{projectId}/executions/{executionId}/steps` | Pasos de ejecución |
| POST | `/projects/{projectId}/integrations/github-models/apikey` | Guarda API key |
| POST | `/projects/{projectId}/integrations/github-models/test` | Prueba IA |
| POST | `/projects/{projectId}/integrations/calendar/config` | Configura calendario |
| GET | `/projects/{projectId}/integrations` | Lista integraciones |

La colección Postman se encuentra en `postman_collection.json` e incluye variables, autorización Bearer, cuerpos de ejemplo y scripts para guardar `accessToken`, `refreshToken`, `projectId`, `flowId` y `executionId`.

## Testing y manejo de errores

El proyecto incluye pruebas de controladores con `@WebMvcTest` y MockMvc, pruebas unitarias de servicios con Mockito y pruebas de repositorio con `@DataJpaTest` + TestContainers usando PostgreSQL real. Los nombres de los tests siguen la convención BDD `shouldXxxWhenYyy`. Se cubren casos de autenticación, proyectos, flujos, ejecuciones, integraciones, repositorios de usuarios, proyectos, refresh tokens, integraciones y workflows.

El manejo de errores está centralizado con `GlobalExceptionHandler` usando `@ControllerAdvice`. Se manejan excepciones personalizadas como `BusinessException`, `ResourceNotFoundException`, `UnauthorizedException`, `ForbiddenException`, `DuplicateResourceException`, `InvalidOperationException`, `ValidationException`, `RateLimitException`, `TokenExpiredException` y `WorkflowExecutionException`. La respuesta de error usa `ErrorResponseDto` con timestamp, status, error, message, path y errores de validación cuando corresponde.

## Seguridad

La seguridad se implementa con Spring Security, JWT y sesiones stateless. El registro valida email y contraseña, cifra la contraseña con BCrypt y emite access token y refresh token. El filtro `JwtAuthenticationFilter` extrae el token del header `Authorization: Bearer`, valida expiración y carga el usuario autenticado. Los roles se almacenan en la base de datos y se incluyen como authorities. Los endpoints sensibles usan `@PreAuthorize`. También se configuró CORS mediante `ALLOWED_ORIGINS` para permitir frontends locales o productivos sin hardcodear valores.

## Eventos y asincronía

El sistema usa eventos de dominio como `UserRegisteredEvent`, `WorkflowExecutedEvent`, `WorkflowStartedEvent`, `ExecutionCompletedEvent`, `ExecutionFailedEvent` y `NodeExecutedEvent`. Los listeners usan `@TransactionalEventListener` para ejecutar acciones después del commit de la transacción y `@Async` para no bloquear la solicitud principal. `AsyncConfig` define un `ThreadPoolTaskExecutor` llamado `applicationTaskExecutor`. El servicio de correo usa `JavaMailSender` y plantillas HTML con Thymeleaf para enviar mensajes de bienvenida, recuperación de contraseña y notificaciones de ejecución de workflow. En desarrollo local se prueba con Mailpit; en producción se puede configurar cualquier SMTP mediante variables de entorno.

## GitHub, gestión y DevOps

El repositorio debe trabajarse con ramas por feature o fix, commits descriptivos y pull requests. Para la gestión del proyecto se recomienda usar GitHub Issues o GitHub Projects con labels como `backend`, `testing`, `security`, `documentation` y `devops`. El proyecto incluye `Dockerfile`, `docker-compose.yml`, `.env.example` y `.gitignore`. El archivo `.env` no debe subirse al repositorio porque contiene secretos. Para CI/CD se puede configurar GitHub Actions ejecutando `mvn test` y construyendo la imagen Docker.

## Ejecución local

### Requisitos

- Java 21
- Maven 3.9+
- Docker y Docker Compose

### Pasos

```bash
# 1. Clonar repositorio
git clone <repo-url>
cd intelligent-workflow-platform

# 2. Copiar variables de entorno
cp .env.example .env

# 3. Levantar infraestructura local
docker compose up -d

# 4. Ejecutar backend
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8084/api/v1`. Swagger UI queda disponible en `http://localhost:8084/api/v1/swagger-ui.html`.

El `docker-compose.yml` de desarrollo levanta PostgreSQL y Mailpit. PostgreSQL queda disponible en `localhost:5433` y Mailpit permite validar correos HTML desde `http://localhost:8025` sin exponer credenciales reales. La aplicación se ejecuta desde Maven o IntelliJ usando las variables de `.env.example`. Esto evita conflictos de puertos y mantiene el entorno simple para desarrollo local.

Para comprobar el servicio de correo, ejecutar `POST /auth/register` o `POST /auth/forgot-password` y revisar la bandeja de Mailpit en `http://localhost:8025`. El proyecto incluye correos HTML de bienvenida, recuperación de contraseña y notificación de ejecución de workflow.

Para construir la imagen Docker del backend de forma independiente:

```bash
docker build -t intelligent-workflow-platform .
```

Para ejecutar pruebas:

```bash
mvn test
```

Las pruebas de repositorio requieren Docker activo porque usan TestContainers.

## Conclusión

IWP logra implementar un backend funcional para automatización de flujos basados en grafos, con autenticación JWT, persistencia en PostgreSQL, validación de grafos, ejecución simulada, eventos asíncronos, servicio de correo, manejo global de errores, pruebas automatizadas y documentación Postman/Swagger. El principal aprendizaje del proyecto fue integrar múltiples componentes de backend en una arquitectura cohesiva y extensible.

Como trabajo futuro se propone conectar el `CopilotClient` a un proveedor real de IA, implementar paginación completa con `Pageable`, ampliar el módulo de calendario con OAuth, agregar métricas de ejecución más detalladas, mejorar la cobertura de tests y desplegar el backend en Railway, Render o AWS con base de datos administrada.

## Apéndices

**Licencia:** MIT, salvo que el equipo defina otra licencia.  
**Swagger:** `/api/v1/swagger-ui.html`  
**Postman:** `postman_collection.json`  
**Variables:** revisar `.env.example`.
