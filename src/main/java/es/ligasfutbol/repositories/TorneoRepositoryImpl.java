package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Torneo;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class TorneoRepositoryImpl extends JpaRepositoryDelegado<Torneo, Long> implements TorneoRepository {

    @Override
    @NonNull
    protected Class<Torneo> tipoEntidad() {
        return Torneo.class;
    }

    @Override
    public void bloquear(long torneoId) {
        var torneo = entityManager().find(Torneo.class, torneoId, LockModeType.PESSIMISTIC_WRITE);
        if (torneo != null) {
            entityManager().refresh(torneo, LockModeType.PESSIMISTIC_WRITE);
        }
    }

    @Override
    public List<Torneo> findAllByOrderByNombreAscIdAsc() {
        return findAll(Sort.by("nombre", "id"));
    }
}
