package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.BalanceEquipoFase;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class BalanceEquipoFaseRepositoryImpl extends JpaRepositoryDelegado<BalanceEquipoFase, BalanceEquipoFase.Clave>
        implements BalanceEquipoFaseRepository {

    @Override
    @NonNull
    protected Class<BalanceEquipoFase> tipoEntidad() {
        return BalanceEquipoFase.class;
    }

    @Override
    public List<BalanceEquipoFase> listarDeFase(long faseId) {
        return entityManager().createQuery("select b from BalanceEquipoFase b where b.id.faseId = :faseId", BalanceEquipoFase.class)
                .setParameter("faseId", faseId)
                .getResultList();
    }
}
