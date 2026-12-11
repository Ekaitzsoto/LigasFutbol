package es.ligasfutbol.repositories;

import es.ligasfutbol.entities.RepresentanteEquipo;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class RepresentanteEquipoRepositoryImpl extends JpaRepositoryDelegado<RepresentanteEquipo, Long>
        implements RepresentanteEquipoRepository {

    @Override
    @NonNull
    protected Class<RepresentanteEquipo> tipoEntidad() {
        return RepresentanteEquipo.class;
    }
}
