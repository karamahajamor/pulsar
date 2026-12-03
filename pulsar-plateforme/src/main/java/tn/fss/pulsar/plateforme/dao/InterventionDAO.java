package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.model.StatutIntervention;
import java.util.List;

public class InterventionDAO extends GenericDAO<Intervention> {

    public InterventionDAO() {
        super(Intervention.class);
    }

    /** Une intervention avec ses constantes chargées (pour l'afficher en JSON). */
    public Intervention findAvecConstantes(Long id) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT DISTINCT i FROM Intervention i LEFT JOIN FETCH i.constantes WHERE i.id = :id",
                        Intervention.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    /** Toutes les interventions avec leurs constantes, les plus récentes d'abord. */
    public List<Intervention> findToutesAvecConstantes() {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT DISTINCT i FROM Intervention i LEFT JOIN FETCH i.constantes "
                                + "ORDER BY i.dateCreation DESC",
                        Intervention.class)
                .getResultList());
    }

    public Intervention findByCode(String codeIntervention) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT i FROM Intervention i LEFT JOIN FETCH i.constantes WHERE i.codeIntervention = :code",
                        Intervention.class)
                .setParameter("code", codeIntervention)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
    /** Interventions en cours (créées, orientées ou avec un lit réservé), les plus récentes d'abord. */
    public List<Intervention> findEnCours() {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT DISTINCT i FROM Intervention i LEFT JOIN FETCH i.constantes "
                                + "WHERE i.statut IN :statuts ORDER BY i.dateCreation DESC",
                        Intervention.class)
                .setParameter("statuts", List.of(StatutIntervention.CREEE,
                        StatutIntervention.ORIENTEE, StatutIntervention.LIT_RESERVE))
                .getResultList());
    }
}