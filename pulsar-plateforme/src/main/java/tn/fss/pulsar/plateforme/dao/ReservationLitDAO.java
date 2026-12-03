package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.ReservationLit;

import java.util.List;

public class ReservationLitDAO extends GenericDAO<ReservationLit> {

    public ReservationLitDAO() {
        super(ReservationLit.class);
    }

    public ReservationLit findByNumero(String numeroReservation) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM ReservationLit r WHERE r.numeroReservation = :numero", ReservationLit.class)
                .setParameter("numero", numeroReservation)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public List<ReservationLit> findPourIntervention(Long interventionId) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM ReservationLit r WHERE r.intervention.id = :id ORDER BY r.dateCreation DESC",
                        ReservationLit.class)
                .setParameter("id", interventionId)
                .getResultList());
    }
    /** La réservation encore active (PRE_RESERVEE) d'une intervention, ou null. */
    public ReservationLit findActivePourIntervention(Long interventionId) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM ReservationLit r WHERE r.intervention.id = :id AND r.statut = 'PRE_RESERVEE' "
                                + "ORDER BY r.dateCreation DESC",
                        ReservationLit.class)
                .setParameter("id", interventionId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
    /** Réservations encore actives (PRE_RESERVEE) dans un hôpital, par ordre d'arrivée. */
    public List<ReservationLit> findActivesPourHopital(String codeHopital) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM ReservationLit r WHERE r.hopital.code = :code AND r.statut = 'PRE_RESERVEE' "
                                + "ORDER BY r.dateCreation",
                        ReservationLit.class)
                .setParameter("code", codeHopital)
                .getResultList());
    }
}