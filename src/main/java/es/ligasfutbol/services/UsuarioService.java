package es.ligasfutbol.services;

import java.util.HashSet;
import java.util.Locale;

import es.ligasfutbol.repositories.UsuarioRepository;
import es.ligasfutbol.security.CuentaAutenticada;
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
    public CuentaAutenticada loadUserByUsername(String correo) {
        var usuario = usuarioRepository.buscarPorCorreo(correo.strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario desconocido"));

        var permisos = new HashSet<SimpleGrantedAuthority>();
        for (var asignacion : usuario.getRolesTorneo()) {
            permisos.add(new SimpleGrantedAuthority("ROLE_" + asignacion.getId().getRol().name()));
        }
        if (!usuario.getRepresentaciones().isEmpty()) {
            permisos.add(new SimpleGrantedAuthority("ROLE_RESPONSABLE"));
        }
        return new CuentaAutenticada(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getClaveHash(),
                usuario.isActivo(), permisos);
    }
}
