package es.ligasfutbol.services;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import es.ligasfutbol.repositories.CampoRepository;
import es.ligasfutbol.repositories.PartidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartidoService {

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private PartidoRepository partidoRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void programar(long partidoId, long campoId, Instant inicioPrevisto) {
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

        partido.actualizarProgramacion(campoId, inicio, fin);
        partidoRepository.flush();
    }
}
