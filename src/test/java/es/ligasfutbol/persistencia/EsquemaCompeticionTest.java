package es.ligasfutbol.persistencia;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import es.ligasfutbol.entities.Torneo;
import es.ligasfutbol.enums.EstadoFase;
import es.ligasfutbol.repositories.FaseRepository;
import es.ligasfutbol.services.CalendarioTorneoService;
import es.ligasfutbol.services.DetalleTorneoService;
import es.ligasfutbol.services.EquipoService;
import es.ligasfutbol.services.PartidoService;
import es.ligasfutbol.services.TorneoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EsquemaCompeticionTest {

    private static final String URL = System.getProperty("ligas.test.jdbc",
            "jdbc:h2:mem:esquema_competicion;DB_CLOSE_DELAY=-1;OPTIMIZE_REUSE_RESULTS=FALSE");
    private static final String USUARIO = System.getProperty("ligas.test.usuario", "sa");
    private static final String CLAVE = System.getProperty("ligas.test.clave", "");
    private static final boolean H2 = URL.startsWith("jdbc:h2:");
    private static final int MYSQL_CHECK_VIOLADO = 3819;
    private static final String CLAVE_DE_PRUEBA = "clave-ficticia-de-prueba";

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PartidoService partidoService;

    @Autowired
    private CalendarioTorneoService calendarioTorneoService;

    @Autowired
    private FaseRepository faseRepository;

    @Autowired
    private DetalleTorneoService detalleTorneoService;

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MockMvc mockMvc;

    private Connection conexion;

    @DynamicPropertySource
    static void configurarBaseDePrueba(DynamicPropertyRegistry propiedades) {
        propiedades.add("spring.datasource.url", () -> URL);
        propiedades.add("spring.datasource.username", () -> USUARIO);
        propiedades.add("spring.datasource.password", () -> CLAVE);
        propiedades.add("spring.flyway.locations", () -> H2 ? "classpath:db/h2" : "classpath:db/mysql");
    }

    @BeforeAll
    void cargarDatosDePrueba() throws SQLException {
        try (var conexion = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(conexion,
                    new ClassPathResource("es/ligasfutbol/persistencia/datos_esquema.sql"));
        }
        jdbcClient.sql("update usuario set clave_hash = :clave")
                .param("clave", passwordEncoder.encode(CLAVE_DE_PRUEBA)).update();
    }

    @BeforeEach
    void abrirTransaccion() throws SQLException {
        conexion = dataSource.getConnection();
        conexion.setAutoCommit(false);
    }

    @AfterEach
    void deshacerCambios() throws SQLException {
        if (conexion != null) {
            try (Connection actual = conexion) {
                actual.rollback();
            }
        }
    }

    @Test
    void mantieneLaPortadaPublicaYProtegeElAreaPrivada() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("inicio"));
        mockMvc.perform(get("/torneo/1")).andExpect(status().isOk()).andExpect(view().name("torneo/torneo_detalle"));
        mockMvc.perform(get("/torneo/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/torneo/nuevo")).andExpect(redirectedUrl("http://localhost/login"));
        mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/mi-area")).andExpect(redirectedUrl("http://localhost/login"));
        mockMvc.perform(get("/organizacion/1")).andExpect(redirectedUrl("http://localhost/login"));
        mockMvc.perform(post("/login").param("correo", "organizacion@example.test").param("password", CLAVE_DE_PRUEBA))
                .andExpect(status().isForbidden());
    }

    @Test
    void muestraLaSiguienteJornadaYPermiteConsultarUnResultadoAnterior() {
        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            jdbcClient.sql("""
                    insert into acta (partido_id, fase_id, local_id, visitante_id, tipo, goles_local, goles_visitante, registrada_por)
                    values (401, 101, 10, 20, 'ORDINARIA', 5, 3, 1)
                    """).update();
            jdbcClient.sql("""
                    insert into asignacion_arbitral (partido_id, torneo_id, arbitro_id, asignado_por)
                    values (401, 1, 2, 1)
                    """).update();
            partidoService.programar(402, 1, Instant.parse("2026-11-08T09:00:00Z"));

            jdbcClient.sql("insert into division_temporada (id, temporada_id, nivel, nombre, cupo) values (101, 11, 2, 'Plata', 2)")
                    .update();
            jdbcClient.sql("insert into unidad_fase (id, fase_id, temporada_id, division_id) values (203, 101, 11, 101)")
                    .update();
            jdbcClient.sql("insert into equipo (id, torneo_id, nombre) values (60, 1, 'E'), (70, 1, 'F')").update();
            jdbcClient.sql("insert into inscripcion_temporada values (11, 60, 1), (11, 70, 1)").update();
            jdbcClient.sql("""
                    insert into plaza_fase (unidad_id, numero, fase_id, temporada_id, equipo_id, tipo)
                    values (203, 1, 101, 11, 60, 'EQUIPO'), (203, 2, 101, 11, 70, 'EQUIPO')
                    """).update();
            jdbcClient.sql("""
                    insert into partido (id, torneo_id, temporada_id, fase_id, jornada_id, unidad_id, local_id,
                        visitante_id, equipo_menor_id, equipo_mayor_id)
                    values (405, 1, 11, 101, 301, 203, 60, 70, 60, 70)
                    """).update();

            var detalle = detalleTorneoService.consultar(1, null, null).orElseThrow();
            assertEquals(1, detalle.getDivisionActiva());
            assertEquals(List.of("Primera", "Plata"), detalle.getDivisiones().stream().map(DetalleTorneoService.DivisionVista::getNombre).toList());
            var actual = detalle.getDivisiones().getFirst();
            assertEquals(2, actual.getJornadaActiva());
            assertEquals(List.of(1, 2, 3, 4), actual.getJornadas());
            assertEquals("Campo 1", actual.getPartidos().getFirst().getCampo());
            assertEquals("08/11/2026 · 10:00", actual.getPartidos().getFirst().getHorario());
            assertEquals(null, actual.getPartidos().getFirst().getMarcador());

            var primeraFila = actual.getTabla().getFilas().getFirst();
            assertEquals("A", primeraFila.getNombre());
            assertEquals(3L, primeraFila.getBalance().getPuntos());

            var anterior = detalleTorneoService.consultar(1, 1, 1).orElseThrow().getDivisiones().getFirst();
            assertEquals(1, anterior.getJornadaActiva());
            assertEquals("5 - 3", anterior.getPartidos().getFirst().getMarcador());
            assertEquals("Árbitro", anterior.getPartidos().getFirst().getArbitro());

            var plata = detalleTorneoService.consultar(1, 2, 1).orElseThrow();
            assertEquals(2, plata.getDivisionActiva());
            var segunda = plata.getDivisiones().get(1);
            assertEquals(List.of("E", "F"), segunda.getTabla().getFilas().stream().map(fila -> fila.getNombre()).toList());
            assertEquals(List.of("E"), segunda.getPartidos().stream().map(DetalleTorneoService.PartidoVista::getLocal).toList());
            assertEquals(2, plata.getDivisiones().getFirst().getJornadaActiva());
        });
    }

    @Test
    void autenticaYAutorizaPorRolTorneoYEquipo() throws Exception {
        var organizador = iniciarSesion(" ORGANIZACION@EXAMPLE.TEST ");
        mockMvc.perform(get("/mi-area").session(organizador))
                .andExpect(status().isOk()).andExpect(view().name("mi_area"));
        mockMvc.perform(get("/organizacion/1").session(organizador)).andExpect(status().isOk());
        mockMvc.perform(get("/organizacion/11").session(organizador)).andExpect(status().isForbidden());
        mockMvc.perform(get("/arbitraje/1").session(organizador)).andExpect(status().isForbidden());

        var arbitro = iniciarSesion("arbitro@example.test");
        mockMvc.perform(get("/arbitraje/1").session(arbitro)).andExpect(status().isOk());
        mockMvc.perform(get("/organizacion/1").session(arbitro)).andExpect(status().isForbidden());

        var responsable = iniciarSesion("responsable@example.test");
        mockMvc.perform(get("/equipos/10").session(responsable)).andExpect(status().isOk());
        mockMvc.perform(get("/equipos/20").session(responsable)).andExpect(status().isForbidden());

        // Un permiso retirado deja de conceder acceso aunque la sesión siga abierta.
        jdbcClient.sql("delete from representante_equipo where equipo_id = 10").update();
        try {
            mockMvc.perform(get("/equipos/10").session(responsable)).andExpect(status().isForbidden());
        } finally {
            jdbcClient.sql("insert into representante_equipo (equipo_id, usuario_id) values (10, 3)").update();
        }
    }

    @Test
    void editaLaPlantillaDeLaUltimaFaseAntesDeAsignarGrupos() throws Exception {
        var sesion = iniciarSesion("responsable@example.test");
        var peticion = mockMvc.perform(get("/equipos/10").session(sesion)).andReturn().getRequest();
        var token = (CsrfToken) peticion.getAttribute(CsrfToken.class.getName());

        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            jdbcClient.sql("insert into fase (id, temporada_id, numero, estado) values (103, 11, 3, 'EN_PREPARACION')")
                    .update();
            jdbcClient.sql("update temporada set maximo_fichas = 2 where id = 11").update();

            var panel = equipoService.consultar(3, 10);
            assertEquals(103L, panel.getFaseId());
            assertTrue(panel.isEditable());
            assertEquals(List.of("Bea"), panel.getFichas().stream().map(EquipoService.Ficha::getNombre).toList());
            try {
                mockMvc.perform(post("/equipos/10/fichas").session(sesion)
                                .param(token.getParameterName(), token.getToken())
                                .param("faseId", "103").param("dni", "12345678Z").param("nombre", "Eva")
                                .param("primerApellido", "López").param("segundoApellido", "Gil")
                                .param("fechaNacimiento", "2000-03-15").param("dorsal", "8"))
                        .andExpect(redirectedUrl("/equipos/10?vista=fichas"));
                var plantilla = equipoService.consultar(3, 10);
                long evaId = plantilla.getFichas().getLast().getJugadorId();
                assertEquals(1, jdbcClient.sql("""
                        select count(*) from jugador where id = :id and dni = '12345678Z' and nombre = 'Eva'
                            and primer_apellido = 'López' and segundo_apellido = 'Gil'
                            and fecha_nacimiento = date '2000-03-15'
                        """).param("id", evaId).query(Integer.class).single());
                assertEquals(List.of("Bea", "Eva López Gil"),
                        plantilla.getFichas().stream().map(EquipoService.Ficha::getNombre).toList());
                mockMvc.perform(post("/equipos/10/fichas").session(sesion)
                                .param(token.getParameterName(), token.getToken())
                                .param("faseId", "103").param("jugadorId", Long.toString(evaId)).param("dorsal", "9"))
                        .andExpect(redirectedUrl("/equipos/10?vista=fichas"));
                assertEquals(9, equipoService.consultar(3, 10).getFichas().getLast().getDorsal());
                mockMvc.perform(post("/equipos/10/capitan").session(sesion)
                                .param(token.getParameterName(), token.getToken())
                                .param("faseId", "103").param("jugadorId", Long.toString(evaId)))
                        .andExpect(redirectedUrl("/equipos/10?vista=capitan"));
                assertEquals(evaId, equipoService.consultar(3, 10).getCapitanId());
                mockMvc.perform(post("/equipos/10/fichas/{jugadorId}/eliminar", evaId).session(sesion)
                                .param(token.getParameterName(), token.getToken()).param("faseId", "103"))
                        .andExpect(redirectedUrl("/equipos/10?vista=fichas"));
                assertEquals(1, equipoService.consultar(3, 10).getFichas().size());
                assertEquals(null, equipoService.consultar(3, 10).getCapitanId());
                mockMvc.perform(post("/equipos/20/fichas").session(sesion)
                                .param(token.getParameterName(), token.getToken())
                                .param("faseId", "103").param("nombre", "Otro Jugador").param("dorsal", "8"))
                        .andExpect(status().isForbidden());
            } catch (Exception error) {
                throw new AssertionError(error);
            }
        });
    }

    @Test
    void rechazaCredencialesInvalidasYCierraLaSesionConCsrf() throws Exception {
        enviarLogin("organizacion@example.test", "incorrecta").andExpect(redirectedUrl("/login?error"));
        enviarLogin("inactivo@example.test", CLAVE_DE_PRUEBA).andExpect(redirectedUrl("/login?error"));

        var sesion = iniciarSesion("responsable@example.test");
        mockMvc.perform(post("/logout").session(sesion)).andExpect(status().isForbidden());
        var peticion = mockMvc.perform(get("/mi-area").session(sesion)).andReturn().getRequest();
        var token = (CsrfToken) peticion.getAttribute(CsrfToken.class.getName());
        mockMvc.perform(post("/logout").session(sesion).param(token.getParameterName(), token.getToken()))
                .andExpect(redirectedUrl("/"));
        assertTrue(sesion.isInvalid());
    }

    private MockHttpSession iniciarSesion(String correo) throws Exception {
        var peticion = enviarLogin(correo, CLAVE_DE_PRUEBA).andExpect(redirectedUrl("/mi-area")).andReturn().getRequest();
        return (MockHttpSession) peticion.getSession(false);
    }

    private ResultActions enviarLogin(String correo, String clave) throws Exception {
        var peticion = mockMvc.perform(get("/login")).andReturn().getRequest();
        var token = (CsrfToken) peticion.getAttribute(CsrfToken.class.getName());
        String valor = token.getToken();
        return mockMvc.perform(post("/login").session((MockHttpSession) peticion.getSession(false))
                .param(token.getParameterName(), valor).param("correo", correo).param("password", clave));
    }

    @Test
    void listaLosTorneosEnOrdenDesdeElRepositorioJpa() {
        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            jdbcClient.sql("""
                    insert into torneo (id, nombre, zona_horaria, formato, minutos_reserva, maximo_fichas)
                    values (110, 'Zeta', 'Europe/Madrid', 'POR_GRUPOS', 55, 20),
                           (111, 'Alfa', 'Europe/Madrid', 'POR_GRUPOS', 55, 20)
                    """).update();
            assertEquals(List.of("Alfa", "Torneo de prueba", "Zeta"),
                    torneoService.listarTorneos().stream().map(Torneo::getNombre).toList());
        });
    }

    @Test
    void cargaElCatalogoYLimitaLasTemporadasYFasesSimultaneas() throws SQLException {
        assertEquals(5, numero("select count(*) from criterio_desempate"));
        rechaza("""
                insert into temporada (torneo_id, numero, nombre, estado, minutos_reserva, maximo_fichas)
                values (1, 3, 'Duplicada', 'EN_PREPARACION', 55, 20)
                """);
        rechaza("update fase set estado = 'ABIERTA' where id = 102");
        ejecutar("update temporada set estado = 'TERMINADA' where id = 11");
        ejecutar("""
                insert into temporada (torneo_id, numero, nombre, estado, minutos_reserva, maximo_fichas)
                values (1, 3, 'Nueva', 'EN_PREPARACION', 55, 20)
                """);
    }

    @Test
    void confirmaElCalendarioYAbreLaFaseAMedianocheDeLaPrimeraJornada() {
        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            var zona = ZoneId.of("Europe/Madrid");
            var fechaPrimera = LocalDate.now(zona).plusDays(5);
            var medianoche = fechaPrimera.atStartOfDay(zona).toInstant();
            jdbcClient.sql("update torneo set estado = 'CONFIGURANDO_CALENDARIO' where id = 1").update();
            jdbcClient.sql("update temporada set numero = 3 where id = 10").update();
            jdbcClient.sql("update temporada set numero = 1, estado = 'EN_PREPARACION' where id = 11").update();
            jdbcClient.sql("update fase set estado = 'EN_PREPARACION' where id = 101").update();
            jdbcClient.sql("update jornada set fecha = :fecha where id = 301").param("fecha", fechaPrimera).update();
            jdbcClient.sql("""
                    update partido set campo_id = 1, inicio_previsto = :inicio, fin_reserva = :fin where fase_id = 101
                    """).param("inicio", OffsetDateTime.parse("2026-11-01T10:00:00Z"))
                    .param("fin", OffsetDateTime.parse("2026-11-01T10:55:00Z")).update();

            calendarioTorneoService.confirmarCalendario(1, 1);
            faseRepository.flush();
            assertEquals("EN_CURSO", jdbcClient.sql("select estado from torneo where id = 1").query(String.class).single());
            assertEquals("ACTIVA", jdbcClient.sql("select estado from temporada where id = 11").query(String.class).single());
            assertEquals(1, jdbcClient.sql("""
                    select count(*) from fase where id = 101 and estado = 'EN_PREPARACION' and abierta_en is null
                        and cierre_fichas_en = :inicio
                    """).param("inicio", fechaPrimera.atStartOfDay(zona).toOffsetDateTime()).query(Integer.class).single());

            assertTrue(faseRepository.bloquearProgramadas(medianoche.minusSeconds(1)).isEmpty());
            assertEquals("EN_PREPARACION", jdbcClient.sql("select estado from fase where id = 101").query(String.class).single());
            assertEquals(List.of(101L), faseRepository.bloquearProgramadas(medianoche).stream()
                    .map(fase -> fase.getId()).toList());
        });
    }

    @Test
    void gestionaYAbreLaSegundaFaseSoloCuandoLaAnteriorEstaCerrada() {
        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            jdbcClient.sql("update torneo set estado = 'EN_CURSO' where id = 1").update();
            var zona = ZoneId.of("Europe/Madrid");
            var fechaPrimera = LocalDate.now(zona).plusDays(5);
            var medianoche = fechaPrimera.atStartOfDay(zona).toOffsetDateTime();
            jdbcClient.sql("update fase set cierre_fichas_en = :inicio where id = 102").param("inicio", medianoche).update();
            assertEquals(101L, faseRepository.buscarParaOrganizacion(1).orElseThrow().getId());
            assertTrue(faseRepository.bloquearProgramadas(medianoche.toInstant()).isEmpty());

            var faseAnterior = faseRepository.getReferenceById(101L);
            faseAnterior.setEstado(EstadoFase.CERRADA);
            jdbcClient.sql("update fase set cierre_fichas_en = null where id = 102").update();
            jdbcClient.sql("update jornada set fecha = :fecha where id = 305").param("fecha", fechaPrimera).update();
            jdbcClient.sql("""
                    update partido set campo_id = 1, inicio_previsto = :inicio, fin_reserva = :fin where id = 404
                    """).param("inicio", medianoche.plusHours(10)).param("fin", medianoche.plusHours(11)).update();
            faseRepository.flush();

            assertTrue(calendarioTorneoService.consultar(1, 1).isAdmiteConfirmar());
            calendarioTorneoService.confirmarCalendario(1, 1);
            var fase = faseRepository.buscarParaOrganizacion(1).orElseThrow();
            assertEquals(102L, fase.getId());
            assertEquals(medianoche.toInstant(), fase.getCierreFichasEn());
            assertFalse(calendarioTorneoService.consultar(1, 1).isAdmiteConfirmar());
            fase.setCierreFichasEn(fechaPrimera.minusDays(6).atStartOfDay(zona).toInstant());
            calendarioTorneoService.abrirFasesProgramadas();
            faseRepository.flush();
            assertEquals(1, jdbcClient.sql("""
                    select count(*) from fase where id = 102 and estado = 'ABIERTA' and abierta_en = cierre_fichas_en
                    """).query(Integer.class).single());
        });
    }

    @Test
    void conservaLaFichaPorFaseYValidaCapitaniaDorsalesYArbitros() throws SQLException {
        assertEquals(10, numero("select equipo_id from ficha_plantilla where fase_id = 101 and jugador_id = 1"));
        assertEquals(40, numero("select equipo_id from ficha_plantilla where fase_id = 102 and jugador_id = 1"));
        rechaza("insert into ficha_plantilla values (101, 1, 30, 2)");
        rechaza("update ficha_plantilla set dorsal = 100 where fase_id = 101 and jugador_id = 1");
        rechaza("update ficha_plantilla set dorsal = 1 where fase_id = 101 and jugador_id = 2");
        rechaza("update plantilla_fase set capitan_id = 3 where fase_id = 101 and equipo_id = 10");
        rechaza("update plantilla_fase set capitan_id = null where fase_id = 101 and equipo_id = 10");
        rechaza("insert into asignacion_arbitral (partido_id, torneo_id, arbitro_id, asignado_por) values (401, 1, 1, 1)");
        ejecutar("insert into asignacion_arbitral (partido_id, torneo_id, arbitro_id, asignado_por) values (401, 1, 2, 1)");
    }

    @Test
    void validaLaReservaDelCampoYConservaLaJornadaAlReprogramar() throws SQLException {
        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            partidoService.programar(401, 1, hora("09:00"));
            assertThrows(IllegalStateException.class, () -> partidoService.programar(402, 1, hora("09:50")));
            assertThrows(IllegalArgumentException.class, () -> partidoService.programar(402, 2, hora("09:55")));
            partidoService.programar(402, 1, hora("09:55"));
            partidoService.programar(402, 1, hora("10:00"));

            var reserva = jdbcClient.sql("select * from partido where id = 402")
                    .query((fila, numero) -> {
                        assertEquals(302, fila.getLong("jornada_id"));
                        assertEquals(hora("10:00"), fila.getObject("inicio_previsto", OffsetDateTime.class).toInstant());
                        return fila.getObject("fin_reserva", OffsetDateTime.class).toInstant();
                    }).single();
            assertEquals(hora("10:55"), reserva);

            jdbcClient.sql("""
                    insert into acta (partido_id, fase_id, local_id, visitante_id, tipo, goles_local, goles_visitante, registrada_por)
                    values (402, 101, 30, 10, 'ORDINARIA', 1, 0, 1)
                    """).update();
            assertThrows(IllegalStateException.class, () -> partidoService.programar(402, 1, hora("11:00")));
        });

        rechaza("insert into descanso_jornada (jornada_id, fase_id, unidad_id, equipo_id, plaza_descanso) values (303, 101, 201, 10, 1)");
        assertEquals(0, numero("select partidos from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
    }

    @Test
    void impideSolapesDelArbitroEnCamposDistintosYAlTrasladarJornadas() {
        new TransactionTemplate(platformTransactionManager).executeWithoutResult(transaccion -> {
            transaccion.setRollbackOnly();
            jdbcClient.sql("insert into campo_temporada values (11, 2)").update();
            jdbcClient.sql("""
                    insert into asignacion_arbitral (partido_id, torneo_id, arbitro_id, asignado_por)
                    values (401, 1, 2, 1)
                    """).update();
            partidoService.programar(401, 1, hora("09:00"));

            var solape = assertThrows(IllegalStateException.class,
                    () -> partidoService.programarConDesignacion(402, 2, hora("09:50"), 2L));
            assertTrue(solape.getMessage().contains("El árbitro ya tiene otro partido"));
            partidoService.programarConDesignacion(402, 2, hora("09:55"), 2L);

            jdbcClient.sql("""
                    insert into asignacion_arbitral (partido_id, torneo_id, arbitro_id, asignado_por)
                    values (402, 1, 2, 1)
                    """).update();
            var inicio = Instant.parse("2026-11-02T09:50:00Z");
            partidoService.programar(402, 2, inicio);
            assertThrows(IllegalStateException.class, () -> partidoService.trasladarPartidosDeJornada(
                    302, LocalDate.of(2026, 11, 1), ZoneId.of("Europe/Madrid")));
            var guardado = jdbcClient.sql("select inicio_previsto from partido where id = 402")
                    .query(OffsetDateTime.class).single().toInstant();
            assertEquals(inicio, guardado);
        });
    }

    @Test
    void guardaLaReservaAlInvocarElServicioDirectamente() throws SQLException {
        try {
            partidoService.programar(401, 1, hora("09:00"));
            assertEquals(1, numero("select campo_id from partido where id = 401"));
        } finally {
            limpiarReservaDePrueba();
        }
    }

    @Test
    void rechazaUnaReservaConcurrenteAunqueLaOtraConexionHayaLeidoAntes() throws Exception {
        var transaccion = new TransactionTemplate(platformTransactionManager);
        try (var ejecutor = Executors.newSingleThreadExecutor()) {
            var leida = new CompletableFuture<Void>();
            var segundaReserva = transaccion.execute(primera -> {
                partidoService.programar(401, 1, hora("09:00"));
                var resultado = ejecutor.submit(() -> assertThrows(IllegalStateException.class,
                        () -> transaccion.executeWithoutResult(segunda -> {
                            assertEquals(0, jdbcClient.sql("select count(*) from partido where campo_id = 1")
                                    .query(Integer.class).single());
                            leida.complete(null);
                            partidoService.programar(402, 1, hora("09:50"));
                        })));
                leida.orTimeout(5, TimeUnit.SECONDS).join();
                return resultado;
            });
            assertTrue(segundaReserva.get(10, TimeUnit.SECONDS).getMessage().contains("La reserva se solapa"));
        } finally {
            limpiarReservaDePrueba();
        }
    }

    @Test
    void computaActasPendientesDobleAmarillaYExpulsionAdministrativa() throws SQLException {
        ejecutar("""
                insert into acta (partido_id, fase_id, local_id, visitante_id, tipo, goles_local, goles_visitante, registrada_por)
                values (401, 101, 10, 20, 'ORDINARIA', 1, 0, 2)
                """);
        rechaza("insert into participacion_acta values (401, 4, 101, 30, 10, 20, 'Diego', 4)");
        ejecutar("insert into participacion_acta values (401, 1, 101, 10, 10, 20, 'Ana', 1)");
        ejecutar("insert into gol_acta (partido_id, jugador_id) values (401, 1)");
        ejecutar("insert into tarjeta_acta (id, partido_id, jugador_id, fase_id, tipo) values (601, 401, 1, 101, 'AMARILLA')");
        ejecutar("""
                insert into tarjeta_acta (id, partido_id, jugador_id, fase_id, tipo, primera_amarilla_id)
                values (602, 401, 1, 101, 'SEGUNDA_AMARILLA', 601)
                """);
        ejecutar("""
                insert into sancion (id, temporada_id, fase_id, tipo, jugador_id, partidos_impuestos,
                    tarjeta_id, tipo_tarjeta, motivo, registrada_por)
                values (701, 11, 101, 'SUSPENSION_JUGADOR', 1, 4, 602, 'SEGUNDA_AMARILLA', 'Doble amarilla', 2)
                """);
        assertEquals(3, numero("select puntos from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
        assertEquals(2, numero("select amarillas from estadistica_jugador_fase where fase_id = 101 and jugador_id = 1"));
        assertEquals(3, numero("select peso_tarjetas from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
        assertEquals(4, numero("select partidos_pendientes from saldo_suspension where sancion_id = 701"));

        ejecutar("""
                insert into sancion (id, temporada_id, fase_id, tipo, equipo_id, motivo, registrada_por)
                values (702, 11, 101, 'EXPULSION_EQUIPO', 30, 'Expulsión de prueba', 1)
                """);
        ejecutar("""
                insert into acta (partido_id, fase_id, local_id, visitante_id, tipo, goles_local, goles_visitante,
                    validada_en, modo_validacion, expulsion_id, equipo_expulsado_id)
                values (402, 101, 30, 10, 'ADMINISTRATIVA', 0, 3, current_timestamp(6), 'EXPULSION_EQUIPO', 702, 30)
                """);
        ejecutar("insert into participacion_acta values (402, 2, 101, 10, 30, 10, 'Bea', 2)");
        ejecutar("insert into gol_acta (partido_id, jugador_id) values (402, 2), (402, 2), (402, 2)");
        ejecutar("insert into cumplimiento_sancion (sancion_id, partido_id, temporada_id) values (701, 402, 11)");
        ejecutar("update sancion set anulada_en = current_timestamp(6), anulada_por = 1 where id = 702");

        assertEquals(3, numero("select partidos_pendientes from saldo_suspension where sancion_id = 701"));
        assertEquals(1, numero("select partidos from estadistica_jugador_fase where fase_id = 101 and jugador_id = 2"));
        assertEquals(3, numero("select goles from estadistica_jugador_fase where fase_id = 101 and jugador_id = 2"));
        assertEquals(6, numero("select puntos from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
        assertEquals(0, numero("select count(*) from acta where partido_id = 403"));

        ejecutar("""
                insert into sancion (id, temporada_id, fase_id, tipo, equipo_id, puntos_deducidos, motivo, registrada_por)
                values (703, 11, 101, 'DEDUCCION_PUNTOS', 10, 2, 'Deducción de prueba', 1)
                """);
        assertEquals(2, numero("""
                select sum(puntos_deducidos) from sancion
                where fase_id = 101 and equipo_id = 10 and tipo = 'DEDUCCION_PUNTOS' and anulada_en is null
                """));
        assertEquals(2, numero("select puntos_deducidos from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
        assertEquals(4, numero("select puntos from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
        ejecutar("update sancion set anulada_en = current_timestamp(6), anulada_por = 1 where id = 703");
        assertEquals(6, numero("select puntos from balance_equipo_fase where fase_id = 101 and equipo_id = 10"));
        ejecutar("update temporada set estado = 'TERMINADA' where id = 11");
        assertEquals(1, numero("select count(*) from saldo_suspension where sancion_id = 701 and estado = 'CADUCADA' and partidos_pendientes = 0"));
    }

    @Test
    void vinculaLaBajaConElAltaElegidaYConservaElOrdenSorteado() throws SQLException {
        ejecutar("insert into equipo (id, torneo_id, nombre) values (60, 1, 'En espera desde antes')");
        ejecutar("""
                insert into lista_espera (id, torneo_id, equipo_id, inscrito_en) values
                    (1, 1, 60, '2026-09-01 07:00:00'),
                    (2, 1, 50, '2026-10-01 07:00:00')
                """);
        rechaza("insert into lista_espera (id, torneo_id, equipo_id) values (3, 1, 50)");
        ejecutar("""
                insert into sancion (id, temporada_id, fase_id, tipo, equipo_id, motivo, registrada_por)
                values (703, 11, 101, 'EXPULSION_EQUIPO', 30, 'Expulsión de prueba', 1)
                """);
        ejecutar("""
                insert into cambio_fase (id, torneo_id, temporada_origen_id, temporada_destino_id,
                    fase_origen_id, fase_destino_id, creado_por)
                values (801, 1, 11, 11, 101, 102, 1)
                """);
        rechaza("update cambio_fase set confirmado_en = current_timestamp(6), confirmado_por = 1 where id = 801");
        ejecutar("""
                insert into vacante_cambio_fase (id, cambio_id, torneo_id, fase_origen_id, fase_destino_id,
                    equipo_baja_id, expulsion_id)
                values (901, 801, 1, 101, 102, 30, 703)
                """);
        rechaza("""
                insert into alta_lista_espera (entrada_id, vacante_id, torneo_id, fase_destino_id, equipo_id, confirmado_por)
                values (1, 901, 1, 102, 50, 1)
                """);
        ejecutar("""
                insert into alta_lista_espera (entrada_id, vacante_id, torneo_id, fase_destino_id, equipo_id, confirmado_por)
                values (2, 901, 1, 102, 50, 1)
                """);
        ejecutar("update lista_espera set salida_en = current_timestamp(6) where id = 2");
        ejecutar("""
                insert into movimiento_equipo (cambio_id, equipo_id, torneo_id, fase_origen_id, fase_destino_id,
                    unidad_origen_id, unidad_destino_id, tipo, vacante_id)
                values (801, 50, 1, 101, 102, null, 202, 'ALTA', 901)
                """);
        assertEquals(60, numero("select equipo_id from lista_espera where salida_en is null"));

        ejecutar("""
                insert into sorteo (id, fase_id, unidad_id, tipo, clave_clasificacion)
                values (1001, 101, 201, 'DESEMPATE_DIVISION', 'jornada-4-equipos-10-20')
                """);
        ejecutar("insert into resultado_sorteo values (1001, 101, 10, 2), (1001, 101, 20, 1)");
        ejecutar("insert into clasificacion_cierre values (201, 101, 20, 1, 0, 1001)");
        rechaza("insert into clasificacion_cierre values (201, 101, 30, 2, 0, 1001)");
    }

    private Instant hora(String hora) {
        return Instant.parse("2026-11-01T" + hora + ":00Z");
    }

    private void limpiarReservaDePrueba() throws SQLException {
        ejecutar("update partido set campo_id = null, inicio_previsto = null, fin_reserva = null where id = 401");
        conexion.commit();
    }

    private void ejecutar(String sql) throws SQLException {
        try (var sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(sql);
        }
    }

    private long numero(String sql) throws SQLException {
        try (var sentencia = conexion.createStatement(); var resultado = sentencia.executeQuery(sql)) {
            assertTrue(resultado.next());
            return resultado.getLong(1);
        }
    }

    private void rechaza(String sql) throws SQLException {
        var punto = conexion.setSavepoint();
        try {
            SQLException error = assertThrows(SQLException.class, () -> ejecutar(sql));
            assertTrue(error.getSQLState().startsWith("23") || (!H2 && error.getErrorCode() == MYSQL_CHECK_VIOLADO),
                    error.getMessage());
        } finally {
            conexion.rollback(punto);
            conexion.releaseSavepoint(punto);
        }
    }
}
