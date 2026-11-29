package com.petshop.DAO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
public abstract class GenericDAO<T> {

    @PersistenceContext
    protected EntityManager em;

    private final Class<T> classe;

    protected GenericDAO(Class<T> classe) {
        this.classe = classe;
    }

    /** INSERT */
    public T inserir(T entidade) {
        em.persist(entidade);
        return entidade;
    }

    /** UPDATE */
    public T atualizar(T entidade) {
        return em.merge(entidade);
    }

    /** DELETE */
    public void remover(Long id) {
        em.remove(em.find(classe, id));
    }

    /** SELECT por id */
    public Optional<T> buscarPorId(Long id) {
        return Optional.ofNullable(em.find(classe, id));
    }

    /** SELECT de todos */
    public List<T> listarTodos() {
        return em.createQuery("from " + classe.getSimpleName(), classe).getResultList();
    }
}
