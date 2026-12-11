package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.DivisionTemporada;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class DivisionTemporadaRepositoryImpl extends JpaRepositoryDelegado<DivisionTemporada, Long> implements DivisionTemporadaRepository {

    @Override
    @NonNull
    protected Class<DivisionTemporada> tipoEntidad() {
        return DivisionTemporada.class;
    }

    @Override
    public List<DivisionTemporada> listarDeTemporada(long temporadaId) {
        return entityManager().createQuery(
                "select d from DivisionTemporada d where d.temporada.id = :id order by d.nivel", DivisionTemporada.class)
                .setParameter("id", temporadaId)
                .getResultList();
    }

    @Override
    public List<Integer> listarCupos(long temporadaId) {
        return entityManager().createQuery(
                "select d.cupo from DivisionTemporada d where d.temporada.id = :id",
                Integer.class).setParameter("id", temporadaId).getResultList();
    }
}
