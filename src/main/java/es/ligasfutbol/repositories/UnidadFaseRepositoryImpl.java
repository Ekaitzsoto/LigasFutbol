package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.UnidadFase;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class UnidadFaseRepositoryImpl extends JpaRepositoryDelegado<UnidadFase, Long>
        implements UnidadFaseRepository {

    @Override
    @NonNull
    protected Class<UnidadFase> tipoEntidad() {
        return UnidadFase.class;
    }

    @Override
    public List<UnidadFase> listarDeFase(long faseId) {
        return entityManager().createQuery("""
                select u from UnidadFase u left join fetch u.division d
                where u.fase.id = :faseId
                order by d.nivel, length(u.grupo), u.grupo
                """, UnidadFase.class)
                .setParameter("faseId", faseId)
                .getResultList();
    }

    @Override
    public List<UnidadFase> listarGrupos(long faseId) {
        return entityManager().createQuery(
                "select u from UnidadFase u where u.fase.id = :id and u.grupo is not null order by length(u.grupo), u.grupo",
                UnidadFase.class).setParameter("id", faseId).getResultList();
    }
}
