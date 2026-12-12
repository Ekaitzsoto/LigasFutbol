package es.ligasfutbol.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.entities.FichaPlantilla;
import es.ligasfutbol.entities.InscripcionTemporada;
import es.ligasfutbol.entities.Jugador;
import es.ligasfutbol.entities.PlantillaFase;
import es.ligasfutbol.enums.EstadoFase;
import es.ligasfutbol.enums.EstadoTemporada;
import es.ligasfutbol.forms.FichaEquipoForm;
import es.ligasfutbol.repositories.FaseRepository;
import es.ligasfutbol.repositories.FichaPlantillaRepository;
import es.ligasfutbol.repositories.InscripcionTemporadaRepository;
import es.ligasfutbol.repositories.JugadorRepository;
import es.ligasfutbol.repositories.PartidoRepository;
import es.ligasfutbol.repositories.PartidoRepository.PartidoEquipo;
import es.ligasfutbol.repositories.PlantillaFaseRepository;
import es.ligasfutbol.repositories.TorneoRepository;
import es.ligasfutbol.services.OrganizacionTorneoService.CambioNoPermitido;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EquipoService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");

    @Autowired
    private AccesoService accesoService;
    @Autowired
    private FaseRepository faseRepository;
    @Autowired
    private InscripcionTemporadaRepository inscripcionTemporadaRepository;
    @Autowired
    private PlantillaFaseRepository plantillaFaseRepository;
    @Autowired
    private FichaPlantillaRepository fichaPlantillaRepository;
    @Autowired
    private JugadorRepository jugadorRepository;
    @Autowired
    private PartidoRepository partidoRepository;
    @Autowired
    private TorneoRepository torneoRepository;

    public Panel consultar(long usuarioId, long equipoId) {
        var equipo = accesoService.equipoDelResponsable(usuarioId, equipoId);
        var torneo = equipo.getTorneo();
        var fase = faseRepository.buscarUltimaDeTorneo(torneo.getId(), false).orElse(null);
        var plantilla = fase == null ? null : plantillaFaseRepository
                .findById(new PlantillaFase.Clave(fase.getId(), equipoId)).orElse(null);
        boolean editable = editable(fase) && inscrito(fase, equipoId);
        if (plantilla == null && editable) {
            plantilla = plantillaAnterior(fase, equipoId);
        }
        var fichas = plantilla == null ? List.<Ficha>of() : fichas(plantilla).stream()
                .map(ficha -> new Ficha(ficha.getJugador().getId(), ficha.getJugador().getNombreCompleto(), ficha.getDorsal()))
                .toList();

        var zona = ZoneId.of(torneo.getZonaHoraria());
        var proximos = new ArrayList<PartidoEquipo>();
        var jugados = new ArrayList<PartidoEquipo>();
        for (var partido : partidoRepository.listarDelEquipo(equipoId)) {
            if (partido.partido().estaDisputado() || partido.golesLocal() != null) {
                jugados.add(partido);
            } else {
                proximos.add(partido);
            }
        }
        proximos.sort(Comparator.comparing((PartidoEquipo p) -> p.partido().getFechaPrevista(),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(p -> p.partido().getInicioPrevisto(), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(p -> p.partido().getId()));
        jugados.sort(Comparator.comparing((PartidoEquipo p) -> fechaPartido(p), Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(p -> p.partido().getId(), Comparator.reverseOrder()));

        return new Panel(equipo.getNombre(), torneo.getNombre(), fase == null ? null : fase.getId(),
                editable, fase == null ? 0 : fase.getTemporada().getMaximoFichas(),
                fichas, plantilla == null ? null : plantilla.getCapitanId(),
                proximos.stream().map(p -> vistaPartido(p, zona)).toList(),
                jugados.stream().map(p -> vistaPartido(p, zona)).toList());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void guardarFicha(long usuarioId, long equipoId, long faseId, Long jugadorId, FichaEquipoForm formulario) {
        var fase = faseEditable(usuarioId, equipoId, faseId);
        var plantilla = prepararPlantilla(fase, equipoId);
        plantilla.volverAPreparacion();
        var fichas = fichas(plantilla);
        Integer dorsal = formulario.dorsal();
        if (dorsal == null || dorsal < 1 || dorsal > 99) {
            throw new CambioNoPermitido("Introduce un dorsal entre 1 y 99.");
        }
        if (fichas.stream().anyMatch(f -> f.getDorsal() == dorsal && !f.getJugador().getId().equals(jugadorId))) {
            throw new CambioNoPermitido("Ese dorsal ya está asignado a otro jugador.");
        }
        if (jugadorId != null) {
            fichaDeEquipo(plantilla, jugadorId).setDorsal(dorsal);
        } else {
            if (fichas.size() >= fase.getTemporada().getMaximoFichas()) {
                throw new CambioNoPermitido("El equipo ha alcanzado el máximo de fichas.");
            }
            var zona = ZoneId.of(fase.getTemporada().getTorneo().getZonaHoraria());
            var jugador = nuevoJugador(formulario, LocalDate.now(zona));
            guardarFicha(plantilla, jugadorRepository.save(jugador), dorsal);
        }
    }

    private Jugador nuevoJugador(FichaEquipoForm formulario, LocalDate hoy) {
        var jugador = new Jugador();
        jugador.setDni(validarTexto(formulario.dni(), "el DNI", 20, true));
        jugador.setNombre(validarTexto(formulario.nombre(), "el nombre", 160, true));
        jugador.setPrimerApellido(validarTexto(formulario.primerApellido(), "el primer apellido", 160, true));
        jugador.setSegundoApellido(validarTexto(formulario.segundoApellido(), "el segundo apellido", 160, false));
        var nacimiento = formulario.fechaNacimiento();
        if (nacimiento == null || nacimiento.isAfter(hoy) || nacimiento.getYear() < 1000) {
            throw new CambioNoPermitido("Introduce una fecha de nacimiento válida.");
        }
        jugador.setFechaNacimiento(nacimiento);
        return jugador;
    }

    private String validarTexto(String valor, String campo, int maximo, boolean obligatorio) {
        String texto = valor == null ? "" : valor.strip();
        if (texto.length() > maximo || (obligatorio && texto.isEmpty())) {
            throw new CambioNoPermitido("Comprueba " + campo + " (hasta " + maximo + " caracteres).");
        }
        return texto.isEmpty() ? null : texto;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void eliminarFicha(long usuarioId, long equipoId, long faseId, long jugadorId) {
        var plantilla = prepararPlantilla(faseEditable(usuarioId, equipoId, faseId), equipoId);
        var ficha = fichaDeEquipo(plantilla, jugadorId);
        plantilla.volverAPreparacion();
        if (Objects.equals(plantilla.getCapitanId(), jugadorId)) {
            plantilla.setCapitanId(null);
            plantillaFaseRepository.flush();
        }
        fichaPlantillaRepository.delete(ficha);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void guardarCapitan(long usuarioId, long equipoId, long faseId, long jugadorId) {
        var plantilla = prepararPlantilla(faseEditable(usuarioId, equipoId, faseId), equipoId);
        fichaDeEquipo(plantilla, jugadorId);
        plantilla.volverAPreparacion();
        plantilla.setCapitanId(jugadorId);
    }

    // El llamador ya tiene bloqueado el torneo o la fase.
    @Transactional
    public void copiarPlantillaSiExiste(Fase fase, long equipoId) {
        var clave = new PlantillaFase.Clave(fase.getId(), equipoId);
        if (!plantillaFaseRepository.existsById(clave) && plantillaAnterior(fase, equipoId) != null) {
            prepararPlantilla(fase, equipoId);
        }
    }

    @Transactional
    public void eliminarPlantillaDeInscripcion(Fase fase, long equipoId) {
        plantillaFaseRepository.findById(new PlantillaFase.Clave(fase.getId(), equipoId)).ifPresent(plantilla -> {
            plantilla.volverAPreparacion();
            plantilla.setCapitanId(null);
            plantillaFaseRepository.flush();
            fichaPlantillaRepository.deleteAll(fichas(plantilla));
            fichaPlantillaRepository.flush();
            plantillaFaseRepository.delete(plantilla);
            plantillaFaseRepository.flush();
        });
    }

    private Fase faseEditable(long usuarioId, long equipoId, long faseId) {
        long torneoId = accesoService.equipoDelResponsable(usuarioId, equipoId).getTorneo().getId();
        torneoRepository.bloquear(torneoId);
        var fase = faseRepository.buscarUltimaDeTorneo(torneoId, true).orElse(null);
        if (!editable(fase) || fase.getId() != faseId || !inscrito(fase, equipoId)) {
            throw new CambioNoPermitido("La plantilla de esa fase ya no se puede editar.");
        }
        return fase;
    }

    private boolean editable(Fase fase) {
        return fase != null && fase.getEstado() == EstadoFase.EN_PREPARACION
                && fase.getTemporada().getEstado() != EstadoTemporada.TERMINADA
                && (fase.getCierreFichasEn() == null || Instant.now().isBefore(fase.getCierreFichasEn()));
    }

    private boolean inscrito(Fase fase, long equipoId) {
        var clave = new InscripcionTemporada.Clave();
        clave.setTemporadaId(fase.getTemporada().getId());
        clave.setEquipoId(equipoId);
        return inscripcionTemporadaRepository.existsById(clave);
    }

    private PlantillaFase plantillaAnterior(Fase fase, long equipoId) {
        var temporada = fase.getTemporada();
        return plantillaFaseRepository.buscarAnterior(temporada.getTorneo().getId(), equipoId,
                temporada.getNumero(), fase.getNumero()).orElse(null);
    }

    private PlantillaFase prepararPlantilla(Fase fase, long equipoId) {
        var clave = new PlantillaFase.Clave(fase.getId(), equipoId);
        return plantillaFaseRepository.findById(clave)
                .orElseGet(() -> crearPlantilla(fase, clave, plantillaAnterior(fase, equipoId)));
    }

    private PlantillaFase crearPlantilla(Fase fase, PlantillaFase.Clave clave, PlantillaFase anterior) {
        var nueva = new PlantillaFase();
        nueva.setId(clave);
        nueva.setTemporadaId(fase.getTemporada().getId());
        var plantilla = plantillaFaseRepository.saveAndFlush(nueva);
        if (anterior != null) {
            for (var ficha : fichas(anterior)) {
                if (!fichaPlantillaRepository.existsById(new FichaPlantilla.Clave(fase.getId(), ficha.getJugador().getId()))) {
                    guardarFicha(plantilla, ficha.getJugador(), ficha.getDorsal());
                    if (ficha.getJugador().getId().equals(anterior.getCapitanId())) {
                        fichaPlantillaRepository.flush();
                        plantilla.setCapitanId(anterior.getCapitanId());
                    }
                }
            }
        }
        return plantilla;
    }

    private void guardarFicha(PlantillaFase plantilla, Jugador jugador, int dorsal) {
        var ficha = new FichaPlantilla();
        ficha.setId(new FichaPlantilla.Clave(plantilla.getId().getFaseId(), jugador.getId()));
        ficha.setEquipoId(plantilla.getId().getEquipoId());
        ficha.setJugador(jugador);
        ficha.setDorsal(dorsal);
        fichaPlantillaRepository.save(ficha);
    }

    private List<FichaPlantilla> fichas(PlantillaFase plantilla) {
        return fichaPlantillaRepository.listar(plantilla.getId().getFaseId(), plantilla.getId().getEquipoId());
    }

    private FichaPlantilla fichaDeEquipo(PlantillaFase plantilla, long jugadorId) {
        return fichaPlantillaRepository.findById(new FichaPlantilla.Clave(plantilla.getId().getFaseId(), jugadorId))
                .filter(ficha -> ficha.getEquipoId().equals(plantilla.getId().getEquipoId()))
                .orElseThrow(() -> new CambioNoPermitido("El jugador no pertenece a esta plantilla."));
    }

    private static Instant fechaPartido(PartidoEquipo partido) {
        var datos = partido.partido();
        return datos.estaDisputado() ? datos.getDisputadoEn() : datos.getInicioPrevisto();
    }

    private PartidoVista vistaPartido(PartidoEquipo partido, ZoneId zona) {
        var datos = partido.partido();
        var instante = fechaPartido(partido);
        String fecha = instante != null ? FECHA_HORA.format(instante.atZone(zona))
                : datos.getFechaPrevista() == null ? "Por determinar" : FECHA.format(datos.getFechaPrevista());
        String resultado = partido.golesLocal() == null ? null : partido.golesLocal() + " – " + partido.golesVisitante();
        return new PartidoVista(partido.local(), partido.visitante(), partido.campo(), fecha, resultado);
    }

    @Value
    public static class Ficha {
        long jugadorId;
        String nombre;
        int dorsal;
    }

    @Value
    public static class PartidoVista {
        String local;
        String visitante;
        String campo;
        String fecha;
        String resultado;
    }

    @Value
    public static class Panel {
        String nombre;
        String torneo;
        Long faseId;
        boolean editable;
        int maximoFichas;
        List<Ficha> fichas;
        Long capitanId;
        List<PartidoVista> proximos;
        List<PartidoVista> jugados;
    }
}
