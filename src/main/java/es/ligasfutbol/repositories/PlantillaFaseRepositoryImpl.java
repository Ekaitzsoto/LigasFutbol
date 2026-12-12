package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.PlantillaFase;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class PlantillaFaseRepositoryImpl extends JpaRepositoryDelegado<PlantillaFase, PlantillaFase.Clave>
        implements PlantillaFaseRepository {

    @Override
    @NonNull
    protected Class<PlantillaFase> tipoEntidad() {
        return PlantillaFase.class;
    }

    @Override
    public Optional<PlantillaFase> buscarAnterior(long torneoId, long equipoId, int temporada, int fase) {
        return entityManager().createQuery("""
                select p from PlantillaFase p join Fase f on f.id = p.id.faseId join f.temporada t
                where t.torneo.id = :torneoId and p.id.equipoId = :equipoId
                    and (t.numero < :temporada or (t.numero = :temporada and f.numero < :fase))
                order by t.numero desc, f.numero desc
                """, PlantillaFase.class)
                .setParameter("torneoId", torneoId)
                .setParameter("equipoId", equipoId)
                .setParameter("temporada", temporada)
                .setParameter("fase", fase)
                .setMaxResults(1)
                .getResultList().stream().findFirst();
    }
}
