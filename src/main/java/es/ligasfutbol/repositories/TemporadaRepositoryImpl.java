package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.Temporada;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class TemporadaRepositoryImpl extends JpaRepositoryDelegado<Temporada, Long> implements TemporadaRepository {

    @Override
    @NonNull
    protected Class<Temporada> tipoEntidad() {
        return Temporada.class;
    }

    @Override
    public Optional<Temporada> buscarPrimeraDeTorneo(long torneoId) {
        return entityManager().createQuery(
                "select t from Temporada t where t.torneo.id = :id and t.numero = 1",
                Temporada.class).setParameter("id", torneoId).getResultStream().findFirst();
    }
}
