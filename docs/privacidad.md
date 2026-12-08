# política de privacidad (borrador)

Borrador para la ficha de Google Play y la sección de seguridad de datos. No es un texto legal revisado. Hay que completarlo antes de publicar la app.

Última actualización: pendiente

## quién es el responsable

Alberto [apellidos], [email de contacto]. Luz Verde es un proyecto personal.

## qué datos se recogen

- Cuenta: nombre, email y contraseña. La contraseña se guarda cifrada con BCrypt y nadie puede leerla.
- Perfil profesional: titular, teléfono, LinkedIn, web o portfolio, ubicación, disponibilidad, carné de conducir, vehículo propio, salario mínimo, modalidad, habilidades, experiencia, formación, proyectos y logros e idiomas. Todo lo escribe el usuario y todos los campos son opcionales.
- Candidaturas: empresa, puesto, enlace, estado, fecha y notas.
- Ofertas que el usuario pega para evaluarlas o para generar un CV, con el resultado de la evaluación y los CV generados.
- Suscripción Premium, si se compra: el producto, su estado, la fecha en que vence y el token de compra de Google Play. Los datos de pago los gestiona Google y la app no los ve.

La app no recoge ubicación del dispositivo, contactos, fotos ni identificadores publicitarios. No usa analítica ni publicidad.

## para qué se usan

Para guardar las candidaturas del usuario, evaluar ofertas contra su perfil y generar su CV. No se usan para nada más y no se venden.

## con quién se comparten

- Proveedor de IA: el texto de la oferta y el perfil se envían a la API de IA para hacer la evaluación o el CV. Por defecto es Anthropic (Claude). Si el usuario pone su propia clave, los datos van al proveedor que él elija (Anthropic, Google, DeepSeek o Alibaba Cloud) con su cuenta y bajo las condiciones de ese proveedor. [Comprobar y enlazar la política de uso de datos de cada API.]
- La clave de IA propia se guarda cifrada en el móvil del usuario. El servidor la recibe en cada consulta de IA, la usa solo para esa consulta y no la guarda ni la registra.
- Railway: aloja el servidor y la base de datos. [Indicar región.]
- Google Play: cobra la suscripción Premium. El servidor le consulta el estado de la compra con el token. Al comprar, la app envía a Google un identificador anónimo de la cuenta (un hash), nunca el email.

## cuánto tiempo se guardan

Mientras la cuenta exista. Desde Perfil, "Borrar cuenta y datos" borra al momento la cuenta, el perfil, las candidaturas, las evaluaciones, los CV, el registro de usos de IA y la suscripción guardada (`DELETE /api/v1/cuenta`). Borrar la cuenta no cancela el cobro: la suscripción se cancela en Play Store, en Pagos y suscripciones. No quedan copias en la base de datos. También se puede borrar una evaluación o un CV suelto desde su pantalla.

## derechos

Desde Perfil, "Exportar mis datos" descarga al momento un JSON con la cuenta, el perfil, las candidaturas, las evaluaciones con el texto de cada oferta, los CV y los usos de IA (`GET /api/v1/cuenta/exportacion`). Eso cubre el acceso y la portabilidad. El usuario también puede pedir acceso, rectificación, supresión, portabilidad y oposición escribiendo a [email]. También puede reclamar ante la Agencia Española de Protección de Datos (aepd.es).

## seguridad

Las comunicaciones van cifradas por HTTPS. El token de sesión se guarda en el almacén seguro del móvil. Más detalle en [seguridad.md](seguridad.md).
