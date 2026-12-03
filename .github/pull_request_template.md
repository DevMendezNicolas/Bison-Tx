## Descripción del cambio

<!-- Resume qué implementa o corrige este PR -->

## Tipo de cambio
- [ ] `feat`: Nueva funcionalidad
- [ ] `fix`: Corrección de error
- [ ] `chore` / `docs`: Configuración, seguridad o documentación

## Checklist de Seguridad y Arquitectura (Bison-tx)
- [ ] No se incluyen archivos `.env`, `application-local.properties`, claves, certificados ni dumps SQL.
- [ ] Todas las credenciales o secretos en `application.properties` / `docker-compose.yml` usan referencias `${VARIABLE}` sin valores por defecto reales.
- [ ] Si se agregó una variable de entorno nueva, se actualizó `.env.example` con un placeholder seguro.
- [ ] Las entidades JPA nuevas/modificadas cumplen `@UniqueConstraint` (`uk_*`), `@Index` (`idx_*`) y nunca se exponen directo a Thymeleaf (solo `record` DTOs).
- [ ] Las mutaciones usan formularios Thymeleaf con CSRF + PRG (sin `POST`/`PUT`/`DELETE` por HTMX, ni modales/toasts/badges).
- [ ] El proyecto compila sin errores (`./mvnw clean compile`).
