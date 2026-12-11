package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Acta;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class ActaRepositoryImpl extends JpaRepositoryDelegado<Acta, Long>
        implements ActaRepository {

    @Override
    @NonNull
    protected Class<Acta> tipoEntidad() {
        return Acta.class;
    }

    @Override
    public List<Acta> listarDeFase(long faseId) {
        return entityManager().createQuery("select a from Acta a where a.faseId = :faseId", Acta.class)
                .setParameter("faseId", faseId)
                .getResultList();
    }
}
