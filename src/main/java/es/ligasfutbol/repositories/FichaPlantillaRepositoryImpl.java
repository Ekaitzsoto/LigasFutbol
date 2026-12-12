package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.FichaPlantilla;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class FichaPlantillaRepositoryImpl extends JpaRepositoryDelegado<FichaPlantilla, FichaPlantilla.Clave>
        implements FichaPlantillaRepository {

    @Override
    @NonNull
    protected Class<FichaPlantilla> tipoEntidad() {
        return FichaPlantilla.class;
    }

    @Override
    public List<FichaPlantilla> listar(long faseId, long equipoId) {
        return entityManager().createQuery("""
                select f from FichaPlantilla f join fetch f.jugador
                where f.id.faseId = :faseId and f.equipoId = :equipoId
                order by f.dorsal
                """, FichaPlantilla.class)
                .setParameter("faseId", faseId)
                .setParameter("equipoId", equipoId)
                .getResultList();
    }
}
