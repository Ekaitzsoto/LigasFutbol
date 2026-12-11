package es.ligasfutbol.security;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

import es.ligasfutbol.enums.Rol;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public final class UserDetails extends User {

    public static final String PERMISO_CREAR_TORNEO = "CREAR_TORNEO";

    private final long id;
    private final String nombre;

    public UserDetails(long id, String nombre, String correo, String claveHash, boolean activo,
            Collection<? extends GrantedAuthority> permisos) {
        super(correo, claveHash, activo, true, true, true, permisos);
        this.id = id;
        this.nombre = nombre;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRolesVisibles() {
        return Arrays.stream(Rol.values())
                .filter(rol -> getAuthorities().stream().anyMatch(permiso -> rol.autoridad().equals(permiso.getAuthority())))
                .map(Rol::getEtiqueta)
                .collect(Collectors.joining(" · "));
    }
}
