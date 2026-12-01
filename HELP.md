# Guía de contribución

## Preparación

1. Instala JDK 17.
2. Copia `.env.example` a `.env` y completa valores locales seguros.
3. Ejecuta con Maven Wrapper; no es necesario instalar Maven globalmente.
4. No uses una base productiva para pruebas destructivas.

## Flujo recomendado

```powershell
git switch dev
git pull origin dev
git switch -c feat/nombre-corto
```

Antes del commit:

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

Usa prefijos `feat:`, `fix:`, `docs:`, `test:`, `refactor:` o `chore:`. Mantén cambios funcionales, migraciones y documentación relacionada en commits comprensibles.

## Cambios de API

- Conserva compatibilidad cuando sea posible.
- Actualiza OpenAPI/anotaciones, DTO, pruebas y `docs/api.md`.
- Coordina el cambio con el frontend.
- No expongas entidades JPA directamente si contienen campos internos.

## Cambios de base de datos

- Agrega una migración nueva; nunca reescribas una aplicada.
- Verifica base vacía y actualización desde el esquema vigente.
- Documenta efectos, reversibilidad y dependencias de despliegue.

## Seguridad

- No registres JWT, PIN, contraseñas, códigos, respuestas ni archivos.
- No subas `.env`, claves de servicio ni volcados de base de datos.
- Valida autorización dentro del servicio, incluso si la ruta ya tiene una regla global.
- Añade pruebas negativas de permisos y alcance.

## Referencias oficiales

- [Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Flyway](https://documentation.red-gate.com/flyway)
- [Supabase Auth](https://supabase.com/docs/guides/auth)
