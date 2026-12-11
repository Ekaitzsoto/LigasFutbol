package es.ligasfutbol.services;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import es.ligasfutbol.entities.AsignacionArbitral;
import es.ligasfutbol.entities.Partido;
import es.ligasfutbol.repositories.AsignacionArbitralRepository;
import es.ligasfutbol.repositories.CampoRepository;
import es.ligasfutbol.repositories.PartidoRepository;
import es.ligasfutbol.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartidoService {

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private PartidoRepository partidoRepository;

    @Autowired
    private AsignacionArbitralRepository asignacionArbitralRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void programar(long partidoId, long campoId, Instant inicioPrevisto) {
        guardarReserva(partidoId, campoId, inicioPrevisto, arbitroAsignado(partidoId));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void programarConDesignacion(long partidoId, long campoId, Instant inicioPrevisto, Long arbitroId) {
        guardarReserva(partidoId, campoId, inicioPrevisto, arbitroId);
    }

    private void guardarReserva(long partidoId, long campoId, Instant inicioPrevisto, Long arbitroId) {
        var inicio = Objects.requireNonNull(inicioPrevisto, "El inicio del partido es obligatorio")
                .truncatedTo(ChronoUnit.MICROS);

        // Se bloquea el campo aunque todavía no tenga partidos.
        if (!campoRepository.bloquear(campoId)) {
            throw new IllegalArgumentException("El campo no existe");
        }

        var partido = partidoRepository.bloquear(partidoId)
                .orElseThrow(() -> new IllegalArgumentException("El partido no existe"));
        if (partido.estaDisputado() || partidoRepository.tieneActa(partidoId)) {
            throw new IllegalStateException("El partido ya se ha disputado o resuelto");
        }
        var temporada = partido.getTemporada();
        if (!campoRepository.estaHabilitado(temporada.getId(), campoId)) {
            throw new IllegalArgumentException("El campo no está habilitado para la temporada");
        }

        var fin = inicio.plus(Duration.ofMinutes(temporada.getMinutosReserva()));
        if (partidoRepository.existeSolape(partidoId, campoId, inicio, fin)) {
            throw new IllegalStateException("La reserva se solapa con otro partido del campo");
        }
        if (arbitroId != null) {
            usuarioRepository.bloquear(arbitroId);
            if (asignacionArbitralRepository.existeSolape(partidoId, arbitroId, inicio, fin)) {
                throw new IllegalStateException("El árbitro ya tiene otro partido que se solapa con este horario");
            }
        }

        partido.actualizarProgramacion(campoId, inicio, fin);
        partido.setFechaPrevista(inicio.atZone(ZoneId.of(temporada.getTorneo().getZonaHoraria())).toLocalDate());
        partidoRepository.flush();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void trasladarPartidosDeJornada(long jornadaId, LocalDate fecha, ZoneId zona) {
        var partidos = partidoRepository.listarDeJornada(jornadaId);
        var partidosATrasladar = partidos.stream()
                .filter(p -> p.getInicioPrevisto() != null && !p.getInicioPrevisto().atZone(zona).toLocalDate().equals(fecha))
                .toList();
        // En cambios masivos, adquiere primero todos los campos y después los árbitros en un orden fijo.
        partidosATrasladar.stream().map(Partido::getCampoId).distinct().sorted().forEach(campoRepository::bloquear);
        partidosATrasladar.stream().map(p -> arbitroAsignado(p.getId())).filter(Objects::nonNull)
                .distinct().sorted().forEach(usuarioRepository::bloquear);
        for (var partido : partidos) {
            if (partido.getInicioPrevisto() == null) {
                partido.setFechaPrevista(fecha);
                continue;
            }

            var inicioActual = partido.getInicioPrevisto().atZone(zona);
            if (inicioActual.toLocalDate().equals(fecha)) {
                partido.setFechaPrevista(fecha);
                continue;
            }

            var nuevoInicio = fecha.atTime(inicioActual.toLocalTime());
            if (zona.getRules().getValidOffsets(nuevoInicio).isEmpty()) {
                throw new IllegalArgumentException("La hora de uno de los partidos no existe en la nueva fecha.");
            }
            programar(partido.getId(), partido.getCampoId(), nuevoInicio.atZone(zona).toInstant());
        }
    }

    private Long arbitroAsignado(long partidoId) {
        return asignacionArbitralRepository.findById(partidoId).map(AsignacionArbitral::getArbitroId).orElse(null);
    }
}
