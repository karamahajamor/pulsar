package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.pulsar.plateforme.client.ClientHopital;
import tn.fss.pulsar.plateforme.dao.HopitalDAO;
import tn.fss.pulsar.plateforme.model.Hopital;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- SECURITE
import tn.fss.pulsar.plateforme.reseau.CollecteurCapacites;
import tn.fss.pulsar.plateforme.reseau.EtatReseau;
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- SECURITE

/**
 * État du réseau hospitalier, obtenu en interrogeant les hôpitaux en SOAP.
 */
@Path("/reseau")
@Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.HOPITAL, Role.ADMIN})   // <-- SECURITE
public class ReseauRest {

    /** Interroge tous les hôpitaux en parallèle et renvoie la vue d'ensemble. */
    @GET
    @Path("/capacites")
    @Produces(MediaType.APPLICATION_JSON)
    public EtatReseau capacites() {
        return CollecteurCapacites.interrogerReseau();
    }

    /** Renvoie le bulletin XML brut d'un hôpital, tel qu'il est transmis en SOAP. */
    @GET
    @Path("/hopitaux/{code}/bulletin")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response bulletin(@PathParam("code") String code) {
        Hopital hopital = new HopitalDAO().findByCode(code);
        if (hopital == null) {
            return ReponsesApi.introuvable("Aucun hopital avec le code " + code + ".");
        }
        try {
            String xml = ClientHopital.pour(hopital.getUrlService()).getBulletinCapacite();
            return Response.ok(xml, MediaType.APPLICATION_XML).build();
        } catch (Exception e) {
            return ReponsesApi.erreur(503, "L'hopital " + code + " est injoignable pour le moment.");
        }
    }
}