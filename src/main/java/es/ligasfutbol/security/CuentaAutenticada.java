package es.ligasfutbol.security;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public final class CuentaAutenticada extends User {

    private static final Map<String, String> NOMBRES_ROL = Map.of(
            "ROLE_ORGANIZADOR", "Organizador",
            "ROLE_ARBITRO", "Árbitro",
            "ROLE_RESPONSABLE", "Responsable de equipo");

    private final long id;
    private final String nombre;

    public CuentaAutenticada(long id, String nombre, String correo, String claveHash, boolean activo,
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
        return getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(NOMBRES_ROL::get)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" · "));
    }
}
