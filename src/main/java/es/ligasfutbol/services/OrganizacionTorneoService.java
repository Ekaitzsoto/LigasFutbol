package es.ligasfutbol.services;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import es.ligasfutbol.entities.Equipo;
import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.entities.InscripcionTemporada;
import es.ligasfutbol.entities.PlazaFase;
import es.ligasfutbol.entities.RepresentanteEquipo;
import es.ligasfutbol.entities.Temporada;
import es.ligasfutbol.entities.Torneo;
import es.ligasfutbol.entities.UnidadFase;
import es.ligasfutbol.entities.Usuario;
import es.ligasfutbol.entities.UsuarioRolTorneo;
import es.ligasfutbol.enums.EstadoFase;
import es.ligasfutbol.enums.EstadoTemporada;
import es.ligasfutbol.enums.EstadoTorneo;
import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.enums.TipoPlaza;
import es.ligasfutbol.forms.AltaUsuarioForm;
import es.ligasfutbol.repositories.AsignacionArbitralRepository;
import es.ligasfutbol.repositories.DivisionTemporadaRepository;
import es.ligasfutbol.repositories.EquipoRepository;
import es.ligasfutbol.repositories.FaseRepository;
import es.ligasfutbol.repositories.InscripcionTemporadaRepository;
import es.ligasfutbol.repositories.RepresentanteEquipoRepository;
import es.ligasfutbol.repositories.TemporadaRepository;
import es.ligasfutbol.repositories.TorneoRepository;
import es.ligasfutbol.repositories.UnidadFaseRepository;
import es.ligasfutbol.repositories.UsuarioRepository;
import es.ligasfutbol.repositories.UsuarioRolTorneoRepository;
import jakarta.validation.Validator;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizacionTorneoService {

    @Autowired
    private AccesoService accesoService;

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private TemporadaRepository temporadaRepository;

    @Autowired
    private FaseRepository faseRepository;

    @Autowired
    private EquipoRepository equipoRepository;

    @Autowired
    private InscripcionTemporadaRepository inscripcionTemporadaRepository;

    @Autowired
    private DivisionTemporadaRepository divisionTemporadaRepository;

    @Autowired
    private UnidadFaseRepository unidadFaseRepository;

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioRolTorneoRepository usuarioRolTorneoRepository;

    @Autowired
    private AsignacionArbitralRepository asignacionArbitralRepository;

    @Autowired
    private RepresentanteEquipoRepository representanteEquipoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Validator validator;

    @Transactional(readOnly = true)
    public Panel consultar(long usuarioId, long torneoId) {
        var acceso = accesoService.accesoTorneo(usuarioId, torneoId, Rol.ORGANIZADOR);
        var estado = torneoRepository.getReferenceById(torneoId).getEstado();
        var arbitros = usuarioRolTorneoRepository.listarUsuarios(torneoId, Rol.ARBITRO, false).stream()
                .map(usuario -> new Arbitro(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.isActivo()))
                .toList();
        var fase = faseRepository.buscarParaOrganizacion(torneoId).orElse(null);
        var temporada = fase == null ? temporadaRepository.buscarPrimeraDeTorneo(torneoId).orElse(null)
                : fase.getTemporada();
        if (temporada == null) {
            return new Panel(acceso, estado, null, null, null, 0, 0, List.of(), List.of(), arbitros,
                    false, false, false, false);
        }

        var equipos = inscripcionTemporadaRepository.listarEquipos(temporada.getId());
        var grupos = fase == null ? List.<Grupo>of() : unidadFaseRepository.listarDeFase(fase.getId()).stream()
                .map(unidad -> new Grupo(unidad.getNombreCompeticion(), unidad.getPlazas().entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .map(Map.Entry::getValue)
                        .map(plaza -> plaza.getTipo() == TipoPlaza.DESCANSO ? "Descanso" : plaza.getEquipo().getNombre())
                        .toList()))
                .toList();
        var cupos = divisionTemporadaRepository.listarCupos(temporada.getId());
        long cupo = cupos.stream().mapToLong(Integer::longValue).sum();
        boolean preparando = enPreparacion(temporada, fase);
        boolean inscripcionEditable = preparando && estado.isInscripcionEditable();

        var equiposInscritos = equipos.stream()
                .map(equipo -> new EquipoInscrito(equipo.getId(), equipo.getNombre()))
                .toList();
        return new Panel(acceso, estado, temporada.getNombre(), fase == null ? null : fase.getNumero(),
                fase == null ? null : fase.getEstado(), cupo, cupos.size(), equiposInscritos,
                grupos, arbitros, inscripcionEditable && equipos.size() < cupo, inscripcionEditable,
                inscripcionEditable && puedeCerrarInscripciones(equipos.size(), cupos),
                preparando && estado == EstadoTorneo.CONFIGURANDO_GRUPOS);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void anadirEquipo(long usuarioId, long torneoId, String nombre, AltaUsuarioForm responsable) {
        var fase = faseConInscripcionesEditables(usuarioId, torneoId);
        var temporada = fase.getTemporada();
        var inscritos = inscripcionTemporadaRepository.listarEquipos(temporada.getId());
        String nombreLimpio = nombre.strip();
        if (nombreLimpio.isEmpty() || nombreLimpio.length() > 120) {
            throw new CambioNoPermitido("Introduce un nombre de equipo de entre 1 y 120 caracteres.");
        }
        long cupo = divisionTemporadaRepository.listarCupos(temporada.getId()).stream().mapToLong(Integer::longValue).sum();
        if (inscritos.size() >= cupo) {
            throw new CambioNoPermitido("Ya se han cubierto todas las plazas de la temporada.");
        }
        if (inscritos.stream().anyMatch(equipo -> equipo.getNombre().equalsIgnoreCase(nombreLimpio))) {
            throw new CambioNoPermitido("Ya hay un equipo inscrito con ese nombre.");
        }

        var usuario = crearCuenta(temporada.getTorneo(), responsable, Rol.RESPONSABLE);

        var equipo = new Equipo();
        equipo.setNombre(nombreLimpio);
        equipo.setTorneo(temporada.getTorneo());
        equipoRepository.save(equipo);

        var clave = new InscripcionTemporada.Clave();
        clave.setTemporadaId(temporada.getId());
        clave.setEquipoId(equipo.getId());
        var inscripcion = new InscripcionTemporada();
        inscripcion.setId(clave);
        inscripcion.setTemporada(temporada);
        inscripcion.setEquipo(equipo);
        inscripcion.setTorneoId(torneoId);
        inscripcionTemporadaRepository.save(inscripcion);

        var representacion = new RepresentanteEquipo();
        representacion.setEquipo(equipo);
        representacion.setUsuario(usuario);
        representanteEquipoRepository.save(representacion);
        temporada.getTorneo().setEstado(EstadoTorneo.INSCRIPCIONES_ABIERTAS);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void anadirArbitro(long usuarioId, long torneoId, AltaUsuarioForm formulario) {
        accesoService.accesoTorneo(usuarioId, torneoId, Rol.ORGANIZADOR);
        torneoRepository.bloquear(torneoId);
        var torneo = torneoRepository.getReferenceById(torneoId);
        String correo = formulario.correo().strip().toLowerCase(Locale.ROOT);
        var existente = usuarioRepository.buscarPorCorreo(correo).orElse(null);
        if (existente == null) {
            if (formulario.nombre().isBlank() && formulario.clave().isEmpty() && formulario.confirmarClave().isEmpty()) {
                throw new CambioNoPermitido("Si el árbitro aún no tiene cuenta, completa el formulario «Crear cuenta de árbitro».");
            }
            crearCuenta(torneo, formulario, Rol.ARBITRO);
            return;
        }
        if (!existente.isActivo()) {
            throw new CambioNoPermitido("La cuenta de ese correo está inactiva.");
        }
        var rol = new UsuarioRolTorneo(torneo, existente, Rol.ARBITRO);
        if (!usuarioRolTorneoRepository.existsById(rol.getId())) {
            usuarioRolTorneoRepository.save(rol);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void quitarArbitro(long usuarioId, long torneoId, long arbitroId) {
        accesoService.accesoTorneo(usuarioId, torneoId, Rol.ORGANIZADOR);
        torneoRepository.bloquear(torneoId);
        var clave = new UsuarioRolTorneo.Clave();
        clave.setTorneoId(torneoId);
        clave.setUsuarioId(arbitroId);
        clave.setRol(Rol.ARBITRO);
        if (!usuarioRolTorneoRepository.existsById(clave)) {
            throw new CambioNoPermitido("El árbitro no está vinculado a este torneo.");
        }

        usuarioRepository.bloquear(arbitroId);
        asignacionArbitralRepository.eliminarDelTorneo(torneoId, arbitroId);
        usuarioRolTorneoRepository.deleteById(clave);
    }

    private Usuario crearCuenta(Torneo torneo, AltaUsuarioForm formulario, Rol rol) {
        var datos = new AltaUsuarioForm(formulario.nombre().strip(),
                formulario.correo().strip().toLowerCase(Locale.ROOT), formulario.clave(), formulario.confirmarClave());
        if (!validator.validate(datos).isEmpty() || datos.clave().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new CambioNoPermitido("Introduce un nombre, un correo válido y una contraseña de hasta 72 bytes.");
        }
        if (!datos.clave().equals(datos.confirmarClave())) {
            throw new CambioNoPermitido("Las contraseñas deben coincidir.");
        }
        if (usuarioRepository.buscarPorCorreo(datos.correo()).isPresent()) {
            throw new CambioNoPermitido("Ya existe una cuenta con ese correo.");
        }

        var usuario = new Usuario();
        usuario.setNombre(datos.nombre());
        usuario.setCorreo(datos.correo());
        usuario.setClaveHash(passwordEncoder.encode(datos.clave()));
        try {
            usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException error) {
            throw new CambioNoPermitido("No se pudo crear la cuenta. Comprueba que el correo no esté en uso.", error);
        }
        usuarioRolTorneoRepository.save(new UsuarioRolTorneo(torneo, usuario, rol));
        return usuario;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void eliminarEquipo(long usuarioId, long torneoId, long equipoId) {
        var fase = faseConInscripcionesEditables(usuarioId, torneoId);
        var clave = new InscripcionTemporada.Clave();
        clave.setTemporadaId(fase.getTemporada().getId());
        clave.setEquipoId(equipoId);
        var inscripcion = inscripcionTemporadaRepository.findById(clave)
                .orElseThrow(() -> new CambioNoPermitido("El equipo no está inscrito en esta temporada."));

        try {
            equipoService.eliminarPlantillaDeInscripcion(fase, equipoId);
            representanteEquipoRepository.findById(equipoId)
                    .ifPresent(this::eliminarRepresentacion);
            inscripcionTemporadaRepository.delete(inscripcion);
            equipoRepository.delete(inscripcion.getEquipo());
            equipoRepository.flush();
        } catch (DataIntegrityViolationException error) {
            throw new CambioNoPermitido("El equipo tiene otros registros asociados y no se puede eliminar.", error);
        }
    }

    private void eliminarRepresentacion(RepresentanteEquipo representacion) {
        var usuario = representacion.getUsuario();
        var torneo = representacion.getEquipo().getTorneo();
        var otrosEquipos = usuario.getRepresentaciones().stream()
                .filter(otra -> !otra.getEquipoId().equals(representacion.getEquipoId()))
                .toList();
        var claveRol = new UsuarioRolTorneo(torneo, usuario, Rol.RESPONSABLE).getId();
        boolean tieneOtrosRoles = usuario.getRolesTorneo().stream()
                .anyMatch(asignacion -> !asignacion.getId().equals(claveRol));

        representanteEquipoRepository.delete(representacion);
        if (otrosEquipos.stream().noneMatch(otra -> otra.getEquipo().getTorneo().getId().equals(torneo.getId()))) {
            usuarioRolTorneoRepository.deleteById(claveRol);
        }
        if (otrosEquipos.isEmpty() && !tieneOtrosRoles && !usuario.isOrganizador()) {
            usuarioRepository.delete(usuario);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cerrarInscripciones(long usuarioId, long torneoId) {
        var fase = faseConInscripcionesEditables(usuarioId, torneoId);
        long temporadaId = fase.getTemporada().getId();
        var cupos = divisionTemporadaRepository.listarCupos(temporadaId);
        int inscritos = inscripcionTemporadaRepository.listarEquipos(temporadaId).size();
        if (!puedeCerrarInscripciones(inscritos, cupos)) {
            throw new CambioNoPermitido("Se necesitan al menos dos equipos y un grupo con capacidad para enfrentarlos.");
        }
        fase.getTemporada().getTorneo().setEstado(EstadoTorneo.CONFIGURANDO_GRUPOS);
    }

    private boolean puedeCerrarInscripciones(int inscritos, List<Integer> cupos) {
        return inscritos >= 2 && cupos.stream().anyMatch(cupo -> cupo >= 2);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void generarGrupos(long usuarioId, long torneoId) {
        var fase = faseEnPreparacion(usuarioId, torneoId);
        var torneo = fase.getTemporada().getTorneo();
        if (torneo.getEstado() != EstadoTorneo.CONFIGURANDO_GRUPOS) {
            throw new CambioNoPermitido("Los grupos se generan después de cerrar las inscripciones y una sola vez.");
        }
        long temporadaId = fase.getTemporada().getId();
        var equipos = new ArrayList<>(inscripcionTemporadaRepository.listarEquipos(temporadaId));
        var cupos = divisionTemporadaRepository.listarCupos(temporadaId);
        int numeroGrupos = cupos.size();
        long cupo = cupos.stream().mapToLong(Integer::longValue).sum();
        Collections.shuffle(equipos);

        var equiposPorGrupo = new ArrayList<List<Equipo>>(numeroGrupos);
        for (int grupo = 0; grupo < numeroGrupos; grupo++) {
            equiposPorGrupo.add(new ArrayList<>());
        }
        for (int indice = 0; indice < equipos.size(); indice++) {
            equiposPorGrupo.get(indice % numeroGrupos).add(equipos.get(indice));
        }
        if (equipos.size() <= numeroGrupos) {
            // Si sobran grupos, coloca una pareja en el primer grupo para que exista al menos un cruce.
            equiposPorGrupo.getFirst().add(equiposPorGrupo.get(1).removeFirst());
        }

        for (int grupo = 0; grupo < numeroGrupos; grupo++) {
            var unidad = new UnidadFase();
            unidad.setFase(fase);
            unidad.setTemporadaId(temporadaId);
            unidad.setGrupo(nombreGrupo(grupo));
            var inscritos = equiposPorGrupo.get(grupo);
            int plazas = (int) (cupo / numeroGrupos + (grupo < cupo % numeroGrupos ? 1 : 0));
            for (int posicion = 0; posicion < plazas; posicion++) {
                var equipo = posicion < inscritos.size() ? inscritos.get(posicion) : null;
                var plaza = new PlazaFase();
                plaza.setFaseId(fase.getId());
                plaza.setTemporadaId(temporadaId);
                plaza.setEquipo(equipo);
                plaza.setTipo(equipo == null ? TipoPlaza.DESCANSO : TipoPlaza.EQUIPO);
                unidad.getPlazas().put(posicion + 1, plaza);
            }
            unidadFaseRepository.save(unidad);
        }
        torneo.setEstado(EstadoTorneo.CONFIGURANDO_CALENDARIO);
    }

    private String nombreGrupo(int indice) {
        var nombre = new StringBuilder();
        for (int numero = indice + 1; numero > 0; numero = (numero - 1) / 26) {
            nombre.append((char) ('A' + (numero - 1) % 26));
        }
        return nombre.reverse().toString();
    }

    private Fase faseConInscripcionesEditables(long usuarioId, long torneoId) {
        var fase = faseEnPreparacion(usuarioId, torneoId);
        if (!fase.getTemporada().getTorneo().getEstado().isInscripcionEditable()) {
            throw new CambioNoPermitido("Las inscripciones ya están cerradas.");
        }
        return fase;
    }

    private Fase faseEnPreparacion(long usuarioId, long torneoId) {
        accesoService.accesoTorneo(usuarioId, torneoId, Rol.ORGANIZADOR);
        torneoRepository.bloquear(torneoId);

        var temporada = temporadaRepository.buscarPrimeraDeTorneo(torneoId)
                .orElseThrow(() -> new CambioNoPermitido("El torneo todavía no tiene una primera temporada."));
        var fase = faseRepository.buscarPrimeraDeTemporada(temporada.getId()).orElse(null);
        if (!enPreparacion(temporada, fase)) {
            throw new CambioNoPermitido("La primera fase ya no está en preparación.");
        }
        return fase;
    }

    private boolean enPreparacion(Temporada temporada, Fase fase) {
        return fase != null && fase.getEstado() == EstadoFase.EN_PREPARACION
                && temporada.getEstado() == EstadoTemporada.EN_PREPARACION;
    }

    @Value
    public static class Panel {
        AccesoService.Acceso acceso;
        EstadoTorneo estado;
        String temporada;
        Integer numeroFase;
        EstadoFase estadoFase;
        long cupo;
        int numeroGrupos;
        List<EquipoInscrito> equipos;
        List<Grupo> grupos;
        List<Arbitro> arbitros;
        boolean admiteEquipos;
        boolean admiteEliminarEquipos;
        boolean admiteCierreInscripciones;
        boolean admiteSorteo;
    }

    @Value
    public static class EquipoInscrito {
        long id;
        String nombre;
    }

    @Value
    public static class Arbitro {
        long id;
        String nombre;
        String correo;
        boolean activo;
    }

    @Value
    public static class Grupo {
        String nombre;
        List<String> equipos;
    }

    public static class CambioNoPermitido extends RuntimeException {
        public CambioNoPermitido(String mensaje) {
            super(mensaje);
        }

        public CambioNoPermitido(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }
}
