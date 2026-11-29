package es.ligasfutbol.repositories;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery;
import org.springframework.lang.NonNull;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public abstract class JpaRepositoryDelegado<T, ID> implements JpaRepository<T, ID> {

    @Autowired
    @NonNull
    private EntityManager entityManager;

    private JpaRepository<T, ID> jpaRepository;

    @PostConstruct
    void inicializarRepositorio() {
        jpaRepository = new SimpleJpaRepository<>(tipoEntidad(), entityManager);
    }

    @NonNull
    protected abstract Class<T> tipoEntidad();

    @NonNull
    protected EntityManager entityManager() {
        return entityManager;
    }

    @Override
    @Transactional
    public void flush() {
        jpaRepository.flush();
    }

    @Override
    @Transactional
    @NonNull
    public <S extends T> S save(@NonNull S entity) {
        return jpaRepository.save(entity);
    }

    @Override
    @Transactional
    @NonNull
    public <S extends T> S saveAndFlush(@NonNull S entity) {
        return jpaRepository.saveAndFlush(entity);
    }

    @Override
    @Transactional
    @NonNull
    public <S extends T> List<S> saveAll(@NonNull Iterable<S> entities) {
        return jpaRepository.saveAll(entities);
    }

    @Override
    @Transactional
    @NonNull
    public <S extends T> List<S> saveAllAndFlush(@NonNull Iterable<S> entities) {
        return jpaRepository.saveAllAndFlush(entities);
    }

    @Override
    @Transactional
    public void deleteById(@NonNull ID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void delete(@NonNull T entity) {
        jpaRepository.delete(entity);
    }

    @Override
    @Transactional
    public void deleteAllById(@NonNull Iterable<? extends ID> ids) {
        jpaRepository.deleteAllById(ids);
    }

    @Override
    @Transactional
    public void deleteAll(@NonNull Iterable<? extends T> entities) {
        jpaRepository.deleteAll(entities);
    }

    @Override
    @Transactional
    public void deleteAll() {
        jpaRepository.deleteAll();
    }

    @Override
    @Deprecated
    @Transactional
    public void deleteInBatch(@NonNull Iterable<T> entities) {
        jpaRepository.deleteAllInBatch(entities);
    }

    @Override
    @Transactional
    public void deleteAllInBatch(@NonNull Iterable<T> entities) {
        jpaRepository.deleteAllInBatch(entities);
    }

    @Override
    @Transactional
    public void deleteAllByIdInBatch(@NonNull Iterable<ID> ids) {
        jpaRepository.deleteAllByIdInBatch(ids);
    }

    @Override
    @Transactional
    public void deleteAllInBatch() {
        jpaRepository.deleteAllInBatch();
    }

    @Override
    @Deprecated
    @NonNull
    public T getOne(@NonNull ID id) {
        return jpaRepository.getReferenceById(id);
    }

    @Override
    @Deprecated
    @NonNull
    public T getById(@NonNull ID id) {
        return jpaRepository.getReferenceById(id);
    }

    @Override
    @NonNull
    public T getReferenceById(@NonNull ID id) {
        return jpaRepository.getReferenceById(id);
    }

    @Override
    @NonNull
    public Optional<T> findById(@NonNull ID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public boolean existsById(@NonNull ID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    @NonNull
    public List<T> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    @NonNull
    public List<T> findAllById(@NonNull Iterable<ID> ids) {
        return jpaRepository.findAllById(ids);
    }

    @Override
    @NonNull
    public List<T> findAll(@NonNull Sort sort) {
        return jpaRepository.findAll(sort);
    }

    @Override
    @NonNull
    public Page<T> findAll(@NonNull Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    @NonNull
    public <S extends T> Optional<S> findOne(@NonNull Example<S> example) {
        return jpaRepository.findOne(example);
    }

    @Override
    @NonNull
    public <S extends T> List<S> findAll(@NonNull Example<S> example) {
        return jpaRepository.findAll(example);
    }

    @Override
    @NonNull
    public <S extends T> List<S> findAll(@NonNull Example<S> example, @NonNull Sort sort) {
        return jpaRepository.findAll(example, sort);
    }

    @Override
    @NonNull
    public <S extends T> Page<S> findAll(@NonNull Example<S> example, @NonNull Pageable pageable) {
        return jpaRepository.findAll(example, pageable);
    }

    @Override
    public <S extends T> long count(@NonNull Example<S> example) {
        return jpaRepository.count(example);
    }

    @Override
    public <S extends T> boolean exists(@NonNull Example<S> example) {
        return jpaRepository.exists(example);
    }

    @Override
    @NonNull
    public <S extends T, R> R findBy(@NonNull Example<S> example, @NonNull Function<FetchableFluentQuery<S>, R> queryFunction) {
        return jpaRepository.findBy(example, queryFunction);
    }
}
