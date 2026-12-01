# Arquitectura del backend

## Contexto

La API es un monolito modular Spring Boot. El frontend accede exclusivamente por HTTPS y PostgreSQL actúa como fuente de verdad para datos de negocio, migraciones y estados de seguridad compartidos.

```text
React/Vite
   │ Bearer Supabase / CAPTCHA / token de inducción
   ▼
Spring Security filters
   ├── SupabaseTokenFilter
   └── VerifiedSessionFilter
   ▼
Controllers → Services → Repositories/JDBC → PostgreSQL (Supabase)
                         ├── public: negocio principal
                         ├── seguridad: estado técnico y límites
                         └── apoyo: archivos y datos auxiliares
```

## Capas

| Capa | Ubicación | Responsabilidad |
| --- | --- | --- |
| Configuración | `config/` | Seguridad, CORS, CAPTCHA, OpenAPI, Flyway y proveedores. |
| Controladores | `controller/`, `cotizacion/` | Contrato HTTP, validación inicial y códigos de respuesta. |
| Servicios | `service/` | Reglas de negocio, permisos por obra y transacciones. |
| Modelos/DTO | `model/`, `dto/` | Persistencia y representaciones de entrada/salida. |
| Repositorios | `repository/` | Acceso JPA a datos principales. |
| Migraciones | `resources/db/migration`, `java/db/migration` | Evolución reproducible de PostgreSQL. |

## Identidad y sesión

Supabase Auth valida correo y contraseña fuera de Spring Boot. El navegador presenta el JWT y `SupabaseTokenFilter` valida la identidad. La cuenta interna vincula el `supabase_uid`, correo confirmado, rol y estado activo.

Para rutas administrativas, Turnstile agrega una segunda comprobación:

1. `/api/auth/captcha/verify` valida la acción `login` y emite un ticket corto.
2. `/api/auth/session` consume el ticket con un Bearer válido.
3. `VerifiedSessionFilter` exige una sesión vigente en rutas protegidas.

Tickets, tokens usados y sesiones verificadas se guardan en PostgreSQL para funcionar con varias instancias.

## Autorización

- `ADMIN`: administración de cuentas/autorizaciones, visión global y operaciones exclusivas.
- `INGENIERO`: acceso únicamente a obras asignadas y sus recursos permitidos.
- Trabajador de inducción: token temporal separado, sin cuenta Supabase y limitado a su entrega.

Una restricción en el frontend nunca reemplaza la validación del servicio.

## Archivos privados

Fotos, documentos y evidencias SST se persisten bajo control de la API. El backend valida obra, usuario, tipo, tamaño y alcance antes de devolver bytes. El acceso público de seguimiento exige el código en el cuerpo de una solicitud POST; el acceso de inducción exige `X-Induccion-Token`.

## Proveedores externos

- Supabase: PostgreSQL e identidad.
- Cloudflare Turnstile: verificación anti-bot.
- SMTP/Supabase: correos de autenticación según configuración.
- Gemini: respuesta generativa opcional; existe un motor local de respaldo funcional.

Las fallas de proveedores se traducen a respuestas controladas y no deben filtrar credenciales ni mensajes sensibles.

