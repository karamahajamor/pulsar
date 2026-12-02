package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.DecisionOrientation;

public class DecisionOrientationDAO extends GenericDAO<DecisionOrientation> {

    public DecisionOrientationDAO() {
        super(DecisionOrientation.class);
    }

    /** La décision la plus récente pour une intervention. */
    public DecisionOrientation findDernierePourIntervention(Long interventionId) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT d FROM DecisionOrientation d WHERE d.intervention.id = :id "
                                + "ORDER BY d.dateDecision DESC",
                        DecisionOrientation.class)
                .setParameter("id", interventionId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
}