package tn.fss.pulsar.plateforme.dao;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.function.Function;

/**
 * CRUD commun à toutes les entités (comme le ResultatDAO du cours),
 * écrit une seule fois. Chaque DAO spécifique en hérite.
 */
public abstract class GenericDAO<T> {

    private final Class<T> classeEntite;

    protected GenericDAO(Class<T> classeEntite) {
        this.classeEntite = classeEntite;
    }

    // ===================== CREATE =====================
    public void save(T entite) {
        executerEnTransaction(em -> {
            em.persist(entite);
            return null;
        });
    }

    // ===================== READ =====================
    public T findById(Long id) {
        return executerEnLecture(em -> em.find(classeEntite, id));
    }

    public List<T> findAll() {
        return executerEnLecture(em ->
                em.createQuery("SELECT e FROM " + classeEntite.getSimpleName() + " e", classeEntite)
                        .getResultList());
    }

    public long count() {
        return executerEnLecture(em ->
                em.createQuery("SELECT COUNT(e) FROM " + classeEntite.getSimpleName() + " e", Long.class)
                        .getSingleResult());
    }

    // ===================== UPDATE =====================
    public T update(T entite) {
        return executerEnTransaction(em -> em.merge(entite));
    }

    // ===================== DELETE =====================
    public void delete(Long id) {
        executerEnTransaction(em -> {
            T entite = em.find(classeEntite, id);
            if (entite != null) {
                em.remove(entite);
            }
            return null;
        });
    }

    // ===================== Outils =====================

    /** Exécute une lecture puis ferme toujours l'EntityManager. */
    protected <R> R executerEnLecture(Function<EntityManager, R> action) {
        EntityManager em = GestionnaireJpa.getEntityManager();
        try {
            return action.apply(em);
        } finally {
            em.close();
        }
    }

    /** Exécute une écriture dans une transaction ; annule tout en cas d'erreur. */
    protected <R> R executerEnTransaction(Function<EntityManager, R> action) {
        EntityManager em = GestionnaireJpa.getEntityManager();
        try {
            em.getTransaction().begin();
            R resultat = action.apply(em);
            em.getTransaction().commit();
            return resultat;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}