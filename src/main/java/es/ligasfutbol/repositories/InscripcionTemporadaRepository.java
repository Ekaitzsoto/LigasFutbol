package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Equipo;
import es.ligasfutbol.entities.InscripcionTemporada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface InscripcionTemporadaRepository extends JpaRepository<InscripcionTemporada, InscripcionTemporada.Clave> {

    List<Equipo> listarEquipos(long temporadaId);
}
