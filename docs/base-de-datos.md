# Base de datos y migraciones

## PostgreSQL

La aplicación utiliza PostgreSQL, actualmente alojado en Supabase. El pool Hikari abre conexiones con `search_path` para los esquemas requeridos.

| Esquema | Contenido |
| --- | --- |
| `public` | Entidades principales y datos de negocio. |
| `seguridad` | Historial Flyway técnico, rate limits, CAPTCHA y sesiones verificadas. |
| `apoyo` | Contenido pesado/auxiliar, incluidas evidencias y recursos de obra. |

## Flyway

Las migraciones SQL están en `src/main/resources/db/migration`; las transformaciones complejas en `src/main/java/db/migration`. Se aplican en orden al arrancar. Hibernate usa `ddl-auto=validate`: valida el modelo, pero no crea ni corrige tablas.

Reglas:

1. No edites una migración aplicada.
2. Agrega una nueva versión con nombre descriptivo.
3. Prueba desde una base vacía y desde una copia del estado actual.
4. Haz backup antes de una migración destructiva.
5. No uses `ddl-auto=update` en producción.
6. Mantén código y migración compatibles en el mismo despliegue.

## Evolución funcional

- V1–V6: esquema inicial, obras, códigos y privacidad.
- V7–V8: rate limits y estado de autenticación compartidos.
- V9–V11: retiro de catálogos antiguos y consolidación de contacto.
- V12–V19: cuentas, esquemas técnicos, almacenamiento y Supabase Auth.
- V20: perfiles y documentos.
- V21: inducciones SST.
- V24: auditoría de informes históricos de inducciones SST (tipo, generador, fecha y huella SHA-256).
- V22: consentimiento del proveedor de chat.
- V23: catálogo y tarifario del cotizador.

## Secretos ligados a datos

`APP_TRACKING_CODE_PEPPER` permite validar/recuperar códigos de seguimiento y `APP_SST_PIN_SECRET` protege verificadores de PIN. Cambiarlos sin rotación invalida datos existentes. Deben estar respaldados en el gestor de secretos, no dentro de PostgreSQL ni Git.

## Conexiones

En planes limitados usa un pool pequeño. El pooler de Supabase evita instalar PostgreSQL localmente y requiere SSL. Monitorea conexiones activas antes de aumentar `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE`.

