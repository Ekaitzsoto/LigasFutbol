package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Usuario;
import es.ligasfutbol.entities.UsuarioRolTorneo;
import es.ligasfutbol.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface UsuarioRolTorneoRepository extends JpaRepository<UsuarioRolTorneo, UsuarioRolTorneo.Clave> {

    List<Usuario> listarUsuarios(long torneoId, Rol rol, boolean soloActivos);
}
