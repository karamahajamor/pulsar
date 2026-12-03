package tn.fss.pulsar.plateforme.service;

import jakarta.xml.ws.WebServiceException;
import tn.fss.pulsar.plateforme.client.ClientHopital;
import tn.fss.pulsar.plateforme.client.generated.DemandeInvalideException_Exception;
import tn.fss.pulsar.plateforme.client.generated.ResultatReservation;
import tn.fss.pulsar.plateforme.client.generated.ServiceCapaciteHopital;
import tn.fss.pulsar.plateforme.client.generated.Specialite;
import tn.fss.pulsar.plateforme.dao.DecisionOrientationDAO;
import tn.fss.pulsar.plateforme.dao.InterventionDAO;
import tn.fss.pulsar.plateforme.dao.ReservationLitDAO;
import tn.fss.pulsar.plateforme.model.DecisionOrientation;
import tn.fss.pulsar.plateforme.model.Hopital;
import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.model.ReservationLit;
import tn.fss.pulsar.plateforme.model.StatutIntervention;

import java.time.LocalDateTime;

/**
 * Réservation distribuée d'un lit : la plateforme (REST) demande à l'hôpital (SOAP)
 * de bloquer un lit pour l'ambulance, puis garde une copie locale de la réservation.
 */
public class ServiceReservationLit {

    private final InterventionDAO interventionDAO = new InterventionDAO();
    private final DecisionOrientationDAO decisionDAO = new DecisionOrientationDAO();
    private final ReservationLitDAO reservationDAO = new ReservationLitDAO();

    // =====================================================================
    // RESERVER
    // =====================================================================
    public ReservationLit reserver(Long interventionId) {
        Intervention intervention = chargerIntervention(interventionId);
        if (intervention.getStatut() != StatutIntervention.ORIENTEE) {
            throw new ExceptionMetier(409, "Reservation impossible : l'intervention est au statut "
                    + intervention.getStatut() + " (elle doit etre ORIENTEE).");
        }

        // Regle cle : un humain doit avoir valide la derniere decision du moteur
        DecisionOrientation decision = decisionDAO.findDernierePourIntervention(interventionId);
        if (decision == null || decision.getHopitalChoisi() == null) {
            throw new ExceptionMetier(409, "Aucun etablissement recommande : lancer d'abord l'orientation.");
        }
        if (!decision.isValideeParRegulateur()) {
            throw new ExceptionMetier(409, "La decision n " + decision.getId()
                    + " n'est pas encore validee par le medecin regulateur.");
        }

        Hopital hopital = decision.getHopitalChoisi();
        Specialite specialite;
        try {
            specialite = Specialite.valueOf(decision.getSpecialiteRecommandee());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ExceptionMetier(409, "Specialite recommandee absente : relancer l'orientation.");
        }
        int gravite = Math.max(0, Math.min(20, decision.getScoreNews2()));
        int delaiArrivee = decision.getDureeTrajetMinutes() == null ? 15
                : Math.max(1, Math.min(240, decision.getDureeTrajetMinutes()));

        // Appel SOAP vers l'hopital choisi
        ResultatReservation reponse;
        try {
            ServiceCapaciteHopital client = ClientHopital.pour(hopital.getUrlService());
            reponse = client.preReserverLit(intervention.getCodeIntervention(), specialite, gravite, delaiArrivee);
        } catch (DemandeInvalideException_Exception e) {
            throw new ExceptionMetier(400, "Demande refusee par " + hopital.getNom() + " : " + e.getMessage());
        } catch (WebServiceException e) {
            throw new ExceptionMetier(503, hopital.getNom()
                    + " est injoignable : relancer l'orientation pour choisir un autre etablissement.");
        }

        // Refus metier : la situation a change depuis la decision (lit pris entre-temps)
        if (!reponse.isSucces()) {
            throw new ExceptionMetier(409, hopital.getNom() + " a refuse la reservation (" + reponse.getCode()
                    + " : " + reponse.getMessage() + "). Relancer l'orientation.");
        }

        // Idempotence : si cette reservation est deja connue, on ne la duplique pas
        ReservationLit reservation = reservationDAO.findByNumero(reponse.getNumeroReservation());
        if (reservation == null) {
            reservation = new ReservationLit();
            reservation.setIntervention(intervention);
            reservation.setHopital(hopital);
            reservation.setNumeroReservation(reponse.getNumeroReservation());
            reservation.setNumeroLit(reponse.getNumeroLit());
            reservation.setSpecialite(reponse.getSpecialite());
            reservation.setStatut(reponse.getStatut());
            reservation.setDateCreation(LocalDateTime.now());
            reservation.setDateExpiration(LocalDateTime.parse(reponse.getDateExpiration()));
            reservationDAO.save(reservation);
        }

        intervention.setStatut(StatutIntervention.LIT_RESERVE);
        interventionDAO.update(intervention);
        return reservation;
    }

    // =====================================================================
    // ANNULER
    // =====================================================================
    public ReservationLit annuler(Long interventionId, String motif) {
        Intervention intervention = chargerIntervention(interventionId);
        ReservationLit reservation = reservationDAO.findActivePourIntervention(interventionId);
        if (reservation == null) {
            throw new ExceptionMetier(404, "Aucune reservation active pour cette intervention.");
        }

        ResultatReservation reponse;
        try {
            ServiceCapaciteHopital client = ClientHopital.pour(reservation.getHopital().getUrlService());
            reponse = client.annulerReservation(reservation.getNumeroReservation(), motif);
        } catch (DemandeInvalideException_Exception e) {
            throw new ExceptionMetier(400, "Annulation refusee : " + e.getMessage());
        } catch (WebServiceException e) {
            throw new ExceptionMetier(503, reservation.getHopital().getNom()
                    + " est injoignable : le lit sera libere automatiquement a l'expiration de la reservation.");
        }

        // On recopie l'etat renvoye par l'hopital (ANNULEE, ou EXPIREE / CONFIRMEE si deja change)
        if (reponse.getStatut() != null) {
            reservation.setStatut(reponse.getStatut());
            reservationDAO.update(reservation);
        }
        if (!reponse.isSucces()) {
            throw new ExceptionMetier(409, "Annulation impossible : " + reponse.getMessage());
        }

        if (intervention.getStatut() == StatutIntervention.LIT_RESERVE) {
            intervention.setStatut(StatutIntervention.ORIENTEE);
            interventionDAO.update(intervention);
        }
        return reservation;
    }

    private Intervention chargerIntervention(Long interventionId) {
        Intervention intervention = interventionDAO.findAvecConstantes(interventionId);
        if (intervention == null) {
            throw new ExceptionMetier(404, "Aucune intervention avec l'identifiant " + interventionId + ".");
        }
        return intervention;
    }
}