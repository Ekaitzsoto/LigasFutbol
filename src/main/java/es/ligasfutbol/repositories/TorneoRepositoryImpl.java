package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Torneo;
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
    public List<Torneo> findAllByOrderByNombreAscIdAsc() {
        return findAll(Sort.by("nombre", "id"));
    }
}
