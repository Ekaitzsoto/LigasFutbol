package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.BalanceEquipoFase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BalanceEquipoFaseRepository extends JpaRepository<BalanceEquipoFase, BalanceEquipoFase.Clave> {

    List<BalanceEquipoFase> listarDeFase(long faseId);
}
