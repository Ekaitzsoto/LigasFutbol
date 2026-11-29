package es.ligasfutbol.entities;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Campo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nombre;

    private String ubicacion;

    @ManyToMany
    @JoinTable(name = "campo_temporada",
            joinColumns = @JoinColumn(name = "campo_id"),
            inverseJoinColumns = @JoinColumn(name = "temporada_id"))
    private Set<Temporada> temporadas = new HashSet<>();

    protected Campo() {
    }
}
