package es.ligasfutbol.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import es.ligasfutbol.entities.Fase;
import es.ligasfutbol.enums.EstadoFase;
import es.ligasfutbol.enums.EstadoTemporada;
import jakarta.persistence.LockModeType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public class FaseRepositoryImpl extends JpaRepositoryDelegado<Fase, Long> implements FaseRepository {

    @Override
    @NonNull
    protected Class<Fase> tipoEntidad() {
        return Fase.class;
    }

    @Override
    public Optional<Fase> buscarParaDetalle(long torneoId) {
        return entityManager().createQuery("""
                select f from Fase f join fetch f.temporada t
                where t.torneo.id = :torneoId
                order by case when f.estado = :abierta then 0 when f.estado = :cerrada then 1 else 2 end,
                    t.numero desc, f.numero desc
                """, Fase.class)
                .setParameter("torneoId", torneoId)
                .setParameter("abierta", EstadoFase.ABIERTA)
                .setParameter("cerrada", EstadoFase.CERRADA)
                .setMaxResults(1)
                .getResultList().stream().findFirst();
    }

    @Override
    public Optional<Fase> buscarPrimeraDeTemporada(long temporadaId) {
        return entityManager().createQuery(
                "select f from Fase f where f.temporada.id = :id and f.numero = 1",
                Fase.class).setParameter("id", temporadaId).getResultStream().findFirst();
    }

    @Override
    public Optional<Fase> buscarParaOrganizacion(long torneoId) {
        return paraOrganizacion(torneoId, LockModeType.NONE);
    }

    @Override
    public Optional<Fase> bloquearParaOrganizacion(long torneoId) {
        return paraOrganizacion(torneoId, LockModeType.PESSIMISTIC_WRITE);
    }

    private Optional<Fase> paraOrganizacion(long torneoId, LockModeType bloqueo) {
        return entityManager().createQuery("""
                select f from Fase f join f.temporada t
                where t.torneo.id = :torneoId and t.estado <> :terminada
                    and not exists (
                        select anterior.id from Fase anterior where anterior.temporada = t
                            and anterior.numero < f.numero and anterior.estado <> :cerrada
                    )
                order by t.numero desc, f.numero desc
                """, Fase.class).setParameter("torneoId", torneoId)
                .setParameter("terminada", EstadoTemporada.TERMINADA)
                .setParameter("cerrada", EstadoFase.CERRADA)
                .setLockMode(bloqueo).setMaxResults(1).getResultList().stream().findFirst();
    }

    @Override
    public Optional<Fase> buscarUltimaDeTorneo(long torneoId, boolean bloquear) {
        return entityManager().createQuery("""
                select f from Fase f join f.temporada t
                where t.torneo.id = :torneoId and t.numero = (
                    select max(ultima.numero) from Temporada ultima where ultima.torneo.id = :torneoId
                )
                order by f.numero desc
                """, Fase.class)
                .setParameter("torneoId", torneoId)
                .setLockMode(bloquear ? LockModeType.PESSIMISTIC_WRITE : LockModeType.NONE)
                .setMaxResults(1)
                .getResultList().stream().findFirst();
    }

    @Override
    public List<Fase> bloquearProgramadas(Instant ahora) {
        return entityManager().createQuery("""
                select f from Fase f
                where f.estado = :preparacion and f.cierreFichasEn <= :ahora
                    and f.temporada.estado = :activa
                    and not exists (
                        select otra.id from Fase otra where otra.temporada = f.temporada and otra.id <> f.id
                            and (otra.estado = :abierta or (otra.numero < f.numero and otra.estado <> :cerrada))
                    )
                """, Fase.class)
                .setParameter("abierta", EstadoFase.ABIERTA)
                .setParameter("cerrada", EstadoFase.CERRADA)
                .setParameter("preparacion", EstadoFase.EN_PREPARACION)
                .setParameter("activa", EstadoTemporada.ACTIVA)
                .setParameter("ahora", ahora)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
    }
}
