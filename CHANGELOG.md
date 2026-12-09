# cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). Versiones según [SemVer](https://semver.org/lang/es/).

## [sin publicar]

### cambiado

- Luz Verde sirve para ofertas de cualquier sector, no solo de tecnología. En el perfil, "Stack" pasa a "Habilidades", GitHub pasa a "Web o portfolio" y "Proyectos" a "Proyectos y logros". En la API, `tecnologias` pasa a `habilidades`, `github` a `web` y `proyectos[].tecnologias` a `proyectos[].herramientas` (migración V3).
- Los prompts de evaluación y de CV valen para cualquier oficio. El evaluador detecta banderas rojas como pagar uniforme o formación, trabajar sin contrato o periodos de prueba sin pagar, y convierte sueldos por hora o por mes antes de compararlos con tu mínimo.
- Evaluar una oferta y generar un CV ya no tienen una conexión de la base de datos ocupada mientras esperan a Claude.

### añadido

- Secciones «Cómo se usa» y «Demo» en el README: cómo se usa la app paso a paso y cómo probar la demo jugable del semáforo en la web y la app completa en el navegador sin backend.
- Página de descarga con código QR y aviso de iPhone: el QR abre la página de descarga del APK y la página dice que de momento no hay versión para iOS.
- Decisiones 18, 19 y 20: demo web completa sin publicar, en modo demo no se muestra la dirección del servidor, y capturas y GIF reales pendientes de probar el APK en el móvil.
- Tu propia clave de IA: en Perfil > Tu clave de IA puedes pegar una clave de Gemini, Qwen, DeepSeek o Claude. Tus evaluaciones y CV van a tu cuenta y no gastan los usos gratis del día. La clave se guarda cifrada en el móvil y el servidor no la guarda.
- El servidor puede usar Claude, Gemini, DeepSeek o Qwen como IA propia con `IA_PROVEEDOR`.
- Licencia MIT: el proyecto es de código abierto.
- APK de prueba en modo demo, publicado en GitHub Releases, con código QR en el README y en la web.
- Sección de estado en el README y en la web: qué funciona, qué es demo en el APK y qué falta.
- Plan gratis con 3 usos de IA al día y LuzVerde Premium, una suscripción mensual de Google Play con 30 al día. La pantalla Premium se abre desde Perfil o al gastar los usos. El servidor comprueba cada compra con Google antes de activarla.
- Perfil con disponibilidad, carné de conducir y vehículo propio. Salen en el CV en el apartado Otros datos.
- GuardianVeracidad reconoce carnés: si la oferta pide "carnet C" y solo tienes el B, la frase sale del CV y pasa a huecos.

- Modo oscuro que sigue el tema del sistema al abrir la app.
- Selector de fecha nativo en candidaturas. En la web del modo demo sigue el campo de texto.
- Flujos de Maestro en `mobile/.maestro`: login, candidatura y evaluación de oferta.
- Exportar mis datos desde Perfil: un JSON con todo lo guardado de la cuenta (`GET /api/v1/cuenta/exportacion`).
- Entornos de la app (`EXPO_PUBLIC_ENTORNO`) y `eas.json` con perfiles `desarrollo`, `preview` y `production`. En producción la URL del backend es fija y tiene que ser https.
- Borrar evaluaciones y CV del historial (`DELETE /api/v1/evaluaciones/{id}` y `DELETE /api/v1/cv/{id}`), con botón en la app.
- Vista previa web de la app y modo demo con datos inventados (`npm run web:demo`), fuera de la build de producción.
- README con mockup, capturas y diagrama de arquitectura.
- GIF de la demo, CV en PDF de ejemplo, Swagger UI e informe de cobertura en el README.
- Borrar la cuenta y todos sus datos desde Perfil (`DELETE /api/v1/cuenta`). El token de una cuenta borrada deja de valer.
- Aviso de "Hay una versión nueva" cuando la app es más antigua que `APP_VERSION_MINIMA` (`GET /api/v1/version`).
- Páginas web de privacidad, términos de uso y borrado de cuenta, enlazadas desde la landing.
- OWASP Dependency-Check en GitHub Actions: cada lunes y en cada cambio del `pom.xml`. Falla con vulnerabilidades de CVSS 7 o más.
- Límite de registros: 10 peticiones por IP y hora.
- Tests con Tomcat real de la IP del cliente detrás del proxy (`X-Forwarded-For`).

- Límite de intentos de login: 5 fallos por email o 20 por IP en 15 minutos.
- Endpoint `/actuator/health` para el despliegue.
- Cabeceras de seguridad y manejador de errores que nunca devuelve trazas.
- Tests de seguridad: tokens manipulados, fuerza bruta, asignación masiva, entradas maliciosas y cabeceras.
- Cobertura con JaCoCo (mínimo 70 % de líneas).
- Tests de la app con Jest y Testing Library.
- Aviso "Completa tu perfil" y barra de progreso en Perfil.
- Mejoras de accesibilidad: roles, estados y etiquetas en botones, chips, campos y semáforo.
- CI en GitHub Actions, CodeQL, búsqueda de secretos con gitleaks y Dependabot.
- Documentación: arquitectura, decisiones, seguridad, interfaz y borrador de política de privacidad.

### cambiado

- Apache POI 6.0.0 (antes 5.4.1) para el CV en Word.
- OpenPDF 3.0.6 (antes 1.4.2). El paquete pasa de `com.lowagie` a `org.openpdf`.
- El esquema de la base de datos sale de migraciones de Flyway. Hibernate ya no crea tablas, solo las valida. Las bases existentes se adoptan como versión 1 sin perder datos.
- Los tests del backend corren contra PostgreSQL 17 real con Testcontainers en lugar de H2. Necesitan Docker.
- La API pasa a `/api/v1`. La app ya usa las rutas nuevas.
- El registro responde `202` con el mismo mensaje exista o no el email, y ya no devuelve token. La app entra justo después con el login.
- Cada respuesta de error lleva un `code` fijo (`INVALID_CREDENTIALS`, `AI_DAILY_LIMIT`...). La app elige su mensaje por él, así que un 429 del login ya no dice que se acabó la IA.

### seguridad

- El registro ya no revela si un email tiene cuenta. Desaparece el `409 EMAIL_TAKEN` y el tiempo de respuesta es parecido en los dos casos.
- Swagger queda apagado salvo con `SWAGGER_ENABLED=true`. Docker Compose local lo activa.
- El token JWT lleva emisor y destinatario, y el backend los comprueba.
- El límite de login borra las claves caducadas para que probar miles de emails no llene la memoria.
- El login rechaza emails y contraseñas más largos de lo que admite el registro.
- `X-Forwarded-For` se ignora salvo que se active `FORWARD_HEADERS_STRATEGY=native` detrás de un proxy.
- Docker Compose publica PostgreSQL solo en `127.0.0.1`.

## [0.4.0] - 2026-11-24

### añadido

- App Android con Expo: candidaturas, evaluación de ofertas, CV adaptado y perfil.

## [0.3.0] - 2026-11-23

### añadido

- Generador de CV compatible con ATS en PDF y DOCX, con carta de presentación y lista de huecos.
- Titular, teléfono, LinkedIn y GitHub en el perfil.

## [0.2.0] - 2026-11-23

### añadido

- Evaluador de ofertas con la API de Claude: semáforo, pros, huecos, banderas rojas y acción recomendada.
- Límite de 10 usos de IA por usuario y día.

## [0.1.0] - 2026-11-23

### añadido

- API con registro y login por JWT, CRUD de candidaturas y perfil profesional.
- Docker Compose con PostgreSQL y documentación con Swagger.
