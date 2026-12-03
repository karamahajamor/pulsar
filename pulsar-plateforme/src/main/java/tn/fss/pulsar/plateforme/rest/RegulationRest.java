package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;      // <-- SECURITE
import jakarta.ws.rs.core.Context;                             // <-- SECURITE
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.pulsar.plateforme.dao.DecisionOrientationDAO;
import tn.fss.pulsar.plateforme.dao.HopitalDAO;
import tn.fss.pulsar.plateforme.dao.InterventionDAO;
import tn.fss.pulsar.plateforme.dao.ReservationLitDAO;
import tn.fss.pulsar.plateforme.model.ConstantesVitales;
import tn.fss.pulsar.plateforme.model.DecisionOrientation;
import tn.fss.pulsar.plateforme.model.Hopital;
import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.model.ReservationLit;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- SECURITE
import tn.fss.pulsar.plateforme.model.StatutIntervention;
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- SECURITE
import tn.fss.pulsar.plateforme.securite.FiltreSecurite;       // <-- SECURITE
import tn.fss.pulsar.plateforme.securite.Session;              // <-- SECURITE
import tn.fss.pulsar.plateforme.service.ServiceReservationLit;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vues prêtes à l'emploi pour les écrans de régulation et des hôpitaux :
 * chaque écran obtient tout ce qu'il affiche en un seul appel.
 */
@Path("/regulation")
@Produces(MediaType.APPLICATION_JSON)
public class RegulationRest {

    private final InterventionDAO interventionDAO = new InterventionDAO();
    private final DecisionOrientationDAO decisionDAO = new DecisionOrientationDAO();
    private final ReservationLitDAO reservationDAO = new ReservationLitDAO();
    private final HopitalDAO hopitalDAO = new HopitalDAO();
    private final ServiceReservationLit serviceReservation = new ServiceReservationLit();

    // =====================================================================
    // Ecran de regulation : interventions en cours
    // =====================================================================
    @GET
    @Path("/interventions")
    @Autorise({Role.REGULATEUR, Role.ADMIN})                   // <-- SECURITE
    public List<Map<String, Object>> interventionsEnCours() {
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Intervention intervention : interventionDAO.findEnCours()) {

            // Un lit reserve a pu expirer a l'hopital : on synchronise avant d'afficher
            if (intervention.getStatut() == StatutIntervention.LIT_RESERVE) {
                serviceReservation.synchroniser(intervention.getId());
                intervention = interventionDAO.findAvecConstantes(intervention.getId());
            }

            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("id", intervention.getId());
            ligne.put("codeIntervention", intervention.getCodeIntervention());
            ligne.put("statut", intervention.getStatut());
            ligne.put("suspicion", intervention.getSuspicion());
            ligne.put("agePatient", intervention.getAgePatient());
            ligne.put("sexe", intervention.getSexe());
            ligne.put("ambulance", intervention.getAmbulance().getImmatriculation());
            ligne.put("dateCreation", intervention.getDateCreation());
            ligne.put("dernieresConstantes", dernieresConstantes(intervention));

            DecisionOrientation decision = decisionDAO.findDernierePourIntervention(intervention.getId());
            if (decision != null) {
                ligne.put("decision", resumerDecision(decision));
            }
            ReservationLit reservation = reservationDAO.findActivePourIntervention(intervention.getId());
            if (reservation != null) {
                ligne.put("reservation", resumerReservation(reservation));
            }
            resultat.add(ligne);
        }
        return resultat;
    }

    // =====================================================================
    // Ecran hopital : patients attendus
    // =====================================================================
    @GET
    @Path("/hopitaux/{code}/arrivees")
    @Autorise({Role.HOPITAL, Role.REGULATEUR, Role.ADMIN})     // <-- SECURITE
    public Response arriveesAttendues(@PathParam("code") String code,
                                      @Context ContainerRequestContext requete) {
        Hopital hopital = hopitalDAO.findByCode(code);
        if (hopital == null) {
            return ReponsesApi.introuvable("Aucun hopital avec le code " + code + ".");
        }

        // <-- SECURITE : cloisonnement, un hopital ne voit que ses propres patients attendus
        Session session = (Session) requete.getProperty(FiltreSecurite.PROPRIETE_SESSION);
        if (session.role() == Role.HOPITAL && !code.equals(session.codeHopital())) {
            return ReponsesApi.erreur(403, "Acces refuse : vous ne pouvez consulter que votre etablissement.");
        }

        List<Map<String, Object>> arrivees = new ArrayList<>();
        for (ReservationLit reservation : reservationDAO.findActivesPourHopital(code)) {
            // On verifie aupres de l'hopital que la reservation est toujours valable
            serviceReservation.synchroniser(reservation.getIntervention().getId());
            ReservationLit aJour = reservationDAO.findByNumero(reservation.getNumeroReservation());
            if (aJour == null || !"PRE_RESERVEE".equals(aJour.getStatut())) {
                continue;
            }
            Intervention intervention = interventionDAO.findAvecConstantes(aJour.getIntervention().getId());
            DecisionOrientation decision = decisionDAO.findDernierePourIntervention(intervention.getId());
            int dureeTrajet = decision != null && decision.getDureeTrajetMinutes() != null
                    ? decision.getDureeTrajetMinutes() : 15;
            LocalDateTime arriveePrevue = aJour.getDateCreation().plusMinutes(dureeTrajet);

            Map<String, Object> arrivee = new LinkedHashMap<>();
            arrivee.put("numeroReservation", aJour.getNumeroReservation());
            arrivee.put("numeroLit", aJour.getNumeroLit());
            arrivee.put("specialite", aJour.getSpecialite());
            arrivee.put("codeIntervention", intervention.getCodeIntervention());
            arrivee.put("suspicion", intervention.getSuspicion());
            arrivee.put("agePatient", intervention.getAgePatient());
            arrivee.put("sexe", intervention.getSexe());
            arrivee.put("ambulance", intervention.getAmbulance().getImmatriculation());
            arrivee.put("scoreNews2", decision != null ? decision.getScoreNews2() : null);
            arrivee.put("niveauGravite", decision != null ? decision.getNiveauGravite() : null);
            arrivee.put("dernieresConstantes", dernieresConstantes(intervention));
            arrivee.put("arriveePrevue", arriveePrevue);
            arrivee.put("dateExpiration", aJour.getDateExpiration());
            arrivees.add(arrivee);
        }

        Map<String, Object> resultat = new LinkedHashMap<>();
        resultat.put("code", hopital.getCode());
        resultat.put("nom", hopital.getNom());
        resultat.put("nombrePatientsAttendus", arrivees.size());
        resultat.put("arrivees", arrivees);
        return Response.ok(resultat).build();
    }

    // =====================================================================
    // Outils
    // =====================================================================
    private ConstantesVitales dernieresConstantes(Intervention intervention) {
        List<ConstantesVitales> mesures = intervention.getConstantes();
        return mesures.isEmpty() ? null : mesures.get(mesures.size() - 1);
    }

    private Map<String, Object> resumerDecision(DecisionOrientation decision) {
        Map<String, Object> resume = new LinkedHashMap<>();
        resume.put("id", decision.getId());
        resume.put("typeDecision", decision.getTypeDecision());
        resume.put("scoreNews2", decision.getScoreNews2());
        resume.put("niveauGravite", decision.getNiveauGravite());
        resume.put("hopital", decision.getHopitalChoisi() != null ? decision.getHopitalChoisi().getNom() : null);
        resume.put("specialite", decision.getSpecialiteRecommandee());
        resume.put("dureeTrajetMinutes", decision.getDureeTrajetMinutes());
        resume.put("scoreHopital", decision.getScoreHopital());
        resume.put("validee", decision.isValideeParRegulateur());
        resume.put("justification", decision.getJustification());
        return resume;
    }

    private Map<String, Object> resumerReservation(ReservationLit reservation) {
        Map<String, Object> resume = new LinkedHashMap<>();
        resume.put("numeroReservation", reservation.getNumeroReservation());
        resume.put("numeroLit", reservation.getNumeroLit());
        resume.put("specialite", reservation.getSpecialite());
        resume.put("hopital", reservation.getHopital().getNom());
        resume.put("dateExpiration", reservation.getDateExpiration());
        return resume;
    }
}