package tn.fss.pulsar.hopital.dao;

import tn.fss.pulsar.hopital.model.Reservation;

public class ReservationDAO extends GenericDAO<Reservation> {

    public ReservationDAO() {
        super(Reservation.class);
    }

    public Reservation findByNumero(String numeroReservation) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.lit l JOIN FETCH l.service "
                                + "WHERE r.numeroReservation = :numero",
                        Reservation.class)
                .setParameter("numero", numeroReservation)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public Reservation findByCodeIntervention(String codeIntervention) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.lit l JOIN FETCH l.service "
                                + "WHERE r.codeIntervention = :code",
                        Reservation.class)
                .setParameter("code", codeIntervention)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
}