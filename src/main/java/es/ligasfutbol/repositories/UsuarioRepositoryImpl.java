package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepositoryImpl extends JpaRepositoryDelegado<Usuario, Long> implements UsuarioRepository {

    @Override
    @NonNull
    protected Class<Usuario> tipoEntidad() {
        return Usuario.class;
    }

    @Override
    public void bloquear(long usuarioId) {
        entityManager().find(Usuario.class, usuarioId, LockModeType.PESSIMISTIC_WRITE);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        var criterios = entityManager().getCriteriaBuilder();
        var consulta = criterios.createQuery(Usuario.class);
        var usuario = consulta.from(Usuario.class);
        consulta.where(criterios.equal(usuario.get("correo"), correo));
        return entityManager().createQuery(consulta).getResultList().stream().findFirst();
    }
}
