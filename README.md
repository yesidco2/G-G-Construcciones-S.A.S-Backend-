# G&G Construcciones — API

API REST de **G&G Construcciones SST S.A.S.**, desarrollada con Spring Boot. Centraliza autenticación y autorización, gestión de obras, seguimiento público, documentos, evidencias, inducciones SST, cotizaciones, contacto y chat.

## Tecnologías

- Java 17.
- Spring Boot 3.5.16.
- Spring Security, Spring Data JPA y Bean Validation.
- PostgreSQL y Flyway.
- Supabase Auth como proveedor de identidad.
- Cloudflare Turnstile para verificación anti-bot.
- OpenAPI/Swagger mediante SpringDoc.
- Maven Wrapper, JUnit y H2 para pruebas.
- Docker y Render para despliegue.

## Inicio rápido

No es necesario instalar PostgreSQL si se utiliza una base remota de Supabase.

```powershell
Copy-Item .env.example .env

Get-Content -LiteralPath '.env' | ForEach-Object {
    if ($_ -match '^\s*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
    }
}

.\mvnw.cmd spring-boot:run
```

La API escucha en `http://localhost:8080` salvo que `PORT` indique otro valor. Consulta [Configuración](docs/configuracion.md) antes de completar `.env`; nunca copies credenciales reales al repositorio.

## Comandos

| Comando | Propósito |
| --- | --- |
| `.\mvnw.cmd spring-boot:run` | Inicia la aplicación. |
| `.\mvnw.cmd test` | Ejecuta pruebas unitarias y de integración. |
| `.\mvnw.cmd verify` | Ejecuta el ciclo de verificación usado por CI. |
| `.\mvnw.cmd package` | Genera el JAR en `target/`. |
| `docker build -t gyg-api .` | Construye la imagen de producción. |

## Capacidades

- Identidad Supabase y roles `ADMIN` e `INGENIERO`.
- Sesión reforzada por Turnstile y estado compartido en PostgreSQL.
- Obras, avances, hitos, responsables, fotos y documentos.
- Códigos de seguimiento protegidos mediante HMAC y cifrado recuperable.
- Inducciones SST por obra con contenido versionado, QR, PIN, cuestionario, evidencia y revisión.
- Cotizador con catálogo, vista previa y PDF.
- Formularios de contacto y newsletter con consentimiento versionado.
- Chat local o Gemini opcional con consentimiento y retención configurable.
- Límites de frecuencia persistidos para rutas sensibles.

## Documentación

- [Arquitectura](docs/arquitectura.md)
- [Configuración y variables de entorno](docs/configuracion.md)
- [Referencia de API](docs/api.md)
- [Base de datos y migraciones](docs/base-de-datos.md)
- [Despliegue en Render](docs/despliegue.md)
- [Inducciones SST](INDUCCIONES_SST.md)
- [Guía de contribución](HELP.md)

Con la aplicación activa, OpenAPI está disponible en `/v3/api-docs` y Swagger UI en `/swagger-ui/index.html`. En producción su acceso depende de `APP_SWAGGER_PUBLIC` y de la autenticación.

## Seguridad

- La API es stateless y no utiliza login de formulario ni HTTP Basic.
- Los JWT de Supabase se verifican contra el proveedor configurado.
- La autorización se valida por rol y por relación con cada obra.
- Las evidencias privadas se entregan con `Cache-Control: no-store`.
- PIN, códigos, respuestas y datos de evidencias no deben aparecer en URLs ni logs.
- `APP_TRACKING_CODE_PEPPER` y `APP_SST_PIN_SECRET` deben conservarse entre despliegues.
- Swagger no debe ser público en producción salvo una decisión explícita.

## Ramas y CI

- `dev`: integración.
- `main`: rama estable.
- `chore/despliegue-cloud`: rama conectada actualmente con Render.
- GitHub Actions ejecuta `mvn verify` y Gitleaks para pushes/PR hacia `main` y `dev`.

Usa commits convencionales y no mezcles secretos, artefactos `target/` ni archivos `.env` en los commits.
