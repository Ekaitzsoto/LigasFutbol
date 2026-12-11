package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Campo;
import jakarta.persistence.LockModeType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class CampoRepositoryImpl extends JpaRepositoryDelegado<Campo, Long> implements CampoRepository {

    @Override
    @NonNull
    protected Class<Campo> tipoEntidad() {
        return Campo.class;
    }

    @Override
    public boolean bloquear(long campoId) {
        return entityManager().find(Campo.class, campoId, LockModeType.PESSIMISTIC_WRITE) != null;
    }

    @Override
    public boolean estaHabilitado(long temporadaId, long campoId) {
        var criterios = entityManager().getCriteriaBuilder();
        var consulta = criterios.createQuery(Long.class);
        var campo = consulta.from(Campo.class);
        var temporada = campo.join("temporadas");

        consulta.select(campo.get("id")).where(
                criterios.equal(campo.get("id"), campoId),
                criterios.equal(temporada.get("id"), temporadaId)
        );

        return !entityManager().createQuery(consulta)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .isEmpty();
    }

    @Override
    public List<Campo> listarDeTemporada(long temporadaId) {
        return entityManager().createQuery(
                "select c from Campo c join c.temporadas t where t.id = :id order by c.nombre, c.id",
                Campo.class).setParameter("id", temporadaId).getResultList();
    }
}
