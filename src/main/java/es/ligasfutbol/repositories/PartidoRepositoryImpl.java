package es.ligasfutbol.repositories;

import java.util.List;

import java.time.Instant;
import java.util.Optional;

import es.ligasfutbol.entities.Acta;
import es.ligasfutbol.entities.Partido;
import jakarta.persistence.LockModeType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class PartidoRepositoryImpl extends JpaRepositoryDelegado<Partido, Long> implements PartidoRepository {

    @Override
    @NonNull
    protected Class<Partido> tipoEntidad() {
        return Partido.class;
    }

    @Override
    public Optional<Partido> bloquear(long partidoId) {
        var partido = entityManager().find(Partido.class, partidoId, LockModeType.PESSIMISTIC_WRITE);
        if (partido != null) {
            // Una transacción que ya leyó el partido puede tener una copia desactualizada.
            entityManager().refresh(partido, LockModeType.PESSIMISTIC_WRITE);
        }
        return Optional.ofNullable(partido);
    }

    @Override
    public boolean tieneActa(long partidoId) {
        return entityManager().find(Acta.class, partidoId, LockModeType.PESSIMISTIC_WRITE) != null;
    }

    @Override
    public boolean existeSolape(long partidoId, long campoId, Instant inicio, Instant fin) {
        var criterios = entityManager().getCriteriaBuilder();
        var consulta = criterios.createQuery(Long.class);
        var partido = consulta.from(Partido.class);

        consulta.select(partido.get("id")).where(
                criterios.equal(partido.get("campoId"), campoId),
                criterios.lessThan(partido.get("inicioPrevisto"), fin),
                criterios.greaterThan(partido.get("finReserva"), inicio),
                criterios.notEqual(partido.get("id"), partidoId)
        );

        return !entityManager().createQuery(consulta)
                .setMaxResults(1)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .isEmpty();
    }

    @Override
    public List<Partido> listarDeJornada(long jornadaId) {
        return entityManager().createQuery(
                "select p from Partido p where p.jornadaId = :id order by p.campoId, p.id", Partido.class)
                .setParameter("id", jornadaId)
                .getResultList();
    }

    @Override
    public List<PartidoEquipo> listarDelEquipo(long equipoId) {
        return entityManager().createQuery("""
                select p, local.nombre, visitante.nombre, campo.nombre, a.golesLocal, a.golesVisitante
                from Partido p join Equipo local on local.id = p.localId
                    join Equipo visitante on visitante.id = p.visitanteId
                    left join Campo campo on campo.id = p.campoId
                    left join Acta a on a.partidoId = p.id
                where p.localId = :equipoId or p.visitanteId = :equipoId
                """, PartidoEquipo.class)
                .setParameter("equipoId", equipoId)
                .getResultList();
    }

    @Override
    public List<Partido> listarDeFase(long faseId) {
        return entityManager().createQuery(
                "select p from Partido p where p.faseId = :id order by p.unidadId, p.id",
                Partido.class).setParameter("id", faseId).getResultList();
    }
}
