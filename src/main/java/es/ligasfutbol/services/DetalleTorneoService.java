package es.ligasfutbol.services;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import es.ligasfutbol.entities.Acta;
import es.ligasfutbol.entities.AsignacionArbitral;
import es.ligasfutbol.entities.Campo;
import es.ligasfutbol.entities.DivisionTemporada;
import es.ligasfutbol.entities.Jornada;
import es.ligasfutbol.entities.Partido;
import es.ligasfutbol.entities.UnidadFase;
import es.ligasfutbol.entities.Usuario;
import es.ligasfutbol.repositories.ActaRepository;
import es.ligasfutbol.repositories.AsignacionArbitralRepository;
import es.ligasfutbol.repositories.CampoRepository;
import es.ligasfutbol.repositories.DivisionTemporadaRepository;
import es.ligasfutbol.repositories.FaseRepository;
import es.ligasfutbol.repositories.JornadaRepository;
import es.ligasfutbol.repositories.PartidoRepository;
import es.ligasfutbol.repositories.TemporadaRepository;
import es.ligasfutbol.repositories.TorneoRepository;
import es.ligasfutbol.repositories.UnidadFaseRepository;
import es.ligasfutbol.repositories.UsuarioRepository;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DetalleTorneoService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");
    private static final Comparator<Partido> ORDEN_PARTIDOS = Comparator
            .comparing(Partido::getInicioPrevisto, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Partido::getId);

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private FaseRepository faseRepository;

    @Autowired
    private UnidadFaseRepository unidadFaseRepository;

    @Autowired
    private DivisionTemporadaRepository divisionTemporadaRepository;

    @Autowired
    private TemporadaRepository temporadaRepository;

    @Autowired
    private JornadaRepository jornadaRepository;

    @Autowired
    private PartidoRepository partidoRepository;

    @Autowired
    private ActaRepository actaRepository;

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private AsignacionArbitralRepository asignacionArbitralRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClasificacionService clasificacionService;

    @Transactional(readOnly = true)
    public Optional<Detalle> consultar(long torneoId, Integer nivelDivision, Integer numeroJornada) {
        var torneo = torneoRepository.findById(torneoId).orElse(null);
        if (torneo == null) {
            return Optional.empty();
        }
        var fase = faseRepository.buscarParaDetalle(torneoId).orElse(null);
        var temporada = fase == null ? temporadaRepository.buscarPrimeraDeTorneo(torneoId).orElse(null)
                : fase.getTemporada();
        var divisiones = temporada == null ? List.<DivisionTemporada>of()
                : divisionTemporadaRepository.listarDeTemporada(temporada.getId());
        var activa = divisiones.stream().filter(division -> nivelDivision != null && division.getNivel() == nivelDivision)
                .findFirst().orElse(divisiones.isEmpty() ? null : divisiones.getFirst());
        if (fase == null || activa == null) {
            var vacias = divisiones.stream().map(DivisionVista::vacia).toList();
            return Optional.of(new Detalle(torneoId, torneo.getNombre(), null, vacias,
                    activa == null ? null : activa.getNivel()));
        }

        var zona = ZoneId.of(torneo.getZonaHoraria());
        var unidades = unidadFaseRepository.listarDeFase(fase.getId());
        var nombres = new HashMap<Long, String>();
        for (var unidad : unidades) {
            unidad.getPlazas().values().forEach(plaza -> {
                var equipo = plaza.getEquipo();
                if (equipo != null) {
                    nombres.put(equipo.getId(), equipo.getNombre());
                }
            });
        }
        var actas = actaRepository.listarDeFase(fase.getId());
        var actasPorPartido = actas.stream().collect(Collectors.toMap(Acta::getPartidoId, acta -> acta));
        var partidosPorUnidad = partidoRepository.listarDeFase(fase.getId()).stream()
                .collect(Collectors.groupingBy(Partido::getUnidadId, Collectors.groupingBy(Partido::getJornadaId)));
        var jornadas = jornadaRepository.listarDeFase(fase.getId());
        var numerosJornada = jornadas.stream().map(Jornada::getNumero).toList();
        var tablas = clasificacionService.consultar(fase, unidades, nombres, actas);
        var datosPartidos = prepararDatosPartidos(fase.getId(), temporada.getId(), nombres, actasPorPartido, zona);

        var unidadesPorDivision = unidadesPorDivision(divisiones, unidades);
        var vistas = new ArrayList<DivisionVista>();
        for (var division : divisiones) {
            var unidad = unidadesPorDivision.get(division.getId());
            if (unidad == null) {
                vistas.add(DivisionVista.vacia(division));
                continue;
            }

            var partidosPorJornada = partidosPorUnidad.getOrDefault(unidad.getId(), Map.of());
            var jornada = seleccionarJornada(jornadas, division.getNivel() == activa.getNivel() ? numeroJornada : null,
                    partidosPorJornada, actasPorPartido, zona);
            var partidos = jornada == null ? List.<PartidoVista>of()
                    : presentarPartidos(jornada, partidosPorJornada.getOrDefault(jornada.getId(), List.of()), datosPartidos);
            vistas.add(new DivisionVista(division.getNivel(), division.getNombre(), tablas.get(unidad.getId()),
                    numerosJornada, jornada == null ? null : jornada.getNumero(), partidos));
        }
        return Optional.of(new Detalle(torneoId, torneo.getNombre(), temporada.getNombre() + " · Fase " + fase.getNumero(),
                vistas, activa.getNivel()));
    }

    private Map<Long, UnidadFase> unidadesPorDivision(List<DivisionTemporada> divisiones, List<UnidadFase> unidades) {
        var correspondencias = new HashMap<Long, UnidadFase>();
        var grupos = new ArrayList<UnidadFase>();
        for (var unidad : unidades) {
            if (unidad.getDivision() == null) {
                grupos.add(unidad);
            } else {
                correspondencias.put(unidad.getDivision().getId(), unidad);
            }
        }

        // Los grupos iniciales se corresponden por orden con las divisiones configuradas, hasta el reparto deportivo.
        var gruposDisponibles = grupos.iterator();
        for (var division : divisiones) {
            if (!correspondencias.containsKey(division.getId()) && gruposDisponibles.hasNext()) {
                correspondencias.put(division.getId(), gruposDisponibles.next());
            }
        }
        return correspondencias;
    }

    private Jornada seleccionarJornada(List<Jornada> jornadas, Integer numeroJornada, Map<Long, List<Partido>> partidos,
                                       Map<Long, Acta> actas, ZoneId zona) {
        if (jornadas.isEmpty()) {
            return null;
        }
        var solicitada = jornadas.stream().filter(jornada -> numeroJornada != null && jornada.getNumero() == numeroJornada).findFirst();
        if (solicitada.isPresent()) {
            return solicitada.get();
        }

        // La fecha real del encuentro cuenta si se reprogramó fuera de la jornada original.
        var pendientes = new HashMap<Long, Instant>();
        for (var jornada : jornadas) {
            for (var partido : partidos.getOrDefault(jornada.getId(), List.of())) {
                if (!actas.containsKey(partido.getId()) && !partido.estaDisputado()) {
                    pendientes.merge(jornada.getId(), inicioPendiente(partido, jornada, zona),
                            (antes, despues) -> antes.isBefore(despues) ? antes : despues);
                }
            }
        }
        return jornadas.stream().filter(jornada -> pendientes.containsKey(jornada.getId()))
                .min(Comparator.comparing((Jornada jornada) -> pendientes.get(jornada.getId())).thenComparingInt(Jornada::getNumero))
                .orElse(jornadas.getLast());
    }

    private Instant inicioPendiente(Partido partido, Jornada jornada, ZoneId zona) {
        if (partido.getInicioPrevisto() != null) {
            return partido.getInicioPrevisto();
        }
        var fecha = partido.getFechaPrevista() == null ? jornada.getFecha() : partido.getFechaPrevista();
        return fecha == null ? Instant.MAX : fecha.atStartOfDay(zona).toInstant();
    }

    private DatosPartidos prepararDatosPartidos(long faseId, long temporadaId, Map<Long, String> equipos,
                                                Map<Long, Acta> actas, ZoneId zona) {
        var asignaciones = asignacionArbitralRepository.listarDeFase(faseId);
        var idsArbitros = asignaciones.stream().map(AsignacionArbitral::getArbitroId).distinct().toList();
        var arbitros = usuarioRepository.findAllById(idsArbitros).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNombre));
        var arbitrosPorPartido = asignaciones.stream().collect(Collectors.toMap(AsignacionArbitral::getPartidoId,
                asignacion -> arbitros.getOrDefault(asignacion.getArbitroId(), "Sin designar")));
        var campos = campoRepository.listarDeTemporada(temporadaId).stream()
                .collect(Collectors.toMap(Campo::getId, Campo::getNombre));
        return new DatosPartidos(equipos, actas, arbitrosPorPartido, campos, zona);
    }

    private List<PartidoVista> presentarPartidos(Jornada jornada, List<Partido> partidos, DatosPartidos datos) {
        return partidos.stream().sorted(ORDEN_PARTIDOS).map(partido -> {
            var acta = datos.actas().get(partido.getId());
            var inicio = partido.getInicioPrevisto() == null ? null : partido.getInicioPrevisto().atZone(datos.zona());
            var fecha = partido.getFechaPrevista() == null ? jornada.getFecha() : partido.getFechaPrevista();
            String horario = inicio != null ? FECHA_HORA.format(inicio)
                    : fecha == null ? "Fecha por confirmar" : FECHA.format(fecha) + " · Hora por confirmar";
            String fechaIso = inicio != null ? inicio.toOffsetDateTime().toString() : fecha == null ? null : fecha.toString();
            String marcador = acta == null ? null : acta.getGolesLocal() + " - " + acta.getGolesVisitante();
            return new PartidoVista(datos.equipos().get(partido.getLocalId()), datos.equipos().get(partido.getVisitanteId()),
                    datos.campos().getOrDefault(partido.getCampoId(), "Campo por confirmar"), horario, fechaIso, marcador,
                    datos.arbitros().getOrDefault(partido.getId(), "Sin designar"));
        }).toList();
    }

    @Value
    public static class Detalle {
        long id;
        String nombre;
        String fase;
        List<DivisionVista> divisiones;
        Integer divisionActiva;
    }

    @Value
    public static class DivisionVista {
        int nivel;
        String nombre;
        ClasificacionService.Tabla tabla;
        List<Integer> jornadas;
        Integer jornadaActiva;
        List<PartidoVista> partidos;

        private static DivisionVista vacia(DivisionTemporada division) {
            return new DivisionVista(division.getNivel(), division.getNombre(), null, List.of(), null, List.of());
        }
    }

    private record DatosPartidos(Map<Long, String> equipos, Map<Long, Acta> actas, Map<Long, String> arbitros,
                                 Map<Long, String> campos, ZoneId zona) {
    }

    @Value
    public static class PartidoVista {
        String local;
        String visitante;
        String campo;
        String horario;
        String fechaIso;
        String marcador;
        String arbitro;
    }
}
