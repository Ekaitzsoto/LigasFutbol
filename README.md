# Ligas de fútbol

Aplicación web para organizar torneos de fútbol y seguir la competición. Está
pensada para que jugadores y aficionados puedan consultar el calendario, los
resultados, las clasificaciones, los goleadores de cada fase y los comunicados
del torneo desde la parte pública de la web.

Cada torneo puede tener varias temporadas. La competición arranca por grupos
y pasa a divisiones, con ascensos, descensos y posibles altas de la lista de
espera entre fases. El historial de partidos y estadísticas se conserva cuando
un jugador cambia de equipo.

## Quién usa la aplicación

| Perfil | Qué podrá hacer |
| --- | --- |
| Público | Consultar la competición sin iniciar sesión. |
| Organización | Preparar fases, programar partidos, asignar árbitros, validar actas y gestionar sanciones. |
| Árbitros | Acceder al área de arbitraje y registrar actas de los partidos asignados. |
| Responsables de equipo | Gestionar la plantilla de su equipo durante el plazo de fichas. |

## Estado del proyecto

El proyecto está **en desarrollo**. Ya están disponibles la portada con la
lista de torneos y el inicio de sesión opcional con acceso privado según el
torneo o equipo asignado. El modelo de datos está definido y el servicio de
programación de partidos comprueba la disponibilidad de los campos.

Las pantallas de calendario, clasificación, plantillas, actas y sanciones
forman parte del alcance previsto.

## Tecnologías

- **Java 21, Spring Boot 3.5 y Spring MVC** para el servidor y las rutas web.
- **JSP y Jakarta JSTL** para renderizar las páginas en el servidor.
- **Bootstrap 6.0.0-alpha.2** para los componentes y los estilos, cargado desde jsDelivr.
- **Spring Security** para la autenticación por correo, las contraseñas BCrypt y el control de acceso.
- **Spring Data JPA e Hibernate** para la persistencia.
- **H2, MySQL 8.4 y Flyway** para la base local, el perfil MySQL y las migraciones.
- **Maven, Tomcat, Lombok y JUnit 5** para compilar, ejecutar y probar la aplicación.

## Arranque local

Instala JDK 21 y Maven 3.9+ y ejecuta estos comandos desde la raíz del proyecto.

```sh
mvn clean verify
java -jar target/ligas-futbol.war
```

Abre [la portada local](http://localhost:8080/). El navegador carga el CSS y JavaScript de
Bootstrap 6.0 desde jsDelivr con la versión fijada y verificación de integridad.
Las vistas usan los colores semánticos del tema de Bootstrap, como `theme-success` para acciones y confirmaciones.

El perfil local usa H2 y conserva los datos en `data/ligas-futbol-nueva.mv.db`.
Flyway aplica las migraciones y Hibernate valida el esquema al arrancar.

### Importar Liga F7 Grupo RJ 2026/2027

El script `scripts/ImportarLigaF7GrupoRJ.java` carga los 135 resultados
publicados hasta el 29 de noviembre de 2026 para las tres divisiones.
Crea un torneo con 30 equipos y registra los marcadores como actas validadas
a nombre de una cuenta organizadora activa. Conserva la fecha de cada partido
y comprueba los balances de los 30 equipos antes de confirmar la transacción.

Con las migraciones aplicadas, sustituye `ID_ORGANIZADOR` por el identificador
de la cuenta. Para H2 en modo fichero, detén primero la aplicación.

```sh
java -cp "$HOME/.m2/repository/com/h2database/h2/2.3.232/h2-2.3.232.jar" \
  scripts/ImportarLigaF7GrupoRJ.java \
  'jdbc:h2:file:./data/ligas-futbol-nueva;IFEXISTS=TRUE;OPTIMIZE_REUSE_RESULTS=FALSE' \
  ID_ORGANIZADOR
```

El script usa `sa` y contraseña vacía por defecto. Puedes especificar las
credenciales mediante `LIGA_F7_DB_USER` y `LIGA_F7_DB_PASSWORD`.
Si ya existe un torneo llamado `Liga F7 Grupo RJ`, la carga se cancela.

## Desarrollo

<details>
<summary>Configurar MySQL</summary>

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

</details>

<details>
<summary>Crear una cuenta local y asignarle un rol</summary>

Flyway crea `usuario`, `usuario_rol_torneo` y `representante_equipo`.
Para dar de alta una cuenta, guarda en `usuario.clave_hash` un hash BCrypt
y vincula la cuenta con un torneo o un equipo existente. Si tienes
`htpasswd`, puedes generar el hash con `htpasswd -nBC 10 organizador`.
El comando pide la contraseña de forma interactiva. Copia únicamente el
hash que aparece después de los dos puntos.

```sql
insert into usuario (nombre, correo, clave_hash)
values ('Organización', 'organizacion@example.test', '<hash bcrypt>');

-- Usa el identificador del torneo correspondiente y ORGANIZADOR o ARBITRO.
insert into usuario_rol_torneo (torneo_id, usuario_id, rol)
select 1, id, 'ORGANIZADOR' from usuario where correo = 'organizacion@example.test';

-- Para una cuenta responsable, usa el identificador del equipo correspondiente.
insert into representante_equipo (equipo_id, usuario_id)
select 10, id from usuario where correo = 'responsable@example.test';
```

</details>

<details>
<summary>Modelo de datos y reglas de competición</summary>

Los scripts V1–V5 son la instalación inicial para un **esquema vacío**.
MySQL los lee desde `src/main/resources/db/mysql` y H2 desde
`src/main/resources/db/h2`. Ambos cargan el catálogo de desempates.
Los datos de prueba se cargan aparte y solo al ejecutar las pruebas.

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

</details>

### Ramas de release

Las ramas de release se crean desde `develop` con el formato
`release/vAA.MM.N`. `AA` son los dos últimos dígitos del año, `MM` es el mes
con dos dígitos y `N` es el número de release dentro del mes. Por ejemplo,
`release/v26.11.1` es la primera release de noviembre de 2026.
