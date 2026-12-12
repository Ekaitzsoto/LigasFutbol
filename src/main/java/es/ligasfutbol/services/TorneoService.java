package es.ligasfutbol.services;

import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;

import es.ligasfutbol.entities.Campo;
import es.ligasfutbol.entities.DivisionTemporada;
import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.entities.IntercambioDivisiones;
import es.ligasfutbol.entities.Temporada;
import es.ligasfutbol.entities.Torneo;
import es.ligasfutbol.entities.UsuarioRolTorneo;
import es.ligasfutbol.enums.CriterioDesempate;
import es.ligasfutbol.enums.EstadoFase;
import es.ligasfutbol.enums.EstadoTemporada;
import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.forms.CrearTorneoForm;
import es.ligasfutbol.repositories.CampoRepository;
import es.ligasfutbol.repositories.DivisionTemporadaRepository;
import es.ligasfutbol.repositories.FaseRepository;
import es.ligasfutbol.repositories.TemporadaRepository;
import es.ligasfutbol.repositories.TorneoRepository;
import es.ligasfutbol.repositories.UsuarioRepository;
import es.ligasfutbol.repositories.UsuarioRolTorneoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;

@Service
public class TorneoService {

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private TemporadaRepository temporadaRepository;

    @Autowired
    private DivisionTemporadaRepository divisionTemporadaRepository;

    @Autowired
    private FaseRepository faseRepository;

    @Autowired
    private CampoRepository campoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioRolTorneoRepository usuarioRolTorneoRepository;

    @Transactional(readOnly = true)
    public List<Torneo> listarTorneos() {
        return torneoRepository.findAllByOrderByNombreAscIdAsc();
    }

    @Transactional
    public Torneo crear(long usuarioId, CrearTorneoForm formulario, Errors errores) {
        var usuario = usuarioRepository.findById(usuarioId)
                .filter(cuenta -> cuenta.isActivo() && cuenta.isOrganizador())
                .orElseThrow(() -> new AccessDeniedException("Solo la organización puede crear torneos"));

        validarConfiguracion(formulario, errores);
        if (errores.hasErrors()) {
            return null;
        }

        var torneo = new Torneo();
        torneo.setNombre(formulario.getNombre().strip());
        torneo.setZonaHoraria(formulario.getZonaHoraria());
        torneo.setFormato(formulario.getFormato());
        torneo.setMinutosReserva(formulario.getMinutosReserva());
        torneo.setMaximoFichas(formulario.getMaximoFichas());
        for (int indice = 0; indice < formulario.getDesempates().size(); indice++) {
            torneo.getDesempates().put(formulario.getDesempates().get(indice), indice + 1);
        }
        torneoRepository.save(torneo);

        var temporada = new Temporada(torneo, 1);
        temporada.setEstado(EstadoTemporada.EN_PREPARACION);
        temporada.setMinutosReserva(torneo.getMinutosReserva());
        temporada.setMaximoFichas(torneo.getMaximoFichas());
        temporada.getDesempates().putAll(torneo.getDesempates());
        temporadaRepository.save(temporada);

        guardarDivisiones(formulario, temporada);
        guardarCampos(formulario, temporada);

        var fase = new Fase();
        fase.setTemporada(temporada);
        fase.setNumero(1);
        fase.setEstado(EstadoFase.EN_PREPARACION);
        faseRepository.save(fase);

        usuarioRolTorneoRepository.save(new UsuarioRolTorneo(torneo, usuario, Rol.ORGANIZADOR));
        return torneo;
    }

    private void validarConfiguracion(CrearTorneoForm formulario, Errors errores) {
        if (!ZoneId.getAvailableZoneIds().contains(formulario.getZonaHoraria())) {
            errores.rejectValue("zonaHoraria", "torneo.zona", "Selecciona una zona horaria válida.");
        }
        if (new HashSet<>(formulario.getDesempates()).size() != CriterioDesempate.values().length) {
            errores.rejectValue("desempates", "torneo.desempates", "Selecciona cada criterio una sola vez.");
        }
        var divisiones = formulario.getDivisiones();
        if (divisiones.size() > 1) {
            int ultima = divisiones.size() - 1;
            int maximo = Math.min(divisiones.getFirst().getCupo(), divisiones.getLast().getCupo());
            for (int indice = 1; indice < ultima; indice++) {
                maximo = Math.min(maximo, divisiones.get(indice).getCupo() / 2);
            }
            if (formulario.getPlazasIntercambio() > maximo) {
                String mensaje = maximo == 0
                        ? "Cada división intermedia necesita un cupo de al menos dos equipos."
                        : "Puedes indicar como máximo " + maximo + " plazas de ascenso y descenso por cruce entre divisiones.";
                errores.rejectValue("plazasIntercambio", "torneo.plazas", mensaje);
            }
        }
    }

    private void guardarDivisiones(CrearTorneoForm formulario, Temporada temporada) {
        for (int indice = 0; indice < formulario.getDivisiones().size(); indice++) {
            var datos = formulario.getDivisiones().get(indice);
            var division = new DivisionTemporada();
            division.setTemporada(temporada);
            division.setNivel(indice + 1);
            division.setNombre(datos.getNombre().strip());
            division.setCupo(datos.getCupo());
            divisionTemporadaRepository.save(division);
        }
        for (int nivel = 1; nivel < formulario.getDivisiones().size(); nivel++) {
            temporada.getIntercambios().put(nivel, new IntercambioDivisiones(nivel + 1, formulario.getPlazasIntercambio()));
        }
    }

    private void guardarCampos(CrearTorneoForm formulario, Temporada temporada) {
        for (var datos : formulario.getCampos()) {
            var campo = new Campo();
            campo.setNombre(datos.getNombre().strip());
            campo.setUbicacion(datos.getUbicacion() == null || datos.getUbicacion().isBlank() ? null : datos.getUbicacion().strip());
            campo.getTemporadas().add(temporada);
            campoRepository.save(campo);
        }
    }
}
