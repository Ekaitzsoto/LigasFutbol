# Convenciones de Java y Spring

- Inyecta los beans de Spring con `@Autowired` sobre atributos privados.
- Nombra cada atributo con el nombre del tipo declarado en lower camel case. Usa `TorneoService torneoService` y `TorneoRepository torneoRepository` como ejemplos.
- Implementa las reglas de negocio en `services` y delimita ahí las transacciones con `@Transactional`. Usa los repositorios para acceder a los datos y evita los disparadores de base de datos.
- Declara cada repositorio como una interfaz que extienda `JpaRepository` y crea su clase `Impl` para implementar esa interfaz. Reutiliza las operaciones de Spring Data JPA y prioriza JPA frente al SQL manual.
- Marca las interfaces con `@NoRepositoryBean` y sus clases `Impl` con `@Repository`. Las implementaciones reutilizan `JpaRepositoryDelegado`, que recibe el `EntityManager` por atributo. Mantén los `Impl` sin constructores explícitos.
