# Referencia funcional de la API

La fuente ejecutable del contrato es OpenAPI (`/v3/api-docs`). Esta guía agrupa las rutas por dominio y explica su modelo de acceso.

## Acceso público

| Método y ruta | Propósito |
| --- | --- |
| `GET /api/institucional` | Información institucional. |
| `GET /api/datos-legales` | Datos legales públicos. |
| `POST /api/contacto` | Solicitud de contacto con consentimiento y CAPTCHA cuando aplica. |
| `POST /api/newsletter` | Suscripción con consentimiento y CAPTCHA. |
| `GET /api/chat/config` | Indica si está disponible el proveedor generativo. |
| `POST /api/chat` | Consulta al motor local/Gemini con las reglas de consentimiento. |
| `POST /api/obras/seguimiento` | Consulta una obra mediante código enviado en JSON. |
| `POST /api/obras/seguimiento/fotos/{fotoId}` | Descarga autorizada por código. |
| `POST /api/obras/seguimiento/documentos/{id}` | Descarga autorizada por código. |
| `GET /api/cotizaciones/catalogo` | Catálogo y tarifas vigentes. |
| `POST /api/cotizaciones/vista-previa` | Calcula una cotización sin persistirla. |
| `POST /api/cotizaciones/pdf` | Genera el documento PDF. |
| `POST /api/auth/password-reset` | Solicita recuperación con respuesta no enumerativa. |

## Autenticación

| Método y ruta | Requisito |
| --- | --- |
| `POST /api/auth/captcha/verify` | Token Turnstile, acción `login`. |
| `POST /api/auth/session` | Bearer Supabase y ticket CAPTCHA. |
| `GET /api/auth/me` | Bearer Supabase y sesión verificada. |

## Panel de obras

`/api/panel/**` exige rol `ADMIN` o `INGENIERO`, sesión verificada y permisos sobre la obra.

| Rutas | Operaciones |
| --- | --- |
| `/api/panel/obras` | Listar y crear. |
| `/api/panel/obras/{obraId}` | Consultar, reemplazar, actualizar parcialmente o eliminar lógicamente. |
| `/api/panel/obras/{obraId}/estado` | Cambiar estado. |
| `/api/panel/obras/{obraId}/progreso` | Actualizar porcentaje. |
| `/api/panel/obras/{obraId}/codigo-seguimiento` | Rotar código. |
| `/api/panel/obras/{obraId}/ingenieros/{usuarioId}` | Asignar responsable. |
| `/api/panel/obras/{obraId}/fotos/**` | Listar, cargar, leer y eliminar fotos. |
| `/api/panel/obras/{obraId}/documentos/**` | Listar, cargar y leer documentos. |
| `/api/panel/perfil` | Actualizar perfil/foto y consultar foto. |

`GET /api/panel/obras/clientes` es exclusivo de `ADMIN`.

## Administración

- `/api/admin/usuarios`: consultar y actualizar cuentas.
- `/api/admin/autorizados`: crear, listar y revocar autorizaciones.
- `/api/admin/consultas-chat`: historial paginado, exclusivo de `ADMIN`.

## Inducciones

El contrato completo está en [Inducciones SST](../INDUCCIONES_SST.md). Las rutas del panel parten de `/api/panel/obras/{obra}/inducciones`; las públicas, de `/api/inducciones/{asignacion}`.

## Encabezados

| Encabezado | Aplicación |
| --- | --- |
| `Authorization: Bearer <JWT>` | Rutas de personal autenticado. |
| `X-Captcha-Token` | Formularios públicos protegidos. |
| `X-Induccion-Token` | Operaciones del trabajador sobre su entrega. |
| `If-Match` | Control de concurrencia cuando el recurso lo implemente. |

## Errores

La API devuelve JSON con `timestamp`, `status`, `error`, `message` y `path` en errores generales. Algunos flujos agregan `code`. Los clientes deben tomar decisiones principalmente por status/code y tratar `message` como texto para el usuario.

