# Convenciones de Java y Spring

- Inyecta los beans de Spring con `@Autowired` sobre atributos privados.
- Nombra cada atributo con el nombre del tipo declarado en lower camel case. Usa `TorneoService torneoService` y `TorneoRepository torneoRepository` como ejemplos.
- Implementa las reglas de negocio en `services` y delimita ahí las transacciones con `@Transactional`. Usa los repositorios para acceder a los datos y evita los disparadores de base de datos.
- Declara cada repositorio como una interfaz que extienda `JpaRepository` y crea su clase `Impl` para implementar esa interfaz. Reutiliza las operaciones de Spring Data JPA y prioriza JPA frente al SQL manual.
- Marca las interfaces con `@NoRepositoryBean` y sus clases `Impl` con `@Repository`. Las implementaciones reutilizan `JpaRepositoryDelegado`, que recibe el `EntityManager` por atributo. Mantén los `Impl` sin constructores explícitos.
- Usa la extensión `.jsp` tanto para las vistas completas como para los fragmentos reutilizables. Escribe los nombres en minúsculas y separa las palabras con guiones bajos, como `mi_area.jsp`, `base_inicio.jsp` y `base_fin.jsp`.
- Incluye los fragmentos de contenido con `<jsp:include>` y pasa sus parámetros con `<jsp:param>`. Declara las bibliotecas de etiquetas en `taglibs.jsp` y cárgalo automáticamente como preludio común. Configura UTF-8 y el tipo de respuesta HTML para todo el grupo en `JspConfig` y `web.xml`.
- Guarda los fragmentos específicos de una vista en su carpeta y usa `WEB-INF/jsp/comun` para los fragmentos compartidos.
