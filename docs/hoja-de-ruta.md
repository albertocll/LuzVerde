# hoja de ruta

Actualizada el 8 de diciembre de 2026. Lo que está hecho y lo que falta, agrupado igual que los milestones de GitHub.

## hecho

- Fases 1 a 4: registro y login, candidaturas, perfil, evaluador de ofertas con Claude, CV en PDF y DOCX para ATS y app Expo con cuatro pestañas.
- Cualquier sector: el perfil guarda habilidades, carnés, vehículo y disponibilidad, y los prompts valen para cualquier oficio.
- Plan gratis (3 usos de IA al día) y Premium (30), con la compra comprobada contra Google Play. El cobro está apagado hasta configurar Play Console.
- Migraciones con Flyway, IP real del cliente detrás del proxy, límite de registros por IP y auditoría de seguridad de diciembre.
- Perfiles de entorno de la app y `eas.json` para APK y AAB.
- Borrar la cuenta, exportar los datos y borrar evaluaciones y CV sueltos.
- Selector de fecha nativo, modo oscuro y pruebas de extremo a extremo con Maestro.
- Web de presentación con privacidad, términos y borrado de cuenta en [GitHub Pages](https://albertocll.github.io/LuzVerde/), con la antigua dirección de Netlify redirigiendo a ella.
- [APK de prueba](https://albertocll.github.io/LuzVerde/descargar/) en modo demo, con datos de ejemplo y sin servidor.

## fase 5: despliegue

Backend y PostgreSQL en Railway y app funcionando contra él. `railway.json` ya está en la raíz del repositorio.

- Desplegar backend y PostgreSQL en Railway. Necesita una acción de Alberto.
- Configurar la clave de Anthropic con límite de gasto. Necesita una acción de Alberto.
- Probar la app completa contra el backend desplegado.

## fase 6: google play

AAB con EAS Build en prueba cerrada, con privacidad y seguridad de datos preparadas.

- Generar el AAB con EAS (`eas init` y build `production`). Necesita una acción de Alberto.
- Rellenar la sección de seguridad de datos con la política ya publicada. Necesita una acción de Alberto.
- Confirmar requisitos de testers y subir a prueba cerrada. Necesita una acción de Alberto.
- Ficha de Google Play: capturas, descripción e icono. El icono y el gráfico están en `docs/marca/`.
- Crear la suscripción `luzverde_premium` y dar al servidor la cuenta de servicio de Google (`GOOGLE_PLAY_CREDENCIALES`). Necesita una acción de Alberto.

## calidad y ux

- Revisión de UX en un Android real o en el emulador.
- Modo oscuro en un Android real (probado en la web del modo demo).

## siguiente etapa

Ofertas de fuentes oficiales y avisos. No empezar sin orden de Alberto.

- Estudiar la cobertura en Sevilla de las APIs oficiales de ofertas. Necesita una acción de Alberto.
- Avisos de ofertas en verde por push y por Telegram. Necesita una acción de Alberto.
