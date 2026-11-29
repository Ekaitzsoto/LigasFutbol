# Ligas de fútbol

Aplicación Spring Boot con Spring MVC, JSP, JSTL y Tailwind CSS. La portada muestra
los torneos registrados. Flyway inicializa el esquema relacional.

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

## MySQL 8.4

Crea la base de datos desde tu cliente MySQL:

```sql
CREATE DATABASE ligas_futbol CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin;
```

Activa el perfil `mysql` y proporciona las variables `DB_URL`, `DB_USERNAME`
y `DB_PASSWORD`. Para un servidor local, la URL es
`jdbc:mysql://localhost:3306/ligas_futbol`.

```sh
java -jar target/ligas-futbol.war --spring.profiles.active=mysql
```

La cuenta de migración necesita permisos para crear las tablas, restricciones y vistas.
El perfil configura la sesión MySQL en UTC. La zona horaria del torneo se
conserva para calcular los plazos y presentar el calendario.

## Esquema relacional

Los scripts V1–V5 son la instalación inicial para un **esquema vacío**.
MySQL los lee desde `src/main/resources/db/mysql` y H2 desde
`src/main/resources/db/h2`. Ambos cargan el catálogo de desempates.
Los datos de prueba se cargan aparte y solo al ejecutar las pruebas.

Si la base local de H2 ya tiene aplicada una versión anterior de estos scripts,
puedes arrancar con un archivo nuevo y conservar el anterior:

```sh
java -jar target/ligas-futbol.war \
  '--spring.datasource.url=jdbc:h2:file:./data/ligas-futbol-nueva;OPTIMIZE_REUSE_RESULTS=FALSE'
```

`PartidoService.programar` bloquea la fila del campo, comprueba la
disponibilidad y guarda el horario en una sola transacción, tanto en H2 como
en MySQL. Dos franjas consecutivas pueden tocarse en el extremo. Toda
programación o reprogramación de partidos pasa por ese servicio.

| Área | Registros principales |
| --- | --- |
| Competición | Temporada, fase, división, intercambio ordinario y plazas de equipo o descanso. |
| Usuarios | Cuenta, rol de organizador o árbitro por torneo, representante por equipo y comunicados. |
| Plantillas | Jugador, ficha con dorsal y capitanía por fase, confirmación y traspaso. |
| Calendario | Jornada, descansos, campo habilitado por temporada, partido y asignación arbitral opcional. |
| Actas | Marcador, autor, validación, participantes con datos históricos, goles y tarjetas. |
| Sanciones | Suspensión y encuentros cumplidos, deducción, expulsión y anulación con autor y fecha. |
| Transición | Cambio de fase con sus cuatro secciones, vacantes, altas de lista de espera y movimientos de equipos. |
| Clasificación | Criterios ordenados, sorteos persistidos y clasificación utilizada al cerrar la fase. |

Las vistas `balance_equipo_fase` y `estadistica_jugador_fase` incluyen actas
pendientes y validadas. El balance aplica el 3/1/0, deducciones vigentes y
el peso de tarjetas. La segunda amarilla suma dos en el desempate y se incluye
como amarilla en el historial. La vista `saldo_suspension` presenta el total,
el cumplimiento y los partidos pendientes, con caducidad al acabar la temporada.

### Reglas para los servicios de aplicación

- El formato inicial es **POR GRUPOS**. En la primera edición se sortean A, B y C.
  El paso a divisiones reparte a los tres primeros de cada grupo y el mejor
  cuarto en Primera, a los otros cuartos, quintos, sextos y dos mejores séptimos
  en Segunda, y al resto en Tercera. Entre grupos se omite el enfrentamiento
  directo. Se persiste el orden de los equipos igualados cuando se recurre al
  sorteo, con una clave que identifica el empate y su clasificación.
- El cambio de fase exige resolver todos los partidos y validar sus actas,
  con validación manual de las ordinarias en la última jornada de las fases
  intermedias. Se revisan bajas y altas, se calculan movimientos, se generan
  cruces y se programa el calendario antes de confirmar el cambio. Un expulsado
  en descenso consume su plaza. Un expulsado en ascenso cede su plaza al
  siguiente elegible. Los ascensos adicionales cubren las vacantes desde abajo.
  La organización elige las altas de la lista de espera, mostrada por antigüedad.
  Las plazas sin cubrir quedan en la última división y dan lugar a descansos.
- Las plantillas se copian a la fase de destino, incluso entre temporadas.
  El representante puede editarlas hasta las 00:00 del día de la jornada 1.
  La organización puede confirmarlas y las pendientes se confirman al inicio de
  la jornada. Para guardar una plantilla se exige una ficha como mínimo,
  capitán y el máximo configurado. En un traspaso se conserva el dorsal si está
  libre, se usa el menor libre en caso contrario, y si sale el capitán, el menor
  dorsal de origen pasa a ser capitán. El traspaso requiere cupo en destino y
  que origen conserve al menos una ficha.
- Al programar o reprogramar un partido pendiente, la reserva se calcula con
  la duración de la temporada. Se conserva la jornada original. El árbitro se
  puede asignar hasta las 00:00 de la fecha de esa jornada. Pasado ese plazo,
  un encuentro sin árbitro se muestra como «Sin designar» y la organización
  registra su acta.
- Solo la organización y el árbitro asignado pueden registrar un acta
  ordinaria. La organización puede corregirla y validarla. El cierre automático
  sigue la fecha y hora del siguiente partido programado, con la excepción de
  la última jornada de las fases intermedias. Las actas pendientes de la última
  jornada de la temporada se pueden cerrar al terminar la edición.
- Las suspensiones se aplican al registrar el acta o al confirmar una sanción
  desde organización. La duración de una sanción de acta se puede corregir antes
  del cierre y de la siguiente jornada. El cumplimiento sigue al jugador entre
  fases y equipos de la misma temporada. Cuentan los partidos disputados y las
  victorias administrativas. Los descansos quedan fuera del cómputo.
- La organización confirma las sanciones directas tras revisar un resumen.
  Mientras esté vigente una expulsión de equipo, los encuentros pendientes se
  resuelven el día de su jornada con un 0–3 y un acta validada. El capitán rival
  es el único participante y suma tres goles. Una readmisión conserva las
  actas existentes y permite disputar los encuentros pendientes. Solo procede
  antes de que empiece la siguiente fase y mientras la vacante siga sin cubrir.

Estas operaciones requieren permisos, comprobaciones de estado y transacciones
en la aplicación. El esquema conserva los datos para realizarlas y aplica
restricciones de integridad como una sola temporada sin terminar por torneo,
un dorsal y un equipo por ficha en su ámbito.

## Ramas de release

Las ramas de release se crean desde `develop` con el formato
`release/vAA.MM.N`. `AA` son los dos últimos dígitos del año, `MM` es el mes
con dos dígitos y `N` es el número de release dentro del mes. Por ejemplo,
`release/v26.11.1` es la primera release de noviembre de 2026.
