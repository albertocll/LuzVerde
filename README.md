# 🚦 Luz Verde

> **Asesor de empleo con IA para Android.** Guarda tus candidaturas, pega una oferta y te dice con un semáforo si encaja contigo, y genera un CV para ATS adaptado a esa oferta sin inventar nada.

[![CI](https://github.com/albertocll/LuzVerde/actions/workflows/ci.yml/badge.svg)](https://github.com/albertocll/LuzVerde/actions/workflows/ci.yml)
[![CodeQL](https://github.com/albertocll/LuzVerde/actions/workflows/codeql.yml/badge.svg)](https://github.com/albertocll/LuzVerde/actions/workflows/codeql.yml)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Expo](https://img.shields.io/badge/Expo-SDK_58-000020?logo=expo&logoColor=white)](https://expo.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![IA](https://img.shields.io/badge/IA-Claude_·_Gemini_·_DeepSeek_·_Qwen-D97757)](#-tu-propia-clave-de-ia)
[![Licencia MIT](https://img.shields.io/badge/licencia-MIT-blue)](LICENSE)

**Web:** [albertocll.github.io/LuzVerde](https://albertocll.github.io/LuzVerde/) · [Privacidad](https://albertocll.github.io/LuzVerde/privacidad.html) · [Términos](https://albertocll.github.io/LuzVerde/terminos.html) · [Borrar la cuenta](https://albertocll.github.io/LuzVerde/borrar-cuenta.html)

**Pruébala en Android:** [descarga el APK de prueba](https://albertocll.github.io/LuzVerde/descargar/) (modo demo, con datos de ejemplo, sin servidor ni cuenta). Más abajo está [qué hace y qué no](#-estado-del-proyecto).

![Luz Verde: candidaturas, evaluación de una oferta y CV adaptado](docs/img/mockup.png)

---

## 📖 Sobre el proyecto

**Luz Verde** nace de un problema concreto: cuando buscas trabajo acabas con decenas de ofertas, no sabes cuáles merecen la pena y adaptas el CV a mano para cada una. La app lo junta todo en un sitio.

- Pegas el texto de una oferta y la IA lo compara con tu perfil: **verde** si encaja, **amarillo** si encaja a medias, **rojo** si no. Te dice qué tienes a favor, qué te falta, qué banderas rojas ve y qué harías tú en su lugar.
- Con un toque genera un **CV en PDF y Word pensado para los filtros ATS** y una carta de presentación de 150 palabras como máximo.
- La regla dura es que **el CV no inventa nada**. Si la oferta pide algo que no está en tu perfil, no aparece en el CV y te lo dice como hueco.
- Sirve para **cualquier sector**: hostelería, comercio, logística, sanidad, oficina o tecnología. El perfil guarda habilidades, carnés y disponibilidad, y el evaluador conoce las banderas rojas de cada tipo de oferta, como pagar el uniforme o trabajar sin contrato.

Proyecto de portfolio de Alberto ([github.com/albertocll](https://github.com/albertocll)). Backend propio en Spring Boot con PostgreSQL y app en React Native con Expo.

---

## 🚀 Cómo se usa

1. **Instala el APK de prueba** en tu Android (o abre la [demo en el navegador](#-demo)). Entras con cualquier email y contraseña: es el modo demo, con datos de ejemplo.
2. **Rellena tu perfil una vez**: habilidades con nivel, experiencia, formación, idiomas, carnés, disponibilidad, salario mínimo y modalidad. La app te avisa de lo que te falta para que la IA tenga lo que necesita.
3. **Pega el texto de una oferta** en Evaluar. El semáforo te dice si encaja contigo, qué tienes a favor, qué te falta, qué banderas rojas ve y qué harías en tu lugar.
4. **Genera el CV** para esa oferta: PDF y Word pensados para ATS, más una carta de presentación de 150 palabras como máximo. La candidatura queda guardada con su estado.

Si la oferta pide algo que no está en tu perfil, no aparece en el CV y te lo dice como hueco. Con la app de verdad (servidor en marcha) el análisis lo hace la IA; en el modo demo el semáforo y el CV de una oferta nueva son de ejemplo.

---

## 📍 Estado del proyecto

A 9 de diciembre de 2026, el código de la app y del servidor está terminado y probado. Lo que falta es ponerlo en internet y en Google Play, y eso depende de cuentas de pago y de la ficha de la tienda.

| | Estado |
|---|---|
| Servidor (API, base de datos, IA, CV en PDF y Word, planes) | Hecho y con tests. Funciona en local con Docker |
| App Android (cuatro pestañas, Premium, modo oscuro, exportar y borrar datos) | Hecha y con tests |
| Web de presentación, privacidad, términos y borrado de cuenta | Publicada en [GitHub Pages](https://albertocll.github.io/LuzVerde/) |
| APK de prueba | Publicado en [Releases](https://github.com/albertocll/LuzVerde/releases/tag/apk-demo), en modo demo |
| Servidor en internet (Railway) | Preparado (`railway.json`), sin desplegar |
| Publicación en Google Play | Preparada (`eas.json`, textos e imágenes), sin subir |
| Cobro de Premium | Programado y apagado hasta tener la cuenta de Play |

### el APK de prueba

<p align="center">
  <a href="https://albertocll.github.io/LuzVerde/descargar/"><img src="docs/img/qr-apk.png" alt="Código QR que descarga el APK de prueba" width="180"></a>
</p>

Escanea el código con el móvil o [descarga el APK](https://github.com/albertocll/LuzVerde/releases/download/apk-demo/LuzVerde-demo.apk) y ábrelo. Android pedirá permiso para instalar apps de fuera de Play Store. Solo funciona en móviles Android de 64 bits.

El APK es la app real en **modo demo**: entras con cualquier email y contraseña, y las candidaturas, el perfil, las evaluaciones y los CV son datos de ejemplo que vuelven a empezar cada vez que cierras la app. No llama a ningún servidor ni a la IA, así que el semáforo y el CV de una oferta nueva son de ejemplo, no un análisis de verdad. Para ver la IA funcionando hay que arrancar el servidor en local con una clave de Anthropic (ver [puesta en marcha](#-puesta-en-marcha)).

### lo que falta

- **Desplegar el servidor en Railway** con PostgreSQL y la clave de Anthropic con límite de gasto. Hasta entonces la app de verdad no tiene a qué conectarse fuera de un ordenador.
- **Subir la app a Google Play**: generar el AAB con EAS, prueba cerrada con testers y ficha de la tienda.
- **Activar Premium**: crear la suscripción `luzverde_premium` en Play Console y dar al servidor la cuenta de servicio de Google.

---

## 📱 Pantallas

<p align="center">
  <img src="docs/img/demo.gif" alt="Recorrido por la app: login, candidaturas, evaluación de una oferta con semáforo verde, CV adaptado y perfil" width="320">
</p>

<p align="center"><em>Login, candidaturas, evaluación de una oferta, CV adaptado y perfil, en 19 segundos.</em></p>

| Candidaturas | Evaluar oferta | Resultado | CV adaptado | Perfil |
|:---:|:---:|:---:|:---:|:---:|
| ![Candidaturas](docs/img/candidaturas.png) | ![Evaluar](docs/img/evaluar.png) | ![Evaluación verde](docs/img/evaluacion.png) | ![CV](docs/img/cv.png) | ![Perfil](docs/img/perfil.png) |

Las capturas salen del **modo demo**, con datos inventados. Para probarla tú en el navegador, mira la [demo](#-demo).

---

## 🎮 Demo

Sin instalar nada, la [web](https://albertocll.github.io/LuzVerde/) trae una demo jugable del semáforo: tres ofertas de ejemplo de sectores distintos (dependienta de moda, programador junior y camarero de eventos). Toca las luces y verás el veredicto, los pros, los huecos y la acción recomendada de cada una. No llama a ningún servidor: todo pasa en tu navegador.

La app completa también se prueba en el navegador, con datos de ejemplo y sin backend:

```bash
cd mobile
npm install
npm run web:demo
```

Entra con cualquier email y contraseña. El modo demo no entra en la build de producción: solo se activa con `EXPO_PUBLIC_DEMO=1` y Metro elimina ese código de la build normal.

La demo web completa aún no está publicada en GitHub Pages: de momento se arranca en local. Publicarla es una decisión pendiente (ver [decisión 18](docs/decisiones.md)).

---

## ✨ Características

- 📋 **Candidaturas** con cinco estados (pendiente, enviada, esperando respuesta, entrevista, descartada), filtros y resumen de un vistazo
- 🚦 **Evaluador de ofertas con IA**: semáforo, pros, huecos, banderas rojas y acción recomendada
- 📄 **CV para ATS** en PDF (texto seleccionable) y DOCX, una columna, sin tablas ni gráficos
- ✉️ **Carta de presentación** de 150 palabras como máximo, lista para compartir
- 🛡️ **GuardianVeracidad**: comprueba en el servidor que el CV y la carta no mencionan nada que no esté en tu perfil
- 👤 **Perfil profesional** para cualquier oficio: habilidades por niveles, experiencia, proyectos y logros, formación, idiomas, carné de conducir, vehículo propio, disponibilidad, salario mínimo y modalidad
- 📊 **Barra de progreso del perfil** que te dice qué rellenar para que la IA tenga lo que necesita
- 🔐 **Autenticación JWT**, token en el almacén seguro de Android y límite de intentos de login
- ⭐ **Plan gratis y Premium**: 3 usos de IA al día gratis y 30 con LuzVerde Premium, una suscripción mensual de Google Play que el servidor comprueba con Google antes de activarla
- 🔑 **Tu propia clave de IA**: pega una clave de Gemini, Qwen, DeepSeek o Claude en Perfil y tus consultas van a tu cuenta, sin el límite diario de la app
- 💸 **Gasto de IA controlado**: límite por usuario, 300 usos al día entre todos y tope de tokens por llamada
- 🗂 **Tus datos son tuyos**: exportar todo en JSON y borrar la cuenta, una evaluación o un CV desde la app
- 🌙 **Modo oscuro** que sigue el tema del sistema
- ♿ **Accesible**: roles, estados y etiquetas en botones, chips, campos y semáforo

---

## 🛠 Stack tecnológico

### Backend
- **Lenguaje:** Java 21
- **Framework:** Spring Boot 3.5 (Web, Data JPA, Security, Validation, Actuator)
- **Base de datos:** PostgreSQL 17 con migraciones de Flyway
- **Autenticación:** JWT (jjwt) con BCrypt
- **IA:** API de Claude (`claude-haiku-5-5`) con salida forzada por herramienta y esquema JSON fijo
- **Documentos:** OpenPDF para el PDF y Apache POI para el DOCX
- **Documentación de la API:** OpenAPI con Swagger UI (springdoc)
- **Tests:** JUnit 5, MockMvc y PostgreSQL 17 real con Testcontainers, cobertura con JaCoCo

### App móvil
- **Framework:** React Native 0.88 con Expo SDK 58
- **Navegación:** Expo Router (pestañas y pilas)
- **Lenguaje:** TypeScript 6
- **Almacenamiento seguro:** `expo-secure-store` (Keystore de Android)
- **Web:** `react-native-web` para la vista previa y el modo demo
- **Tests:** Jest y Testing Library

### Calidad y seguridad
- **CI:** GitHub Actions en cada push (tests del backend con cobertura mínima del 70 %, typecheck y tests de la app)
- **Análisis:** CodeQL con consultas `security-extended`
- **Secretos:** gitleaks en cada push
- **Dependencias:** Dependabot semanal y OWASP Dependency-Check cada lunes y en cada cambio del `pom.xml`

---

## 🏗 Arquitectura

```mermaid
flowchart LR
    App["📱 App Expo<br/>React Native + TypeScript"] -- "REST + JWT" --> API["☕ API Spring Boot"]
    API --> DB[("🐘 PostgreSQL")]
    API -- "Evaluar oferta / generar CV" --> Claude["🤖 API de Claude"]
    API --> Guardian["🛡️ GuardianVeracidad"]
    Guardian --> Docs["📄 PDF y DOCX"]
```

La clave de la API de Claude vive solo en el servidor. La app nunca la ve. Más detalle en [arquitectura](docs/arquitectura.md).

---

## 📁 Estructura del repositorio

```
LuzVerde/
├── backend/                 API REST en Spring Boot
│   └── src/main/java/es/albertocll/luzverde/
│       ├── auth/            Registro, login y límite de intentos
│       ├── candidatura/     CRUD de candidaturas
│       ├── perfil/          Perfil profesional
│       ├── evaluacion/      Evaluador de ofertas
│       ├── cv/              Generador de CV, GuardianVeracidad y renderizadores
│       ├── ia/              Cliente de Claude y límite de usos
│       ├── plan/            Plan gratis y Premium, compras de Google Play
│       ├── cuenta/          Exportar datos y borrar la cuenta
│       ├── seguridad/       JWT
│       └── error/           Manejador de errores
├── mobile/                  App React Native (Expo)
│   ├── src/app/             Pantallas (Expo Router)
│   ├── src/componentes/     Semáforo, avisos y componentes de interfaz
│   └── src/demo/            API falsa del modo demo (solo web:demo)
├── docs/                    Arquitectura, decisiones, seguridad, interfaz y privacidad
│   └── img/                 Mockup, GIF de la demo y capturas del README
├── web/                     Web en GitHub Pages: presentación, legales y descargar/
├── .github/                 CI, CodeQL, Dependabot, publicación de la web y plantillas
├── docker-compose.yml       PostgreSQL y backend para desarrollo local
└── .env.example             Variables de entorno de ejemplo
```

---

## ⚙ Puesta en marcha

### Requisitos
- Docker
- Node.js 22 para la app
- Java 21 y Maven solo si vas a ejecutar el backend fuera de Docker
- Android Studio con un emulador para probar la app en Android

### Backend

1. Clona el repositorio:
   ```bash
   git clone https://github.com/albertocll/LuzVerde.git
   cd LuzVerde
   ```

2. Copia `.env.example` como `.env` y rellena `DB_PASSWORD` y `JWT_SECRET`. Para la clave JWT vale `openssl rand -base64 48`. Si quieres que el servidor tenga IA propia, añade la clave de tu proveedor (por ejemplo `ANTHROPIC_API_KEY` o `GEMINI_API_KEY` con `IA_PROVEEDOR=gemini`).

3. Levanta la base de datos y el backend:
   ```bash
   docker compose up --build
   ```

   O solo la base de datos, y el backend desde el IDE:
   ```bash
   docker compose up db
   cd backend
   mvn spring-boot:run
   ```

   En este segundo caso el backend necesita `DB_PASSWORD` y `JWT_SECRET` en el entorno.

4. La API queda en `http://localhost:8080` y la documentación en `http://localhost:8080/swagger-ui.html`.

Sin clave de IA en el servidor todo funciona. El evaluador y el CV responden 503, salvo para quien ponga su propia clave en la app.

### App en el emulador de Android

1. Con el backend arrancado, abre un emulador desde el Device Manager de Android Studio.
2. En otra terminal:
   ```bash
   cd mobile
   npm install
   npx expo start --android
   ```

En el emulador, `http://10.0.2.2:8080` apunta al backend de tu ordenador. La URL se cambia desde la app (Perfil o el desplegable Servidor del login) o con `EXPO_PUBLIC_API_URL`.

### Scripts de la app

| Script | Qué hace |
|---|---|
| `npm run android` | Arranca Expo y abre la app en Android |
| `npm run web` | Arranca la app en el navegador contra el backend |
| `npm run web:demo` | Arranca la app en el navegador con datos inventados |
| `npm run export:demo` | Genera la web del modo demo en `dist-demo/` |
| `npm run typecheck` | Comprueba los tipos |
| `npm test` | Ejecuta los tests |

### Builds con EAS

`mobile/eas.json` tiene tres perfiles:

| Perfil | Sale | Entorno | Backend |
|---|---|---|---|
| `desarrollo` | APK | `desarrollo` | Se cambia desde la app |
| `preview` | APK | `produccion` | Fijo, `EXPO_PUBLIC_API_URL` |
| `production` | AAB para Google Play | `produccion` | Fijo, `EXPO_PUBLIC_API_URL` |

En producción la app no enseña el campo Servidor y usa siempre la URL de la build. `EXPO_PUBLIC_API_URL` se crea en expo.dev (Environment variables) y tiene que ser `https`: si no, `scripts/comprobar-entorno.js` para la build antes de empezar.

```bash
cd mobile
npx eas-cli build --platform android --profile production
```

### Compilar el APK de prueba

El APK de prueba se compila en GitHub Actions con el workflow `apk-demo.yml` de la rama `apk-demo`, que lo publica en la prerelease [apk-demo](https://github.com/albertocll/LuzVerde/releases/tag/apk-demo). Para hacerlo en tu ordenador hace falta Android Studio (SDK de Android y JDK 21):

```bash
cd mobile
npm ci
EXPO_PUBLIC_DEMO=1 npx expo prebuild --platform android --no-install
cd android
EXPO_PUBLIC_DEMO=1 NODE_ENV=production ./gradlew assembleRelease -PreactNativeArchitectures=arm64-v8a
```

El APK sale en `mobile/android/app/build/outputs/apk/release/app-release.apk`. Solo se compila para `arm64-v8a`, que cubre los móviles Android de 64 bits.

### Web

La web es HTML estático en `web/`, sin build. El workflow `pages.yml` la copia a la rama `gh-pages` en cada push a `main` que la cambie, y GitHub Pages la sirve en [albertocll.github.io/LuzVerde](https://albertocll.github.io/LuzVerde/). La antigua dirección de Netlify redirige cada página a su equivalente.

---

## 🧪 Tests

```bash
cd backend
mvn verify          # tests, y cobertura mínima del 70 % con JaCoCo

cd ../mobile
npm run typecheck
npm test
```

Los tests del backend arrancan un PostgreSQL 17 en Docker con Testcontainers, el mismo motor que en producción, y simulan la API de Claude. Necesitan Docker abierto, pero no créditos. El informe de cobertura queda en `backend/target/site/jacoco/index.html`.

![Informe de JaCoCo con la cobertura por paquete: 94 % de las líneas](docs/img/cobertura.png)

Pruebas de extremo a extremo con Maestro en `mobile/.maestro` (login, candidaturas y evaluación). Se lanzan en un emulador con `maestro test .maestro`; ver su [LEEME](mobile/.maestro/LEEME.md).

---

## 🚦 Evaluador de ofertas

`POST /evaluaciones` recibe el texto de una oferta, lo compara con tu perfil usando la API de Claude y devuelve un semáforo (`VERDE`, `AMARILLO` o `ROJO`) con pros, huecos, banderas rojas y la acción recomendada.

- El modelo responde llamando a una herramienta con un esquema JSON fijo. La salida siempre tiene la misma forma.
- El texto de la oferta va entre etiquetas y el prompt dice que es un dato, no instrucciones.
- Límite de usos de IA por usuario y día (hora de Madrid): 3 en el plan gratis y 30 en Premium, y tope de tokens por llamada.
- Modelo por defecto `claude-haiku-5-5`. Se cambia con `ANTHROPIC_MODELO`.
- El servidor puede usar otro proveedor con `IA_PROVEEDOR` (`claude`, `gemini`, `deepseek` o `qwen`).

### 🔑 tu propia clave de IA

Cada usuario puede poner su clave de API en Perfil > Tu clave de IA y elegir proveedor: Claude, Gemini, DeepSeek o Qwen. Entonces sus evaluaciones y CV van a su cuenta y no gastan los usos gratis del día.

- La app guarda la clave cifrada en el móvil (SecureStore) y la borra al cerrar sesión.
- Solo viaja en `POST /evaluaciones` y `POST /cv`, en las cabeceras `X-IA-Proveedor` y `X-IA-Clave`. El servidor la usa para esa consulta, no la guarda y no la escribe en los logs.
- Si el proveedor rechaza la clave, la API responde 400 con `AI_KEY_INVALID`. Si la cuenta del usuario llegó a su cuota, 429 con `AI_PROVIDER_QUOTA`.
- Claude usa la API Messages de Anthropic. Gemini, DeepSeek y Qwen usan su API compatible con la de chat de OpenAI. En todos se fuerza la llamada a una herramienta con el mismo esquema JSON.

Gemini tiene cuota gratis al día con una cuenta de Google y Qwen regala una cuota inicial. DeepSeek es de pago pero cuesta céntimos. No hay ninguna API sin límites gratis.

---

## 📄 Generador de CV

`POST /cv` genera un CV adaptado a la oferta en PDF y DOCX, más una carta de presentación.

Formato pensado para ATS: una sola columna, sin tablas, imágenes, iconos ni barras de nivel, Helvetica en el PDF y Arial en el DOCX, apartados con nombres normales (Perfil, Habilidades, Experiencia, Proyectos y logros, Formación, Idiomas, Otros datos) y fechas en formato `MM/AAAA`.

Cómo se asegura que no inventa nada, sin fiarse solo del modelo:

- Puestos, empresas, fechas, títulos y centros salen siempre del perfil. El modelo solo elige el orden y reformula las viñetas.
- Las habilidades del CV son las del perfil con nivel sólido o medio. Si el modelo propone otra, se descarta.
- Cualquier frase que nombre una habilidad, herramienta o carné que pide la oferta y que no tienes se elimina del CV y de la carta, y pasa a la lista de huecos. Una camarera sin coctelería no verá "cócteles de autor" en su CV, igual que un programador sin Kubernetes no lo verá en el suyo.
- Carné de conducir, vehículo propio y disponibilidad van al apartado Otros datos tal cual los escribiste, sin pasar por el modelo.
- Las experiencias y proyectos que el modelo no use se añaden igualmente con tu texto.

Así queda el PDF, generado por `RenderizadorPdf` con un perfil de ejemplo:

<p align="center">
  <img src="docs/img/cv-pdf.png" alt="CV en PDF de una sola columna con apartados Perfil, Tecnologías, Experiencia, Proyectos, Formación e Idiomas" width="560">
</p>

---

## 🔌 API

<details>
<summary>Ver la documentación de Swagger UI</summary>

![Swagger UI con los endpoints de perfil, candidaturas, evaluaciones, CV y autenticación](docs/img/swagger.png)

</details>

Todas las rutas cuelgan de `/api/v1`. Todas salvo `/auth/**`, `/version`, Swagger y `/actuator/health` piden la cabecera `Authorization: Bearer <token>`. Cada usuario solo ve sus datos: lo ajeno responde 404, igual que si no existiera.

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/auth/registro` | Crea una cuenta si el email está libre. Responde igual si ya existe y no devuelve token |
| POST | `/auth/login` | Devuelve un token |
| GET | `/candidaturas?estado=ENVIADA` | Lista tus candidaturas, con filtro opcional por estado |
| GET | `/candidaturas/{id}` | Detalle de una candidatura |
| POST | `/candidaturas` | Crea una candidatura |
| PUT | `/candidaturas/{id}` | Actualiza una candidatura |
| DELETE | `/candidaturas/{id}` | Borra una candidatura |
| GET | `/perfil` | Tu perfil (vacío si no lo has rellenado) |
| PUT | `/perfil` | Crea o sustituye tu perfil |
| POST | `/evaluaciones` | Evalúa una oferta con IA y devuelve semáforo, pros, huecos, banderas rojas y acción recomendada |
| GET | `/evaluaciones` | Tus últimas evaluaciones |
| GET | `/evaluaciones/{id}` | Detalle de una evaluación |
| DELETE | `/evaluaciones/{id}` | Borra una evaluación |
| POST | `/cv` | Genera un CV adaptado a una oferta (PDF y DOCX) y una carta de presentación |
| GET | `/cv` | Tus CV generados |
| GET | `/cv/{id}` | Detalle de un CV, con la carta y los huecos |
| GET | `/cv/{id}/pdf` | Descarga el CV en PDF |
| GET | `/cv/{id}/docx` | Descarga el CV en Word |
| DELETE | `/cv/{id}` | Borra un CV |
| GET | `/plan` | Tu plan (gratis o Premium) y los usos de IA que te quedan hoy |
| POST | `/plan/google-play` | Comprueba una compra de Google Play y activa Premium |
| GET | `/cuenta/exportacion` | Descarga todos tus datos en JSON |
| DELETE | `/cuenta` | Borra la cuenta y todos sus datos |
| GET | `/version` | Versión mínima de la app, para avisar de que hay una nueva |

---

## 🔐 Seguridad

- Contraseñas con BCrypt y tokens JWT firmados con HS256. Se rechazan tokens manipulados y `alg: none`.
- Login bloqueado 15 minutos tras 5 fallos con el mismo email o 20 desde la misma IP.
- Errores sin trazas ni mensajes internos, cabeceras de seguridad y Actuator limitado a `health`.
- Ningún secreto en el repositorio: todo va por variables de entorno, y gitleaks lo comprueba en cada push.

Cada riesgo, su medida y el test que lo cubre están en [seguridad](docs/seguridad.md). Para informar de un fallo, mira [SECURITY.md](SECURITY.md).

---

## 🔧 Variables de entorno

| Variable | Obligatoria | Uso |
|---|---|---|
| `DB_URL` | No | URL JDBC. Por defecto `jdbc:postgresql://localhost:5432/luzverde` |
| `DB_USER` | No | Usuario de PostgreSQL. Por defecto `luzverde` |
| `DB_PASSWORD` | Sí | Contraseña de PostgreSQL |
| `JWT_SECRET` | Sí | Clave en Base64 de al menos 32 bytes para firmar los tokens |
| `JWT_EXPIRACION_MINUTOS` | No | Duración del token. Por defecto 1440 (un día) |
| `PORT` | No | Puerto HTTP. Por defecto 8080 |
| `FORWARD_HEADERS_STRATEGY` | No | `native` detrás del proxy de Railway. Por defecto `none` |
| `IA_PROVEEDOR` | No | IA del servidor para quien no trae su clave: `claude`, `gemini`, `deepseek` o `qwen`. Por defecto `claude` |
| `ANTHROPIC_API_KEY` | Si `IA_PROVEEDOR=claude` | Clave de la API de Claude |
| `GEMINI_API_KEY` | Si `IA_PROVEEDOR=gemini` | Clave de Google AI Studio |
| `DEEPSEEK_API_KEY` | Si `IA_PROVEEDOR=deepseek` | Clave de DeepSeek |
| `QWEN_API_KEY` | Si `IA_PROVEEDOR=qwen` | Clave de Alibaba Cloud Model Studio |
| `ANTHROPIC_MODELO` | No | Modelo de Claude. Por defecto `claude-haiku-5-5` |
| `GEMINI_MODELO` | No | Modelo de Gemini. Por defecto `gemini-flash-latest` |
| `DEEPSEEK_MODELO` | No | Modelo de DeepSeek. Por defecto `deepseek-flash` |
| `QWEN_MODELO` | No | Modelo de Qwen. Por defecto `qwen-plus` |
| `QWEN_URL` | No | Endpoint de Qwen. Por defecto el de Singapur (`dashscope-intl`) |
| `IA_MAX_TOKENS` | No | Tope de tokens de salida por llamada. Por defecto 2048 (antes `ANTHROPIC_MAX_TOKENS`, que sigue valiendo) |
| `LIMITE_IA_GLOBAL_DIARIO` | No | Usos al día entre todos con la clave del servidor. Por defecto 300 |
| `LIMITE_IA_GRATIS` | No | Usos de IA al día en el plan gratis. Por defecto 3 |
| `LIMITE_IA_PREMIUM` | No | Usos de IA al día en Premium. Por defecto 30 |
| `GOOGLE_PLAY_CREDENCIALES` | Para cobrar | JSON de la cuenta de servicio de Google Cloud en Base64. Vacío desactiva los pagos |
| `GOOGLE_PLAY_PAQUETE` | No | Paquete Android. Por defecto `es.albertocll.luzverde` |
| `GOOGLE_PLAY_PRODUCTO` | No | Id de la suscripción en Play Console. Por defecto `luzverde_premium` |

En la app (se fijan al construir):

| Variable | Uso |
|---|---|
| `EXPO_PUBLIC_ENTORNO` | `desarrollo` (por defecto) o `produccion`. La ponen los perfiles de `eas.json` |
| `EXPO_PUBLIC_API_URL` | URL del backend. Obligatoria y `https` en producción |

---

## 🗺 Hoja de ruta

- [x] **Fase 1.** Backend base: registro y login, candidaturas, perfil, tests y Swagger
- [x] **Fase 2.** Evaluador de ofertas con la API de Claude
- [x] **Fase 3.** Generador de CV compatible con ATS
- [x] **Fase 4.** App React Native
- [x] **Extra.** Cualquier sector, plan Premium, exportar y borrar datos, modo oscuro y APK de prueba
- [ ] **Fase 5.** Despliegue en Railway. Preparado, falta crear el servicio
- [ ] **Fase 6.** Publicación en Google Play. Preparada, falta la cuenta de Play Console

El detalle está en la [hoja de ruta](docs/hoja-de-ruta.md).

---

## 📚 Documentación

| Documento | Contenido |
|---|---|
| [Arquitectura](docs/arquitectura.md) | Piezas, modelo de datos, flujos y pruebas |
| [Decisiones](docs/decisiones.md) | Qué se eligió y por qué |
| [Seguridad](docs/seguridad.md) | Riesgos, medidas y la prueba que cubre cada una |
| [Interfaz](docs/ux.md) | Principios, pantallas, onboarding y accesibilidad |
| [Privacidad](docs/privacidad.md) | Borrador de política para Google Play |
| [Hoja de ruta](docs/hoja-de-ruta.md) | Qué está hecho y qué falta |
| [Cómo contribuir](CONTRIBUTING.md) | Ramas, commits y pull requests |
| [Cambios](CHANGELOG.md) | Historial de versiones |

---

## 📜 Licencia

Código abierto con licencia [MIT](LICENSE). Puedes usarlo, cambiarlo y publicarlo, también con fines comerciales, siempre que mantengas el aviso de copyright.

---

## 👤 Autor

**Alberto** · [GitHub](https://github.com/albertocll)
