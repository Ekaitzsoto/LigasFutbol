package es.ligasfutbol.repositories;

import es.ligasfutbol.entities.Equipo;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class EquipoRepositoryImpl extends JpaRepositoryDelegado<Equipo, Long>
        implements EquipoRepository {

    @Override
    @NonNull
    protected Class<Equipo> tipoEntidad() {
        return Equipo.class;
    }
}
