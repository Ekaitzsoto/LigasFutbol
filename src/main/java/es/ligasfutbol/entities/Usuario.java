package es.ligasfutbol.entities;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 254)
    private String correo;

    @Column(nullable = false, length = 255)
    private String claveHash;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false)
    private boolean organizador;

    @OneToMany(mappedBy = "usuario")
    private Set<UsuarioRolTorneo> rolesTorneo = new HashSet<>();

    @OneToMany(mappedBy = "usuario")
    private Set<RepresentanteEquipo> representaciones = new HashSet<>();

    public Usuario() {
    }
}
