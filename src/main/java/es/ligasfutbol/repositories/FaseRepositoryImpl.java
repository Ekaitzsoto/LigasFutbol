package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.enums.EstadoFase;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class FaseRepositoryImpl extends JpaRepositoryDelegado<Fase, Long> implements FaseRepository {

    @Override
    @NonNull
    protected Class<Fase> tipoEntidad() {
        return Fase.class;
    }

    @Override
    public Optional<Fase> buscarParaDetalle(long torneoId) {
        return entityManager().createQuery("""
                select f from Fase f join fetch f.temporada t
                where t.torneo.id = :torneoId
                order by case when f.estado = :abierta then 0 when f.estado = :cerrada then 1 else 2 end,
                    t.numero desc, f.numero desc
                """, Fase.class)
                .setParameter("torneoId", torneoId)
                .setParameter("abierta", EstadoFase.ABIERTA)
                .setParameter("cerrada", EstadoFase.CERRADA)
                .setMaxResults(1)
                .getResultList().stream().findFirst();
    }

    @Override
    public Optional<Fase> buscarPrimeraDeTemporada(long temporadaId) {
        return entityManager().createQuery(
                "select f from Fase f where f.temporada.id = :id and f.numero = 1",
                Fase.class).setParameter("id", temporadaId).getResultStream().findFirst();
    }
}
