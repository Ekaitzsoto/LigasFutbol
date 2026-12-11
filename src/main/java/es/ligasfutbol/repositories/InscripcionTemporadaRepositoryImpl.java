package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Equipo;
import es.ligasfutbol.entities.InscripcionTemporada;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class InscripcionTemporadaRepositoryImpl extends JpaRepositoryDelegado<InscripcionTemporada, InscripcionTemporada.Clave>
        implements InscripcionTemporadaRepository {

    @Override
    @NonNull
    protected Class<InscripcionTemporada> tipoEntidad() {
        return InscripcionTemporada.class;
    }

    @Override
    public List<Equipo> listarEquipos(long temporadaId) {
        return entityManager().createQuery(
                "select e from InscripcionTemporada i join i.equipo e where i.temporada.id = :id order by e.nombre, e.id",
                Equipo.class).setParameter("id", temporadaId).getResultList();
    }
}
