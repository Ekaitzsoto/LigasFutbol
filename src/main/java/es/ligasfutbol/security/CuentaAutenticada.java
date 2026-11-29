package es.ligasfutbol.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public final class CuentaAutenticada extends User {

    private final long id;

    public CuentaAutenticada(long id, String correo, String claveHash, boolean activo,
            Collection<? extends GrantedAuthority> permisos) {
        super(correo, claveHash, activo, true, true, true, permisos);
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
