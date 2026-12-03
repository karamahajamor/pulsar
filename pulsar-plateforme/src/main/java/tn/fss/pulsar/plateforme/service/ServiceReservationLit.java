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
import tn.fss.pulsar.plateforme.dao.AmbulanceDAO;
import tn.fss.pulsar.plateforme.dao.MesureTrajetDAO;
import tn.fss.pulsar.plateforme.model.Ambulance;
import tn.fss.pulsar.plateforme.model.MesureTrajet;
import tn.fss.pulsar.plateforme.model.StatutAmbulance;
import tn.fss.pulsar.plateforme.moteur.ApprentissageTrafic;
import tn.fss.pulsar.plateforme.moteur.EstimateurTrajet;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Réservation distribuée d'un lit : la plateforme (REST) demande à l'hôpital (SOAP)
 * de bloquer un lit pour l'ambulance, puis garde une copie locale de la réservation.
 */
public class ServiceReservationLit {

    private final InterventionDAO interventionDAO = new InterventionDAO();
    private final DecisionOrientationDAO decisionDAO = new DecisionOrientationDAO();
    private final ReservationLitDAO reservationDAO = new ReservationLitDAO();
    private final AmbulanceDAO ambulanceDAO = new AmbulanceDAO();
    private final MesureTrajetDAO mesureDAO = new MesureTrajetDAO();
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
    // =====================================================================
    // ARRIVEE DU PATIENT
    // =====================================================================

    /**
     * Confirme l'arrivée auprès de l'hôpital (SOAP), libère l'ambulance
     * et enregistre la durée réelle du trajet pour l'apprentissage.
     * @param dureeReelleMinutes durée réelle indiquée (démonstration) ; si null, calculée automatiquement
     */
    public ReservationLit confirmerArrivee(Long interventionId, Integer dureeReelleMinutes) {
        Intervention intervention = chargerIntervention(interventionId);
        if (intervention.getStatut() != StatutIntervention.LIT_RESERVE) {
            throw new ExceptionMetier(409, "Aucun lit reserve : l'intervention est au statut "
                    + intervention.getStatut() + ".");
        }
        ReservationLit reservation = reservationDAO.findActivePourIntervention(interventionId);
        if (reservation == null) {
            throw new ExceptionMetier(404, "Aucune reservation active pour cette intervention.");
        }
        Hopital hopital = reservation.getHopital();

        ResultatReservation reponse;
        try {
            reponse = ClientHopital.pour(hopital.getUrlService()).confirmerArrivee(reservation.getNumeroReservation());
        } catch (DemandeInvalideException_Exception e) {
            throw new ExceptionMetier(400, "Confirmation refusee : " + e.getMessage());
        } catch (WebServiceException e) {
            throw new ExceptionMetier(503, hopital.getNom() + " est injoignable : confirmer l'arrivee sur place.");
        }

        if (reponse.getStatut() != null) {
            reservation.setStatut(reponse.getStatut());
        }
        if (!reponse.isSucces()) {
            reservationDAO.update(reservation);
            // Reservation expiree pendant le trajet : le lit est perdu, il faut reorienter
            if ("EXPIREE".equals(reponse.getStatut())) {
                intervention.setStatut(StatutIntervention.ORIENTEE);
                interventionDAO.update(intervention);
            }
            throw new ExceptionMetier(409, "Confirmation impossible : " + reponse.getMessage());
        }

        LocalDateTime maintenant = LocalDateTime.now();
        reservation.setDateArrivee(maintenant);
        reservationDAO.update(reservation);

        // Apprentissage : duree reelle du trajet
        int dureeReelle = dureeReelleMinutes != null
                ? dureeReelleMinutes
                : (int) Math.max(1, Duration.between(reservation.getDateCreation(), maintenant).toMinutes());
        enregistrerMesure(intervention, reservation, dureeReelle);

        intervention.setStatut(StatutIntervention.PATIENT_ARRIVE);
        interventionDAO.update(intervention);

        // L'ambulance est libre, et se trouve maintenant a l'hopital
        Ambulance ambulance = intervention.getAmbulance();
        ambulance.setStatut(StatutAmbulance.DISPONIBLE);
        ambulance.setLatitude(hopital.getLatitude());
        ambulance.setLongitude(hopital.getLongitude());
        ambulanceDAO.update(ambulance);

        return reservation;
    }

    private void enregistrerMesure(Intervention intervention, ReservationLit reservation, int dureeReelle) {
        Hopital hopital = reservation.getHopital();
        LocalTime heureDepart = reservation.getDateCreation().toLocalTime();
        double distance = EstimateurTrajet.distanceKm(intervention.getLatitudePatient(),
                intervention.getLongitudePatient(), hopital.getLatitude(), hopital.getLongitude());
        int dureeTheorique = EstimateurTrajet.dureeTrajetTheoriqueMinutes(distance, heureDepart);
        String tranche = ApprentissageTrafic.tranche(heureDepart);

        MesureTrajet mesure = new MesureTrajet();
        mesure.setTrancheHoraire(tranche);
        mesure.setCodeHopital(hopital.getCode());
        mesure.setCodeIntervention(intervention.getCodeIntervention());
        mesure.setDistanceKm(Math.round(distance * 10.0) / 10.0);
        mesure.setDureeTheoriqueMinutes(dureeTheorique);
        mesure.setDureeReelleMinutes(dureeReelle);
        mesure.setRatio((double) dureeReelle / dureeTheorique);
        mesure.setDateMesure(LocalDateTime.now());
        mesureDAO.save(mesure);

        // Mise a jour immediate du facteur appris
        ApprentissageTrafic.recalculer(tranche);
    }

    // =====================================================================
    // SYNCHRONISATION avec les hopitaux
    // =====================================================================

    /**
     * Met à jour les réservations PRE_RESERVEE en consultant l'hôpital (SOAP).
     * Si un lit a été perdu (expiration), l'intervention redevient ORIENTEE.
     */
    public List<ReservationLit> synchroniser(Long interventionId) {
        Intervention intervention = chargerIntervention(interventionId);
        for (ReservationLit reservation : reservationDAO.findPourIntervention(interventionId)) {
            if (!"PRE_RESERVEE".equals(reservation.getStatut())) {
                continue;
            }
            try {
                ResultatReservation reponse = ClientHopital.pour(reservation.getHopital().getUrlService())
                        .consulterReservation(reservation.getNumeroReservation());
                if (reponse.isSucces() && reponse.getStatut() != null
                        && !reponse.getStatut().equals(reservation.getStatut())) {
                    reservation.setStatut(reponse.getStatut());
                    reservationDAO.update(reservation);
                    if (("EXPIREE".equals(reponse.getStatut()) || "ANNULEE".equals(reponse.getStatut()))
                            && intervention.getStatut() == StatutIntervention.LIT_RESERVE) {
                        intervention.setStatut(StatutIntervention.ORIENTEE);
                        interventionDAO.update(intervention);
                    }
                }
            } catch (DemandeInvalideException_Exception | WebServiceException e) {
                // Hopital injoignable : on garde la derniere information connue
            }
        }
        return reservationDAO.findPourIntervention(interventionId);
    }

    private Intervention chargerIntervention(Long interventionId) {
        Intervention intervention = interventionDAO.findAvecConstantes(interventionId);
        if (intervention == null) {
            throw new ExceptionMetier(404, "Aucune intervention avec l'identifiant " + interventionId + ".");
        }
        return intervention;
    }
}