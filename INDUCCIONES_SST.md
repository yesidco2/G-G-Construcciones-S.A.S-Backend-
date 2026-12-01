# Módulo de inducciones SST

## Objetivo

Registrar inducciones por obra sin convertir la validación de una entrega en autorización automática para iniciar una tarea. El responsable SST controla contenido, asignación y revisión; el trabajador accede mediante enlace compartido y PIN individual, sin cuenta Supabase.

## Modelo

- **Material:** contenido y cuestionario versionados.
- **Asignación:** instancia de un material para una obra y cuadrilla.
- **Trabajador asignado:** nombre, número diferenciador, verificador de PIN y estado.
- **Respuesta:** selección e intentos por pregunta.
- **Entrega:** envío idempotente con evidencia privada.
- **Revisión:** decisión, responsable, fecha y observación.

Estados: `PENDIENTE`, `POR_REVISAR`, `VALIDADA` y `CORRECCION`.

## Flujo del responsable

1. Consulta/publica un material en la obra.
2. Crea una asignación con los nombres de la cuadrilla.
3. Recibe un enlace/QR compartido y PIN únicos visibles al crearlos.
4. Consulta estados y detalles.
5. Regenera un PIN si es necesario; el anterior queda inválido.
6. Revisa cuestionario y evidencia.
7. Valida o devuelve con observación.
8. Cierra la asignación para invalidar enlace y tokens vigentes.

Todas las rutas comprueban que el actor pueda gestionar la obra.

## Flujo del trabajador

1. Abre `#induccion/{asignacion}`.
2. Busca y selecciona su nombre.
3. Verifica el PIN y recibe un token temporal.
4. Lee el material y responde el cuestionario.
5. Reintenta únicamente respuestas incorrectas; los aciertos permanecen.
6. Adjunta una foto del EPP y envía con una referencia UUID.
7. Si recibe corrección, sustituye la foto sin repetir el cuestionario aprobado.

## API del panel

Prefijo: `/api/panel/obras/{obra}/inducciones`.

| Método y ruta relativa | Propósito |
| --- | --- |
| `GET /catalogo` | Lista materiales disponibles. |
| `POST /catalogo` | Publica una nueva versión. |
| `GET /asignaciones` | Lista asignaciones y contadores. |
| `POST /asignaciones` | Crea asignación y devuelve acceso compartido/PIN iniciales. |
| `POST /asignaciones/{id}/cerrar` | Cierra e invalida accesos. |
| `GET /asignaciones/{id}/trabajadores` | Lista la cuadrilla y sus estados. |
| `GET /asignaciones/{id}/trabajadores/{persona}` | Detalle, material, respuestas e historial. |
| `POST /asignaciones/{id}/trabajadores/{persona}/pin` | Regenera el PIN. |
| `POST /asignaciones/{id}/trabajadores/{persona}/foto` | Obtiene evidencia privada de una entrega. |
| `POST /asignaciones/{id}/trabajadores/{persona}/revision` | Valida o devuelve una entrega. |
| `GET /historico` | Resume todas las jornadas de la obra y sus porcentajes de entrega/validación. |
| `GET /asignaciones/{id}/historico` | Devuelve la fotografía histórica de la jornada, participantes, respuestas e informes emitidos. |
| `GET /asignaciones/{id}/informe/general.pdf` | Genera el informe general sin fotografías. |
| `GET /asignaciones/{id}/informe/evidencias.pdf` | Genera el informe privado con evidencias fotográficas. |

## Histórico, métricas e informes

- Una asignación cerrada es una jornada histórica de solo lectura. Los pendientes se presentan como `NO_REALIZO` sin alterar el estado operativo guardado.
- **Entregó** significa que existe al menos una entrega; **completó** significa exclusivamente que el estado final es `VALIDADA`.
- Los porcentajes usan como denominador todos los trabajadores asignados y redondean al entero más cercano.
- Los registros anteriores a V24 aparecen automáticamente: no requieren migración destructiva ni regeneración.
- Los dos PDF incluyen código único, fecha en `America/Bogota`, generador y huella SHA-256. Cada generación queda auditada en `apoyo.sst_informe_auditoria`.
- El informe general contiene métricas, estados y trazabilidad del cuestionario, sin fotos. El informe de evidencias contiene las fotos privadas y la huella individual de cada archivo.
- Ambos informes requieren acceso vigente a la obra; no se exponen por rutas públicas ni por el acceso temporal del trabajador.

## API del trabajador

Prefijo: `/api/inducciones/{asignacion}`.

| Método y ruta relativa | Propósito |
| --- | --- |
| `GET /nombres?buscar=&pagina=0` | Busca en toda la cuadrilla; solo devuelve nombre y diferenciador. |
| `POST /acceso` | Verifica `{ trabajador, pin }` y devuelve token. |
| `GET /entrega` | Devuelve material, progreso, respuestas propias y estado. |
| `POST /respuestas` | Evalúa `{ pregunta, opcion }`. |
| `POST /entrega` | Multipart con `referencia` UUID y `archivo`. |
| `GET /foto` | Devuelve la evidencia propia vigente. |

Después del acceso, todas las operaciones usan `X-Induccion-Token`.

## Seguridad y privacidad

- PIN de seis dígitos generado criptográficamente; solo se muestra al emitirlo.
- Verificador protegido con `APP_SST_PIN_SECRET`; no se guarda PIN en texto claro.
- Límite de intentos y bloqueo temporal.
- Token opaco limitado a asignación/persona y revocado al cerrar o regenerar PIN.
- Fotos privadas con `no-store`.
- La lista compartida no expone PIN, respuestas, estados, documentos ni cédulas.
- Logs HTTP detallados permanecen desactivados para evitar información sensible.

## Idempotencia y concurrencia

El cliente genera una `referencia` UUID por envío. Reintentar la misma operación no crea una entrega duplicada. Una revisión identifica la entrega exacta y rechaza decisiones desactualizadas. Si falla la foto, las respuestas aprobadas permanecen guardadas.

## Contenido inicial

El material de trabajo en alturas es un ejemplo pendiente de revisión del responsable SST. No debe utilizarse como autorización, certificación ni sustituto de la evaluación de riesgos específica de la obra.

## Verificación mínima

- Un QR por asignación y PIN distinto por trabajador.
- PIN ajeno rechazado y PIN anterior invalidado al regenerar.
- Aciertos conservados al corregir preguntas.
- Envío bloqueado sin cuestionario completo o foto.
- Reenvío tras observación sin repetir cuestionario.
- Aislamiento de fotos/respuestas entre trabajadores.
- Denegación para un gestor sin permisos sobre la obra.
- Cierre que invalida lista, tokens y cambios.
