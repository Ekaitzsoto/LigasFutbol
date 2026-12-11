package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Usuario;
import es.ligasfutbol.entities.UsuarioRolTorneo;
import es.ligasfutbol.enums.Rol;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRolTorneoRepositoryImpl extends JpaRepositoryDelegado<UsuarioRolTorneo, UsuarioRolTorneo.Clave> implements UsuarioRolTorneoRepository {

    @Override
    @NonNull
    protected Class<UsuarioRolTorneo> tipoEntidad() {
        return UsuarioRolTorneo.class;
    }

    @Override
    public List<Usuario> listarUsuarios(long torneoId, Rol rol, boolean soloActivos) {
        return entityManager().createQuery("""
                select u from UsuarioRolTorneo asignacion join asignacion.usuario u
                where asignacion.id.torneoId = :torneoId and asignacion.id.rol = :rol and (:soloActivos = false or u.activo = true)
                order by u.nombre, u.id
                """, Usuario.class)
                .setParameter("torneoId", torneoId)
                .setParameter("rol", rol)
                .setParameter("soloActivos", soloActivos)
                .getResultList();
    }
}
