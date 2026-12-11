package es.ligasfutbol.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import es.ligasfutbol.entities.Usuario;
import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.repositories.UsuarioRepository;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccesoService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Acceso> listarAccesos(long usuarioId) {
        var usuario = cuentaActiva(usuarioId);
        var accesos = new ArrayList<Acceso>();
        for (var asignacion : usuario.getRolesTorneo()) {
            var torneo = asignacion.getTorneo();
            if (asignacion.getId().getRol() != Rol.RESPONSABLE) {
                accesos.add(Acceso.torneo(torneo.getId(), torneo.getNombre(), asignacion.getId().getRol()));
            }
        }
        for (var representacion : usuario.getRepresentaciones()) {
            var equipo = representacion.getEquipo();
            if (tieneRolResponsable(usuario, equipo.getTorneo().getId())) {
                accesos.add(Acceso.equipo(equipo.getId(), equipo.getNombre(), equipo.getTorneo().getNombre()));
            }
        }
        accesos.sort(Comparator.comparing(Acceso::getTitulo).thenComparing(Acceso::getRuta));
        return accesos;
    }

    public Acceso accesoTorneo(long usuarioId, long torneoId, Rol rol) {
        return cuentaActiva(usuarioId).getRolesTorneo().stream()
                .filter(asignacion -> asignacion.getId().getTorneoId() == torneoId && asignacion.getId().getRol() == rol)
                .findFirst()
                .map(asignacion -> Acceso.torneo(torneoId, asignacion.getTorneo().getNombre(), rol))
                .orElseThrow(() -> new AccessDeniedException("No tienes acceso a este torneo"));
    }

    public Acceso accesoEquipo(long usuarioId, long equipoId) {
        var usuario = cuentaActiva(usuarioId);
        return usuario.getRepresentaciones().stream()
                .filter(representacion -> representacion.getEquipoId() == equipoId)
                .filter(representacion -> tieneRolResponsable(usuario, representacion.getEquipo().getTorneo().getId()))
                .findFirst()
                .map(representacion -> {
                    var equipo = representacion.getEquipo();
                    return Acceso.equipo(equipoId, equipo.getNombre(), equipo.getTorneo().getNombre());
                })
                .orElseThrow(() -> new AccessDeniedException("No tienes acceso a este equipo"));
    }

    private boolean tieneRolResponsable(Usuario usuario, long torneoId) {
        return usuario.getRolesTorneo().stream().anyMatch(asignacion ->
                asignacion.getId().getTorneoId() == torneoId && asignacion.getId().getRol() == Rol.RESPONSABLE);
    }

    private Usuario cuentaActiva(long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new AccessDeniedException("La cuenta no está activa"));
    }

    @Getter
    public static final class Acceso {

        private final String titulo;
        private final String ambito;
        private final String ruta;

        private Acceso(String titulo, String ambito, String ruta) {
            this.titulo = titulo;
            this.ambito = ambito;
            this.ruta = ruta;
        }

        private static Acceso torneo(long torneoId, String nombre, Rol rol) {
            return switch (rol) {
                case ORGANIZADOR -> new Acceso("Organización", nombre, "/organizacion/" + torneoId);
                case ARBITRO -> new Acceso("Arbitraje", nombre, "/arbitraje/" + torneoId);
                case RESPONSABLE -> throw new IllegalArgumentException("El acceso de responsable requiere un equipo");
            };
        }

        private static Acceso equipo(long equipoId, String nombre, String torneo) {
            return new Acceso("Gestión de equipo", nombre + " · " + torneo, "/equipos/" + equipoId);
        }
    }
}
