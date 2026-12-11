package es.ligasfutbol.repositories;

import java.time.Instant;
import java.util.List;

import es.ligasfutbol.entities.AsignacionArbitral;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class AsignacionArbitralRepositoryImpl extends JpaRepositoryDelegado<AsignacionArbitral, Long> implements AsignacionArbitralRepository {

    @Override
    public void eliminarDelTorneo(long torneoId, long arbitroId) {
        entityManager().createQuery("""
                delete from AsignacionArbitral a where a.torneoId = :torneoId and a.arbitroId = :arbitroId
                """)
                .setParameter("torneoId", torneoId)
                .setParameter("arbitroId", arbitroId)
                .executeUpdate();
    }

    @Override
    public boolean existeSolape(long partidoId, long arbitroId, Instant inicio, Instant fin) {
        return !entityManager().createQuery("""
                select p.id from AsignacionArbitral a, Partido p
                where a.partidoId = p.id and a.arbitroId = :arbitroId and p.id <> :partidoId
                    and p.inicioPrevisto < :fin and p.finReserva > :inicio
                """, Long.class)
                .setParameter("partidoId", partidoId)
                .setParameter("arbitroId", arbitroId)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin)
                .setMaxResults(1)
                .getResultList().isEmpty();
    }

    @Override
    @NonNull
    protected Class<AsignacionArbitral> tipoEntidad() {
        return AsignacionArbitral.class;
    }

    @Override
    public List<AsignacionArbitral> listarDeFase(long faseId) {
        return entityManager().createQuery(
                "select a from AsignacionArbitral a where a.partidoId in (select p.id from Partido p where p.faseId = :id)",
                AsignacionArbitral.class).setParameter("id", faseId).getResultList();
    }
}
