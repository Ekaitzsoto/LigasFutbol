package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Jornada;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class JornadaRepositoryImpl extends JpaRepositoryDelegado<Jornada, Long> implements JornadaRepository {

    @Override
    @NonNull
    protected Class<Jornada> tipoEntidad() {
        return Jornada.class;
    }

    @Override
    public List<Jornada> listarDeFase(long faseId) {
        return entityManager().createQuery(
                "select j from Jornada j where j.faseId = :id order by j.numero",
                Jornada.class).setParameter("id", faseId).getResultList();
    }
}
