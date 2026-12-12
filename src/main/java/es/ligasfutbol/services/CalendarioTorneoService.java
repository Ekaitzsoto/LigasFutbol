package es.ligasfutbol.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import es.ligasfutbol.entities.AsignacionArbitral;
import es.ligasfutbol.entities.Campo;
import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.entities.Jornada;
import es.ligasfutbol.entities.Partido;
import es.ligasfutbol.entities.UnidadFase;
import es.ligasfutbol.enums.EstadoFase;
import es.ligasfutbol.enums.EstadoTemporada;
import es.ligasfutbol.enums.EstadoTorneo;
import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.forms.ProgramarPartidoForm;
import es.ligasfutbol.repositories.AsignacionArbitralRepository;
import es.ligasfutbol.repositories.CampoRepository;
import es.ligasfutbol.repositories.FaseRepository;
import es.ligasfutbol.repositories.JornadaRepository;
import es.ligasfutbol.repositories.PartidoRepository;
import es.ligasfutbol.repositories.TorneoRepository;
import es.ligasfutbol.repositories.UnidadFaseRepository;
import es.ligasfutbol.repositories.UsuarioRolTorneoRepository;
import es.ligasfutbol.services.OrganizacionTorneoService.CambioNoPermitido;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalendarioTorneoService {

    @Autowired
    private AccesoService accesoService;

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private FaseRepository faseRepository;

    @Autowired
    private UnidadFaseRepository unidadFaseRepository;

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private JornadaRepository jornadaRepository;

    @Autowired
    private PartidoRepository partidoRepository;

    @Autowired
    private PartidoService partidoService;

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private UsuarioRolTorneoRepository usuarioRolTorneoRepository;

    @Autowired
    private AsignacionArbitralRepository asignacionArbitralRepository;

    @Transactional(readOnly = true)
    public Calendario consultar(long usuarioId, long torneoId) {
        var acceso = accesoService.accesoTorneo(usuarioId, torneoId, Rol.ORGANIZADOR);
        var fase = faseRepository.buscarParaOrganizacion(torneoId)
                .orElseThrow(() -> new CambioNoPermitido("El torneo todavía no tiene una fase configurada."));
        comprobarCalendarioDisponible(fase);
        var temporada = fase.getTemporada();
        var zona = ZoneId.of(temporada.getTorneo().getZonaHoraria());
        var grupos = unidadFaseRepository.listarDeFase(fase.getId());
        var jornadas = jornadaRepository.listarDeFase(fase.getId());
        var partidos = partidoRepository.listarDeFase(fase.getId()).stream()
                .collect(Collectors.groupingBy(Partido::getJornadaId));
        var asignaciones = asignacionArbitralRepository.listarDeFase(fase.getId()).stream()
                .collect(Collectors.toMap(AsignacionArbitral::getPartidoId, AsignacionArbitral::getArbitroId));

        var nombres = new HashMap<Long, String>();
        var plantillas = grupos.stream().map(grupo -> {
            var equipos = new ArrayList<Long>();
            grupo.getPlazas().values().forEach(plaza -> {
                var equipo = plaza.getEquipo();
                if (equipo != null) {
                    nombres.put(equipo.getId(), equipo.getNombre());
                    equipos.add(equipo.getId());
                }
            });
            return new Grupo(grupo.getId(), grupo.getNombreCompeticion(), equipos, grupo.getPlazas().size());
        }).toList();
        boolean editable = fase.getEstado() != EstadoFase.CERRADA;
        var detalle = new ArrayList<JornadaVista>();
        for (var jornada : jornadas) {
            var partidosJornada = partidos.getOrDefault(jornada.getId(), List.of()).stream()
                    .collect(Collectors.groupingBy(Partido::getUnidadId));
            var cruces = new ArrayList<GrupoVista>();
            for (var grupo : plantillas) {
                var convocados = new HashSet<Long>();
                var partidosGrupo = partidosJornada.getOrDefault(grupo.getId(), List.of()).stream().map(partido -> {
                    convocados.add(partido.getLocalId());
                    convocados.add(partido.getVisitanteId());
                    var inicio = partido.getInicioPrevisto() == null ? null : partido.getInicioPrevisto().atZone(zona);
                    var fechaPartido = partido.getFechaPrevista() == null ? jornada.getFecha() : partido.getFechaPrevista();
                    return new PartidoVista(partido.getId(), nombres.get(partido.getLocalId()), nombres.get(partido.getVisitanteId()),
                            inicio == null ? fechaPartido : inicio.toLocalDate(),
                            inicio == null ? null : inicio.toLocalTime(), partido.getCampoId(), asignaciones.get(partido.getId()),
                            editable && !partido.estaDisputado());
                }).toList();
                int rondas = grupo.getPlazas() - (grupo.getPlazas() % 2 == 0 ? 1 : 0);
                if (!partidosGrupo.isEmpty() || (grupo.getPlazas() >= 2 && jornada.getNumero() <= rondas)) {
                    var descansos = grupo.getEquipos().stream()
                            .filter(id -> !convocados.contains(id)).map(nombres::get).sorted().toList();
                    cruces.add(new GrupoVista(grupo.getNombre(), partidosGrupo, descansos));
                }
            }
            detalle.add(new JornadaVista(jornada.getId(), jornada.getNumero(), jornada.getFecha(), cruces,
                    editable && jornada.getIniciadaEn() == null, puedeDesignar(jornada, zona)));
        }

        return new Calendario(acceso, zona.getId(),
                calendarioPendiente(fase) && jornadas.isEmpty()
                        && plantillas.stream().anyMatch(grupo -> grupo.getEquipos().size() >= 2),
                calendarioPendiente(fase) && !jornadas.isEmpty(),
                detalle,
                campoRepository.listarDeTemporada(temporada.getId()),
                usuarioRolTorneoRepository.listarUsuarios(torneoId, Rol.ARBITRO, true).stream()
                        .map(usuario -> new ArbitroVista(usuario.getId(), usuario.getNombre(), usuario.getCorreo())).toList());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void generarCruces(long usuarioId, long torneoId) {
        var fase = faseParaModificar(usuarioId, torneoId);
        if (!calendarioPendiente(fase) || !jornadaRepository.listarDeFase(fase.getId()).isEmpty()) {
            throw new CambioNoPermitido("Los cruces se generan una sola vez durante la preparación de la fase.");
        }

        var grupos = unidadFaseRepository.listarDeFase(fase.getId());
        var jornadas = new ArrayList<Jornada>();
        var partidos = new ArrayList<Partido>();
        for (var grupo : grupos) {
            var equipos = new ArrayList<>(grupo.getPlazas().values().stream()
                    .map(plaza -> plaza.getEquipo() == null ? null : plaza.getEquipo().getId())
                    .toList());
            if (equipos.size() < 2) {
                continue;
            }
            Collections.shuffle(equipos);
            if (equipos.size() % 2 != 0) {
                equipos.add(null);
            }

            int rondas = equipos.size() - 1;
            for (int ronda = 0; ronda < rondas; ronda++) {
                if (jornadas.size() <= ronda) {
                    var jornada = new Jornada();
                    jornada.setFaseId(fase.getId());
                    jornada.setNumero(ronda + 1);
                    jornadas.add(jornadaRepository.save(jornada));
                }
                for (int indice = 0; indice < equipos.size() / 2; indice++) {
                    var primero = equipos.get(indice);
                    var segundo = equipos.get(equipos.size() - 1 - indice);
                    if (primero != null && segundo != null) {
                        boolean invierteLocal = (ronda + indice) % 2 != 0;
                        partidos.add(crearPartido(fase, grupo, jornadas.get(ronda),
                                invierteLocal ? segundo : primero, invierteLocal ? primero : segundo));
                    }
                }
                Collections.rotate(equipos.subList(1, equipos.size()), 1);
            }
        }
        if (partidos.isEmpty()) {
            throw new CambioNoPermitido("Hace falta al menos un grupo con dos equipos para generar cruces.");
        }
        partidoRepository.saveAll(partidos);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void confirmarCalendario(long usuarioId, long torneoId) {
        var fase = faseParaModificar(usuarioId, torneoId);
        var temporada = fase.getTemporada();
        var torneo = temporada.getTorneo();
        if (!calendarioPendiente(fase)) {
            throw new CambioNoPermitido("El calendario de esta fase ya no está en configuración.");
        }

        var jornadas = jornadaRepository.listarDeFase(fase.getId());
        var partidos = partidoRepository.listarDeFase(fase.getId());
        if (jornadas.isEmpty() || partidos.isEmpty()
                || jornadas.stream().anyMatch(jornada -> jornada.getFecha() == null)
                || partidos.stream().anyMatch(partido -> partido.getInicioPrevisto() == null || partido.getCampoId() == null)) {
            throw new CambioNoPermitido("Para confirmar, guarda la fecha de todas las jornadas y programa todos los partidos.");
        }

        var primeraFecha = jornadas.stream().filter(jornada -> jornada.getNumero() == 1)
                .map(Jornada::getFecha).findFirst()
                .orElseThrow(() -> new CambioNoPermitido("Configura la fecha de la primera jornada."));
        programarInicioFase(fase, primeraFecha, ZoneId.of(torneo.getZonaHoraria()));
        temporada.setEstado(EstadoTemporada.ACTIVA);
        torneo.setEstado(EstadoTorneo.EN_CURSO);
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void abrirFasesProgramadas() {
        var ahora = Instant.now().truncatedTo(ChronoUnit.MICROS);
        faseRepository.bloquearProgramadas(ahora).forEach(this::abrirSiCorresponde);
    }

    private boolean calendarioPendiente(Fase fase) {
        return fase.getEstado() == EstadoFase.EN_PREPARACION && fase.getCierreFichasEn() == null;
    }

    private void programarInicioFase(Fase fase, LocalDate primeraFecha, ZoneId zona) {
        fase.setCierreFichasEn(primeraFecha.atStartOfDay(zona).toInstant());
        abrirSiCorresponde(fase);
    }

    private void abrirSiCorresponde(Fase fase) {
        var inicio = fase.getCierreFichasEn();
        if (fase.getEstado() == EstadoFase.EN_PREPARACION && inicio != null && !inicio.isAfter(Instant.now())) {
            if (fase.getNumero() > 1 || fase.getTemporada().getNumero() > 1) {
                unidadFaseRepository.listarDeFase(fase.getId()).forEach(unidad ->
                        unidad.getPlazas().values().forEach(plaza -> {
                            if (plaza.getEquipo() != null) {
                                equipoService.copiarPlantillaSiExiste(fase, plaza.getEquipo().getId());
                            }
                        }));
            }
            fase.setAbiertaEn(inicio);
            fase.setEstado(EstadoFase.ABIERTA);
        }
    }

    private Partido crearPartido(Fase fase, UnidadFase grupo, Jornada jornada, long localId, long visitanteId) {
        var partido = new Partido();
        partido.setTorneoId(fase.getTemporada().getTorneo().getId());
        partido.setTemporada(fase.getTemporada());
        partido.setFaseId(fase.getId());
        partido.setJornadaId(jornada.getId());
        partido.setUnidadId(grupo.getId());
        partido.setLocalId(localId);
        partido.setVisitanteId(visitanteId);
        partido.setEquipoMenorId(Math.min(localId, visitanteId));
        partido.setEquipoMayorId(Math.max(localId, visitanteId));
        return partido;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void fecharJornada(long usuarioId, long torneoId, long jornadaId, LocalDate fecha) {
        var fase = faseParaModificar(usuarioId, torneoId);
        var jornada = jornadaDeFase(jornadaId, fase);
        if (fecha == null || jornada.getIniciadaEn() != null) {
            throw new CambioNoPermitido("Indica una fecha para una jornada que todavía no haya empezado.");
        }
        var zona = ZoneId.of(fase.getTemporada().getTorneo().getZonaHoraria());
        try {
            partidoService.trasladarPartidosDeJornada(jornadaId, fecha, zona);
        } catch (IllegalArgumentException | IllegalStateException error) {
            throw new CambioNoPermitido("No se pudo actualizar la jornada. " + error.getMessage(), error);
        }
        jornada.setFecha(fecha);
        if (jornada.getNumero() == 1 && fase.getEstado() == EstadoFase.EN_PREPARACION
                && fase.getCierreFichasEn() != null) {
            programarInicioFase(fase, fecha, zona);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void programar(long usuarioId, long torneoId, long partidoId, ProgramarPartidoForm formulario) {
        var fase = faseParaModificar(usuarioId, torneoId);
        var partido = partidoRepository.findById(partidoId)
                .filter(registro -> registro.getFaseId().equals(fase.getId()))
                .orElseThrow(() -> new CambioNoPermitido("El partido no pertenece a la fase seleccionada."));
        var jornada = jornadaDeFase(partido.getJornadaId(), fase);
        if (jornada.getFecha() == null || formulario.fecha() == null || formulario.hora() == null || formulario.campoId() == null) {
            throw new CambioNoPermitido("Configura la fecha de la jornada e indica fecha, hora y campo para el partido.");
        }

        var zona = ZoneId.of(fase.getTemporada().getTorneo().getZonaHoraria());
        var inicioLocal = formulario.fecha().atTime(formulario.hora());
        if (zona.getRules().getValidOffsets(inicioLocal).isEmpty()) {
            throw new CambioNoPermitido("Esa hora no existe en la zona horaria del torneo.");
        }

        try {
            partidoService.programarConDesignacion(partidoId, formulario.campoId(),
                    inicioLocal.atZone(zona).toInstant(), formulario.arbitroId());
        } catch (IllegalArgumentException | IllegalStateException error) {
            throw new CambioNoPermitido(error.getMessage(), error);
        }
        actualizarArbitro(partidoId, torneoId, usuarioId, formulario.arbitroId(), jornada, zona);
    }

    private void actualizarArbitro(long partidoId, long torneoId, long usuarioId, Long arbitroId, Jornada jornada, ZoneId zona) {
        var actual = asignacionArbitralRepository.findById(partidoId).orElse(null);
        if (Objects.equals(arbitroId, actual == null ? null : actual.getArbitroId())) {
            return;
        }
        if (!puedeDesignar(jornada, zona)) {
            throw new CambioNoPermitido("El plazo de designación arbitral terminó a las 00:00 del día de la jornada.");
        }
        if (arbitroId == null) {
            asignacionArbitralRepository.deleteById(partidoId);
            return;
        }
        if (usuarioRolTorneoRepository.listarUsuarios(torneoId, Rol.ARBITRO, true).stream()
                .noneMatch(usuario -> usuario.getId().equals(arbitroId))) {
            throw new CambioNoPermitido("Selecciona un árbitro activo de este torneo.");
        }

        var asignacion = actual == null ? new AsignacionArbitral() : actual;
        asignacion.setPartidoId(partidoId);
        asignacion.setTorneoId(torneoId);
        asignacion.setArbitroId(arbitroId);
        asignacion.setAsignadoPor(usuarioId);
        asignacion.setAsignadoEn(Instant.now().truncatedTo(ChronoUnit.MICROS));
        asignacionArbitralRepository.save(asignacion);
    }

    private boolean puedeDesignar(Jornada jornada, ZoneId zona) {
        return jornada.getFecha() != null && LocalDate.now(zona).isBefore(jornada.getFecha());
    }

    private Jornada jornadaDeFase(long jornadaId, Fase fase) {
        return jornadaRepository.findById(jornadaId)
                .filter(jornada -> jornada.getFaseId().equals(fase.getId()))
                .orElseThrow(() -> new CambioNoPermitido("La jornada no pertenece a la fase seleccionada."));
    }

    private Fase faseParaModificar(long usuarioId, long torneoId) {
        accesoService.accesoTorneo(usuarioId, torneoId, Rol.ORGANIZADOR);
        torneoRepository.bloquear(torneoId);
        var fase = faseRepository.bloquearParaOrganizacion(torneoId)
                .orElseThrow(() -> new CambioNoPermitido("El torneo todavía no tiene una fase configurada."));
        comprobarCalendarioDisponible(fase);
        abrirSiCorresponde(fase);
        if (fase.getEstado() == EstadoFase.CERRADA) {
            throw new CambioNoPermitido("La fase ya está cerrada.");
        }
        return fase;
    }

    private EstadoTorneo comprobarCalendarioDisponible(Fase fase) {
        var estado = fase.getTemporada().getTorneo().getEstado();
        if (!estado.isCalendarioDisponible()) {
            throw new CambioNoPermitido("Genera los grupos antes de configurar el calendario.");
        }
        return estado;
    }

    @Value
    public static class Calendario {
        AccesoService.Acceso acceso;
        String zonaHoraria;
        boolean admiteCruces;
        boolean admiteConfirmar;
        List<JornadaVista> jornadas;
        List<Campo> campos;
        List<ArbitroVista> arbitros;
    }

    @Value
    public static class JornadaVista {
        long id;
        int numero;
        LocalDate fecha;
        List<GrupoVista> grupos;
        boolean admiteFecha;
        boolean admiteArbitro;
    }

    @Value
    public static class GrupoVista {
        String nombre;
        List<PartidoVista> partidos;
        List<String> descansos;
    }

    @Value
    public static class PartidoVista {
        long id;
        String local;
        String visitante;
        LocalDate fecha;
        LocalTime hora;
        Long campoId;
        Long arbitroId;
        boolean editable;
    }

    @Value
    public static class ArbitroVista {
        long id;
        String nombre;
        String correo;
    }

    @Value
    private static class Grupo {
        Long id;
        String nombre;
        List<Long> equipos;
        int plazas;
    }
}
