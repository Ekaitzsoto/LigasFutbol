# Ligas de fútbol

Aplicación Spring Boot con Spring MVC, JSP, JSTL y Tailwind CSS. La portada muestra
los torneos registrados. La primera migración define torneos, temporadas y fases.

## Arranque local

Instala JDK 21, Maven 3.9+ y Node.js 20+ con npm. Desde la raíz del proyecto:

```sh
mvn clean verify
java -jar target/ligas-futbol.war
```

Abre [la portada local](http://localhost:8080/). Maven instala las dependencias
fijadas en el archivo de bloqueo de npm y compila Tailwind a partir de los JSP.
El WAR ejecutable incluye Tomcat para servir las vistas JSP. La biblioteca de
etiquetas se declara con `<%@ taglib prefix="c" uri="jakarta.tags.core" %>`.

El perfil local usa H2 y conserva los datos en `data/`. Flyway aplica las
migraciones y Hibernate valida el esquema al arrancar.

## PostgreSQL

Con una base de datos creada, activa el perfil `postgres` y proporciona las
variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. La URL usa el
formato `jdbc:postgresql://localhost:5432/ligas_futbol`.

```sh
java -jar target/ligas-futbol.war --spring.profiles.active=postgres
```

## Ramas de release

Las ramas de release se crean desde `develop` con el formato
`release/vAA.MM.N`. `AA` son los dos últimos dígitos del año, `MM` es el mes
con dos dígitos y `N` es el número de release dentro del mes. Por ejemplo,
`release/v26.11.1` es la primera release de noviembre de 2026.
