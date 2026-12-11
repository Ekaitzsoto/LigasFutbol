package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> buscarPorCorreo(String correo);

    void bloquear(long usuarioId);
}
