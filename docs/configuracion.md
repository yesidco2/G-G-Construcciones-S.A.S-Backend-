# Configuración del backend

## Principios

- Usa `.env.example` como plantilla y conserva `.env` fuera de Git.
- En producción configura secretos en Render, no en archivos versionados.
- No cambies peppers/secretos persistentes sin un plan de rotación.
- Frontend y backend deben apuntar al mismo proyecto Supabase.

## Variables esenciales

| Variable | Descripción |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` en local; `prod` en despliegue. |
| `DB_URL` | JDBC PostgreSQL, normalmente con `sslmode=require` para Supabase. |
| `DB_USER`, `DB_PASSWORD` | Credenciales de conexión. |
| `SUPABASE_URL` | URL pública del proyecto de identidad. |
| `SUPABASE_PUBLISHABLE_KEY` | Clave publicable usada para verificar con Supabase. |
| `SUPABASE_SECRET_KEY` | Clave secreta de Supabase exclusiva del backend para altas de ingenieros. |
| `APP_CORS_ALLOWED_ORIGINS` | Orígenes exactos separados por coma, sin rutas Markdown. |
| `APP_ADMIN_EMAILS` | Correos iniciales autorizados como administradores. |
| `APP_TRACKING_CODE_PEPPER` | Secreto estable de al menos 32 bytes para códigos de seguimiento. |
| `APP_SST_PIN_SECRET` | Secreto estable de al menos 32 bytes para PIN de inducciones. |

## CAPTCHA

| Variable | Uso |
| --- | --- |
| `APP_CAPTCHA_ENABLED` | Activa Turnstile. |
| `APP_CAPTCHA_PROVIDER` | Debe ser `turnstile` con la implementación actual. |
| `APP_CAPTCHA_SECRET` | Clave secreta del widget. |
| `APP_CAPTCHA_EXPECTED_HOSTNAMES` | Hostnames autorizados, sin protocolo ni ruta. |
| `APP_CAPTCHA_TICKET_TTL_SECONDS` | Vigencia del ticket de login; valor predeterminado 120. |

## Correo

Configura `APP_MAIL_FROM`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_AUTH`, `SMTP_STARTTLS_ENABLE`, `SMTP_STARTTLS_REQUIRED` y los timeouts `SMTP_*_TIMEOUT_MS`. En planes de hosting que bloqueen SMTP saliente, la aplicación puede iniciar, pero el envío directo no funcionará; la autenticación por correo puede delegarse en el SMTP configurado en Supabase.

### Invitaciones a ingenieros

En Supabase Auth, configura **Site URL** con la URL completa del frontend (incluida la subruta si corresponde). En la plantilla **Invite user**, usa este enlace para que la persona confirme su correo y cree su contraseña en el portal.

```html
<a href="{{ .SiteURL }}?token_hash={{ .TokenHash }}#aceptar-invitacion">Aceptar invitación</a>
```

El proveedor SMTP de Supabase Auth debe poder entregar invitaciones a los destinatarios. El alta del portal usa la verificación de correo de Supabase y aplica Turnstile en el inicio de sesión habitual.

## Límites y privacidad

- `APP_RATE_LIMIT_CONTACTO_PER_HOUR`
- `APP_RATE_LIMIT_CHAT_PER_MINUTE`
- `APP_RATE_LIMIT_SEGUIMIENTO_PER_MINUTE`
- `APP_RATE_LIMIT_SEGUIMIENTO_ATTEMPTS_PER_15_MIN`
- `APP_RATE_LIMIT_SEGUIMIENTO_FAILED_PER_15_MIN`
- `APP_RATE_LIMIT_PASSWORD_RESET_PER_HOUR`
- `APP_PRIVACY_POLICY_VERSION`
- `APP_CHAT_LOG_RETENTION_MONTHS`
- `APP_CHAT_LOG_RETENTION_CRON`

Los contadores sensibles se comparten en PostgreSQL.

## Gemini

| Variable | Uso |
| --- | --- |
| `APP_CHAT_GEMINI_ENABLED` | Activa el proveedor externo. |
| `GEMINI_API_KEY` | Secreto del backend; nunca debe ir al frontend. |
| `APP_CHAT_GEMINI_MODEL` | Identificador de un modelo habilitado para la clave/proyecto. |

Si Gemini está desactivado, el motor local por palabras clave continúa disponible.

## Infraestructura

| Variable | Uso |
| --- | --- |
| `PORT` | Puerto HTTP; Render lo establece automáticamente. |
| `APP_TRUSTED_PROXIES` | Regex de proxies realmente controlados. No uses `.*`. |
| `APP_REMOTE_IP_HEADER` | Encabezado confiable detrás del proxy. |
| `APP_SWAGGER_PUBLIC` | Acceso público a OpenAPI/Swagger. Debe ser `false` en producción. |
| `APP_MAX_REQUEST_BODY_SIZE` | Límite general del cuerpo HTTP. |
| `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE` | Máximo de conexiones; mantener bajo en Supabase/plan gratuito. |
| `SPRING_DATASOURCE_HIKARI_MINIMUMIDLE` | Conexiones mínimas inactivas. |

## Generación de secretos

Ejemplo PowerShell para obtener 32 bytes aleatorios codificados en Base64:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Genera valores independientes para seguimiento e inducciones y guárdalos en un gestor de secretos.

