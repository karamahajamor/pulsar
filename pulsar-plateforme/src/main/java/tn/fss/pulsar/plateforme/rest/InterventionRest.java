package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.pulsar.plateforme.dao.AmbulanceDAO;
import tn.fss.pulsar.plateforme.dao.DecisionOrientationDAO;
import tn.fss.pulsar.plateforme.dao.InterventionDAO;
import tn.fss.pulsar.plateforme.model.Ambulance;
import tn.fss.pulsar.plateforme.model.ConstantesVitales;
import tn.fss.pulsar.plateforme.model.DecisionOrientation;
import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.model.ReservationLit;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- SECURITE
import tn.fss.pulsar.plateforme.model.StatutAmbulance;
import tn.fss.pulsar.plateforme.model.StatutIntervention;
import tn.fss.pulsar.plateforme.rest.dto.DemandeIntervention;
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- SECURITE
import tn.fss.pulsar.plateforme.service.ExceptionMetier;
import tn.fss.pulsar.plateforme.service.ServiceOrientation;
import tn.fss.pulsar.plateforme.service.ServiceReservationLit;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Path("/interventions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.ADMIN})     // <-- SECURITE : le terrain et la regulation
public class InterventionRest {

    private final InterventionDAO interventionDAO = new InterventionDAO();
    private final AmbulanceDAO ambulanceDAO = new AmbulanceDAO();
    private final DecisionOrientationDAO decisionDAO = new DecisionOrientationDAO();
    private final ServiceOrientation serviceOrientation = new ServiceOrientation();
    private final ServiceReservationLit serviceReservation = new ServiceReservationLit();

    // ===================== READ =====================
    @GET
    public List<Intervention> lister() {
        return interventionDAO.findToutesAvecConstantes();
    }

    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        Intervention intervention = interventionDAO.findAvecConstantes(id);
        if (intervention == null) {
            return ReponsesApi.introuvable("Aucune intervention avec l'identifiant " + id + ".");
        }
        return Response.ok(intervention).build();
    }

    // ===================== CREATE =====================
    @POST
    public Response creer(DemandeIntervention demande, @Context UriInfo uriInfo) {
        String erreur = validerDemande(demande, true);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        Ambulance ambulance = ambulanceDAO.findByImmatriculation(demande.getImmatriculationAmbulance());
        if (ambulance == null) {
            return ReponsesApi.introuvable("Aucune ambulance immatriculee " + demande.getImmatriculationAmbulance() + ".");
        }
        if (ambulance.getStatut() != StatutAmbulance.DISPONIBLE) {
            return ReponsesApi.conflit("L'ambulance " + ambulance.getImmatriculation()
                    + " n'est pas disponible (statut : " + ambulance.getStatut() + ").");
        }

        Intervention intervention = new Intervention();
        intervention.setCodeIntervention(genererCode());
        intervention.setAmbulance(ambulance);
        intervention.setSuspicion(demande.getSuspicion());
        intervention.setAgePatient(demande.getAgePatient());
        intervention.setSexe(demande.getSexe());
        intervention.setLatitudePatient(demande.getLatitudePatient());
        intervention.setLongitudePatient(demande.getLongitudePatient());
        intervention.setStatut(StatutIntervention.CREEE);
        intervention.setDateCreation(LocalDateTime.now());

        ConstantesVitales mesures = demande.getConstantes();
        mesures.setId(null);
        mesures.setDateMesure(LocalDateTime.now());
        intervention.ajouterConstantes(mesures);

        interventionDAO.save(intervention); // les constantes sont enregistrees en cascade

        ambulance.setStatut(StatutAmbulance.EN_INTERVENTION);
        ambulanceDAO.update(ambulance);

        URI adresse = uriInfo.getAbsolutePathBuilder().path(String.valueOf(intervention.getId())).build();
        return Response.created(adresse).entity(interventionDAO.findAvecConstantes(intervention.getId())).build();
    }

    /** Ajoute une nouvelle série de mesures (l'état du patient évolue pendant le trajet). */
    @POST
    @Path("/{id}/constantes")
    public Response ajouterConstantes(@PathParam("id") Long id, ConstantesVitales mesures) {
        Intervention intervention = interventionDAO.findAvecConstantes(id);
        if (intervention == null) {
            return ReponsesApi.introuvable("Aucune intervention avec l'identifiant " + id + ".");
        }
        if (intervention.getStatut() == StatutIntervention.ANNULEE) {
            return ReponsesApi.conflit("Intervention annulee : impossible d'ajouter des mesures.");
        }
        String erreur = validerConstantes(mesures);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        mesures.setId(null);
        mesures.setDateMesure(LocalDateTime.now());
        intervention.ajouterConstantes(mesures);
        interventionDAO.update(intervention);
        return Response.status(Response.Status.CREATED).entity(interventionDAO.findAvecConstantes(id)).build();
    }

    // ===================== UPDATE =====================
    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, DemandeIntervention demande) {
        Intervention intervention = interventionDAO.findAvecConstantes(id);
        if (intervention == null) {
            return ReponsesApi.introuvable("Aucune intervention avec l'identifiant " + id + ".");
        }
        if (intervention.getStatut() == StatutIntervention.ANNULEE) {
            return ReponsesApi.conflit("Intervention annulee : modification impossible.");
        }
        String erreur = validerDemande(demande, false);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        intervention.setSuspicion(demande.getSuspicion());
        intervention.setAgePatient(demande.getAgePatient());
        intervention.setSexe(demande.getSexe());
        intervention.setLatitudePatient(demande.getLatitudePatient());
        intervention.setLongitudePatient(demande.getLongitudePatient());
        interventionDAO.update(intervention);
        return Response.ok(interventionDAO.findAvecConstantes(id)).build();
    }

    // ===================== DELETE (annulation) =====================
    /**
     * Une intervention médicale n'est jamais effacée (traçabilité) :
     * DELETE la passe au statut ANNULEE, libère le lit éventuel et l'ambulance.
     */
    @DELETE
    @Path("/{id}")
    public Response annuler(@PathParam("id") Long id) {
        Intervention intervention = interventionDAO.findAvecConstantes(id);
        if (intervention == null) {
            return ReponsesApi.introuvable("Aucune intervention avec l'identifiant " + id + ".");
        }
        if (intervention.getStatut() == StatutIntervention.ANNULEE) {
            return ReponsesApi.conflit("Cette intervention est deja annulee.");
        }

        // Si un lit est reserve, on le libere d'abord aupres de l'hopital
        if (intervention.getStatut() == StatutIntervention.LIT_RESERVE) {
            try {
                serviceReservation.annuler(id, "Intervention annulee");
            } catch (ExceptionMetier e) {
                // Hopital injoignable : le lit sera libere automatiquement a l'expiration
                System.out.println("PULSAR : " + e.getMessage());
            }
            intervention = interventionDAO.findAvecConstantes(id);
        }

        intervention.setStatut(StatutIntervention.ANNULEE);
        interventionDAO.update(intervention);

        Ambulance ambulance = intervention.getAmbulance();
        ambulance.setStatut(StatutAmbulance.DISPONIBLE);
        ambulanceDAO.update(ambulance);

        return Response.ok(interventionDAO.findAvecConstantes(id)).build();
    }

    // ===================== ORIENTATION (moteur intelligent) =====================

    /**
     * Calcule l'établissement le plus adapté : interroge le réseau, lance le moteur
     * et enregistre la décision. Pas de corps de requête.
     */
    @POST
    @Path("/{id}/orientation")
    @Consumes(MediaType.WILDCARD)
    public Response orienter(@PathParam("id") Long id) {
        Intervention intervention = interventionDAO.findAvecConstantes(id);
        if (intervention == null) {
            return ReponsesApi.introuvable("Aucune intervention avec l'identifiant " + id + ".");
        }
        if (intervention.getStatut() != StatutIntervention.CREEE
                && intervention.getStatut() != StatutIntervention.ORIENTEE) {
            return ReponsesApi.conflit("Orientation impossible : l'intervention est au statut "
                    + intervention.getStatut() + ".");
        }
        if (intervention.getConstantes().isEmpty()) {
            return ReponsesApi.requeteInvalide("Aucune constante vitale : impossible d'evaluer la gravite.");
        }
        return Response.ok(serviceOrientation.orienter(intervention)).build();
    }

    /** Dernière décision d'orientation enregistrée pour cette intervention. */
    @GET
    @Path("/{id}/orientation")
    public Response derniereOrientation(@PathParam("id") Long id) {
        if (interventionDAO.findById(id) == null) {
            return ReponsesApi.introuvable("Aucune intervention avec l'identifiant " + id + ".");
        }
        DecisionOrientation decision = decisionDAO.findDernierePourIntervention(id);
        if (decision == null) {
            return ReponsesApi.introuvable("Aucune orientation n'a encore ete calculee pour cette intervention.");
        }
        return Response.ok(decision).build();
    }

    // ===================== RESERVATION DU LIT (SOAP vers l'hopital) =====================

    /** Réserve un lit dans l'hôpital de la décision validée. Pas de corps de requête. */
    @POST
    @Path("/{id}/reservation")
    @Consumes(MediaType.WILDCARD)
    @Autorise({Role.REGULATEUR})                               // <-- SECURITE : seul le regulateur engage un lit
    public Response reserver(@PathParam("id") Long id) {
        ReservationLit reservation = serviceReservation.reserver(id);
        return Response.status(Response.Status.CREATED).entity(reservation).build();
    }

    /** Annule la réservation active, par exemple ?motif=Patient redirige */
    @DELETE
    @Path("/{id}/reservation")
    @Autorise({Role.REGULATEUR})                               // <-- SECURITE
    public Response annulerReservation(@PathParam("id") Long id,
                                       @QueryParam("motif") @DefaultValue("Annulation par le regulateur") String motif) {
        return Response.ok(serviceReservation.annuler(id, motif)).build();
    }

    /**
     * Arrivée du patient à l'hôpital. Pas de corps de requête.
     * Paramètre facultatif ?dureeReelleMinutes=18 pour simuler la durée réelle du trajet.
     */
    @POST
    @Path("/{id}/arrivee")
    @Consumes(MediaType.WILDCARD)
    public Response confirmerArrivee(@PathParam("id") Long id,
                                     @QueryParam("dureeReelleMinutes") Integer dureeReelleMinutes) {
        if (dureeReelleMinutes != null && (dureeReelleMinutes < 1 || dureeReelleMinutes > 240)) {
            return ReponsesApi.requeteInvalide("dureeReelleMinutes doit etre compris entre 1 et 240.");
        }
        return Response.ok(serviceReservation.confirmerArrivee(id, dureeReelleMinutes)).build();
    }

    /** Historique des réservations, synchronisé avec les hôpitaux. */
    @GET
    @Path("/{id}/reservations")
    public Response reservations(@PathParam("id") Long id) {
        return Response.ok(serviceReservation.synchroniser(id)).build();
    }

    // ===================== Validation =====================
    private String validerDemande(DemandeIntervention demande, boolean creation) {
        if (demande == null) {
            return "Le corps de la requete est vide.";
        }
        if (creation && ReponsesApi.estVide(demande.getImmatriculationAmbulance())) {
            return "immatriculationAmbulance est obligatoire.";
        }
        if (demande.getSuspicion() == null) {
            return "suspicion est obligatoire (AVC, INFARCTUS, POLYTRAUMATISME, DETRESSE_RESPIRATOIRE, "
                    + "ACCOUCHEMENT, URGENCE_PEDIATRIQUE ou AUTRE).";
        }
        if (demande.getAgePatient() < 0 || demande.getAgePatient() > 120) {
            return "agePatient doit etre compris entre 0 et 120.";
        }
        if (demande.getSexe() != null && !demande.getSexe().equals("M") && !demande.getSexe().equals("F")) {
            return "sexe doit valoir M ou F (ou etre absent).";
        }
        if (!ReponsesApi.dansRegionSfax(demande.getLatitudePatient(), demande.getLongitudePatient())) {
            return "La position du patient doit etre dans la region de Sfax.";
        }
        if (creation) {
            if (demande.getConstantes() == null) {
                return "Les constantes vitales initiales sont obligatoires.";
            }
            return validerConstantes(demande.getConstantes());
        }
        return null;
    }

    /** Valeurs physiologiquement possibles : protège le moteur contre les erreurs de saisie. */
    private String validerConstantes(ConstantesVitales c) {
        if (c == null) {
            return "Le corps de la requete est vide.";
        }
        if (c.getFrequenceRespiratoire() < 0 || c.getFrequenceRespiratoire() > 80) {
            return "frequenceRespiratoire doit etre comprise entre 0 et 80 par minute.";
        }
        if (c.getSaturationO2() < 50 || c.getSaturationO2() > 100) {
            return "saturationO2 doit etre comprise entre 50 et 100 %.";
        }
        if (c.getPressionSystolique() < 40 || c.getPressionSystolique() > 300) {
            return "pressionSystolique doit etre comprise entre 40 et 300 mmHg.";
        }
        if (c.getFrequenceCardiaque() < 20 || c.getFrequenceCardiaque() > 250) {
            return "frequenceCardiaque doit etre comprise entre 20 et 250 par minute.";
        }
        if (c.getConscience() == null) {
            return "conscience est obligatoire (ALERTE, CONFUSION, REPONSE_VOIX, REPONSE_DOULEUR ou AUCUNE_REPONSE).";
        }
        if (c.getTemperature() < 30 || c.getTemperature() > 45) {
            return "temperature doit etre comprise entre 30 et 45 degres.";
        }
        if (c.getScoreGlasgow() != null && (c.getScoreGlasgow() < 3 || c.getScoreGlasgow() > 15)) {
            return "scoreGlasgow doit etre compris entre 3 et 15.";
        }
        return null;
    }

    /** Ex : INT-20261202-4F9A */
    private String genererCode() {
        return "INT-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}