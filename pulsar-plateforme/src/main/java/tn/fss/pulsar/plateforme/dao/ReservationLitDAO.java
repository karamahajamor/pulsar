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
}