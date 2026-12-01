# Despliegue del backend en Render

## Servicio actual

- Tipo: Web Service con Docker.
- Rama productiva actual: `chore/despliegue-cloud`.
- URL pública: `https://gyg-construcciones-api.onrender.com`.
- Base de datos: PostgreSQL administrado por Supabase.

## Imagen

El `Dockerfile` usa dos etapas: Maven/Temurin 17 compila el JAR y una imagen JRE 17 lo ejecuta como usuario sin privilegios. Render proporciona `PORT`; Spring Boot lo consume desde `application.yml`.

## Variables

Carga en Render las variables de [Configuración](configuracion.md). Usa `SPRING_PROFILES_ACTIVE=prod`, `APP_SWAGGER_PUBLIC=false`, el dominio exacto de Vercel en CORS y el hostname sin protocolo para Turnstile.

No configures opciones exclusivas de Windows en `JAVA_TOOL_OPTIONS`. Un valor adecuado para un plan pequeño puede limitar el porcentaje de RAM y detener la JVM ante OOM, pero debe probarse con la memoria real del servicio.

## Verificación posterior

1. Confirma que el despliegue llega a estado Live.
2. Revisa que Flyway valide/aplique migraciones sin checksum mismatch.
3. Consulta un endpoint público no sensible.
4. Verifica CORS desde el dominio Vercel.
5. Prueba Supabase + Turnstile con una cuenta autorizada.
6. Ejecuta un caso protegido y uno denegado.
7. Revisa errores y consumo de memoria/conexiones.

## Persistencia de archivos

El filesystem de una instancia gratuita puede ser efímero. Las evidencias funcionales se guardan en PostgreSQL bajo control de acceso; no dependas de `APP_UPLOADS_DIR` para información que deba sobrevivir reinicios, salvo que exista un disco persistente configurado y documentado.

## SMTP

Algunos planes/proveedores bloquean conexiones SMTP salientes. Si ocurre, configura el envío de autenticación en Supabase o usa un proveedor HTTP compatible. Un fallo SMTP no debe impedir que la API arranque cuando la prueba de conexión está desactivada.

## Rollback

Un rollback de código no revierte automáticamente Flyway. Antes de promover una migración, verifica compatibilidad hacia atrás. Para incidentes, restaura un artefacto compatible con el esquema actual o aplica una migración correctiva; no borres registros del historial manualmente.

