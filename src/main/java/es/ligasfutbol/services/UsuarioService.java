package es.ligasfutbol.services;

import java.util.HashSet;
import java.util.Locale;

import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.repositories.UsuarioRepository;
import es.ligasfutbol.security.UserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) {
        var usuario = usuarioRepository.buscarPorCorreo(correo.strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario desconocido"));

        var permisos = new HashSet<SimpleGrantedAuthority>();
        if (usuario.isOrganizador()) {
            permisos.add(new SimpleGrantedAuthority(Rol.ORGANIZADOR.autoridad()));
            permisos.add(new SimpleGrantedAuthority(UserDetails.PERMISO_CREAR_TORNEO));
        }
        for (var asignacion : usuario.getRolesTorneo()) {
            permisos.add(new SimpleGrantedAuthority(asignacion.getId().getRol().autoridad()));
        }
        return new UserDetails(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getClaveHash(),
                usuario.isActivo(), permisos);
    }
}
