package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.FichaPlantilla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface FichaPlantillaRepository extends JpaRepository<FichaPlantilla, FichaPlantilla.Clave> {
    List<FichaPlantilla> listar(long faseId, long equipoId);
}
