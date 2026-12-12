package es.ligasfutbol.repositories;

import es.ligasfutbol.entities.Jugador;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class JugadorRepositoryImpl extends JpaRepositoryDelegado<Jugador, Long>
        implements JugadorRepository {

    @Override
    @NonNull
    protected Class<Jugador> tipoEntidad() {
        return Jugador.class;
    }
}
