package tn.fss.pulsar.hopital.dao;

import tn.fss.pulsar.hopital.model.Reservation;
import tn.fss.pulsar.hopital.model.StatutReservation;

import java.time.LocalDateTime;
import java.util.List;

public class ReservationDAO extends GenericDAO<Reservation> {

    public ReservationDAO() {
        super(Reservation.class);
    }

    public Reservation findByNumero(String numeroReservation) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.lit WHERE r.numeroReservation = :numero",
                        Reservation.class)
                .setParameter("numero", numeroReservation)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public Reservation findByCodeIntervention(String codeIntervention) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.lit WHERE r.codeIntervention = :code",
                        Reservation.class)
                .setParameter("code", codeIntervention)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    /** Pré-réservations dont la date d'expiration est dépassée. */
    public List<Reservation> findPreReserveesExpirees(LocalDateTime maintenant) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.lit "
                                + "WHERE r.statut = :statut AND r.dateExpiration < :maintenant",
                        Reservation.class)
                .setParameter("statut", StatutReservation.PRE_RESERVEE)
                .setParameter("maintenant", maintenant)
                .getResultList());
    }
}