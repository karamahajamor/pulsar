package tn.fss.pulsar.hopital.dao;

import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.hopital.model.Lit;
import tn.fss.pulsar.hopital.model.StatutLit;
import java.util.List;
public class LitDAO extends GenericDAO<Lit> {

    public LitDAO() {
        super(Lit.class);
    }

    /** Nombre de lits d'une spécialité ayant un statut donné (ex : LIBRE). */
    public long compterParStatut(Specialite specialite, StatutLit statut) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT COUNT(l) FROM Lit l WHERE l.service.specialite = :specialite AND l.statut = :statut",
                        Long.class)
                .setParameter("specialite", specialite)
                .setParameter("statut", statut)
                .getSingleResult());
    }

    /** Nombre total de lits d'une spécialité. */
    public long compterTotal(Specialite specialite) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT COUNT(l) FROM Lit l WHERE l.service.specialite = :specialite",
                        Long.class)
                .setParameter("specialite", specialite)
                .getSingleResult());
    }

    /** Nombre de lits de tout l'établissement ayant un statut donné. */
    public long compterTousParStatut(StatutLit statut) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT COUNT(l) FROM Lit l WHERE l.statut = :statut", Long.class)
                .setParameter("statut", statut)
                .getSingleResult());
    }

    /** Premier lit libre d'une spécialité (null s'il n'y en a aucun). */
    public Lit findPremierLibre(Specialite specialite) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT l FROM Lit l JOIN FETCH l.service s "
                                + "WHERE s.specialite = :specialite AND l.statut = :statut ORDER BY l.id",
                        Lit.class)
                .setParameter("specialite", specialite)
                .setParameter("statut", StatutLit.LIBRE)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
    /**
     * Comptage de tous les lits par spécialité et par statut, en UNE seule requête.
     * Chaque ligne : [Specialite, StatutLit, Long]
     */
    public List<Object[]> compterParSpecialiteEtStatut() {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT s.specialite, l.statut, COUNT(l) FROM Lit l JOIN l.service s "
                                + "GROUP BY s.specialite, l.statut",
                        Object[].class)
                .getResultList());
    }
}