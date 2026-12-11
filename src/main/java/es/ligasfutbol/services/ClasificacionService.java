package es.ligasfutbol.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import es.ligasfutbol.entities.Acta;
import es.ligasfutbol.entities.BalanceEquipoFase;
import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.entities.UnidadFase;
import es.ligasfutbol.enums.CriterioDesempate;
import es.ligasfutbol.repositories.BalanceEquipoFaseRepository;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClasificacionService {

    @Autowired
    private BalanceEquipoFaseRepository balanceEquipoFaseRepository;

    @Transactional(readOnly = true)
    public Map<Long, Tabla> consultar(Fase fase, List<UnidadFase> unidades, Map<Long, String> nombres, List<Acta> actas) {
        var balances = balanceEquipoFaseRepository.listarDeFase(fase.getId()).stream()
                .collect(Collectors.groupingBy(BalanceEquipoFase::getUnidadId));
        var prioridades = fase.getTemporada().getDesempates();
        if (prioridades.isEmpty()) {
            prioridades = fase.getTemporada().getTorneo().getDesempates();
        }
        var criterios = prioridades.isEmpty()
                ? List.of(CriterioDesempate.values())
                : prioridades.entrySet().stream().sorted(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey).toList();

        var tablas = new LinkedHashMap<Long, Tabla>();
        for (var unidad : unidades) {
            var equipos = balances.getOrDefault(unidad.getId(), List.of());
            if (!equipos.isEmpty()) {
                var ordenados = ordenar(equipos, criterios, nombres, actas);
                var filas = new ArrayList<Fila>();
                for (int i = 0; i < ordenados.size(); i++) {
                    var balance = ordenados.get(i);
                    filas.add(new Fila(i + 1, nombres.get(balance.getId().getEquipoId()), balance));
                }
                String titulo = unidad.getDivision() == null ? "Grupo " + unidad.getGrupo() : unidad.getDivision().getNombre();
                tablas.put(unidad.getId(), new Tabla(titulo, filas));
            }
        }
        return tablas;
    }

    private List<BalanceEquipoFase> ordenar(List<BalanceEquipoFase> equipos, List<CriterioDesempate> criterios,
                                            Map<Long, String> nombres, List<Acta> actas) {
        if (equipos.stream().allMatch(equipo -> equipo.getPosicionCierre() != null)) {
            return equipos.stream().sorted(Comparator.comparing(BalanceEquipoFase::getPosicionCierre)).toList();
        }

        var empates = agrupar(equipos, BalanceEquipoFase::getPuntos, Comparator.reverseOrder());
        for (var criterio : criterios) {
            empates = empates.stream()
                    .flatMap(bloque -> bloque.size() == 1 ? Stream.of(bloque)
                            : desempatar(bloque, criterio, actas).stream())
                    .toList();
        }
        Comparator<BalanceEquipoFase> alfabetico = Comparator
                .comparing((BalanceEquipoFase balance) -> nombres.get(balance.getId().getEquipoId()),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(balance -> balance.getId().getEquipoId());
        return empates.stream().flatMap(bloque -> bloque.stream().sorted(alfabetico)).toList();
    }

    private List<List<BalanceEquipoFase>> desempatar(List<BalanceEquipoFase> bloque, CriterioDesempate criterio,
                                                    List<Acta> actas) {
        return switch (criterio) {
            case ENFRENTAMIENTO_DIRECTO -> {
                var puntos = puntosEnfrentamientoDirecto(bloque, actas);
                yield agrupar(bloque, balance -> puntos.getOrDefault(balance.getId().getEquipoId(), 0L),
                        Comparator.reverseOrder());
            }
            case DIFERENCIA_GOLES -> agrupar(bloque, BalanceEquipoFase::getDiferenciaGoles, Comparator.reverseOrder());
            case GOLES_A_FAVOR -> agrupar(bloque, BalanceEquipoFase::getGolesFavor, Comparator.reverseOrder());
            case GOLES_EN_CONTRA -> agrupar(bloque, BalanceEquipoFase::getGolesContra, Comparator.naturalOrder());
            case TARJETAS -> agrupar(bloque, BalanceEquipoFase::getPesoTarjetas, Comparator.naturalOrder());
        };
    }

    private List<List<BalanceEquipoFase>> agrupar(List<BalanceEquipoFase> equipos, ToLongFunction<BalanceEquipoFase> valor,
                                                  Comparator<Long> orden) {
        var bloques = new TreeMap<Long, List<BalanceEquipoFase>>(orden);
        for (var equipo : equipos) {
            bloques.computeIfAbsent(valor.applyAsLong(equipo), ignored -> new ArrayList<>()).add(equipo);
        }
        return List.copyOf(bloques.values());
    }

    private Map<Long, Long> puntosEnfrentamientoDirecto(List<BalanceEquipoFase> equipos, List<Acta> actas) {
        var ids = new HashSet<Long>();
        equipos.forEach(equipo -> ids.add(equipo.getId().getEquipoId()));
        var puntos = new HashMap<Long, Long>();
        for (var acta : actas) {
            if (ids.contains(acta.getLocalId()) && ids.contains(acta.getVisitanteId())) {
                int resultado = Integer.compare(acta.getGolesLocal(), acta.getGolesVisitante());
                puntos.merge(acta.getLocalId(), resultado > 0 ? 3L : resultado == 0 ? 1L : 0L, Long::sum);
                puntos.merge(acta.getVisitanteId(), resultado < 0 ? 3L : resultado == 0 ? 1L : 0L, Long::sum);
            }
        }
        return puntos;
    }

    @Value
    public static class Tabla {
        String titulo;
        List<Fila> filas;
    }

    @Value
    public static class Fila {
        int posicion;
        String nombre;
        BalanceEquipoFase balance;
    }
}
