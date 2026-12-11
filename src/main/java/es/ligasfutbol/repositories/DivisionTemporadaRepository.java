package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.DivisionTemporada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface DivisionTemporadaRepository extends JpaRepository<DivisionTemporada, Long> {

    List<Integer> listarCupos(long temporadaId);

    List<DivisionTemporada> listarDeTemporada(long temporadaId);
}
