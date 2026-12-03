package tn.fss.pulsar.plateforme.rest;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.pulsar.plateforme.dao.AmbulanceDAO;
import tn.fss.pulsar.plateforme.model.Ambulance;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- SECURITE
import tn.fss.pulsar.plateforme.model.StatutAmbulance;
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- SECURITE

import java.net.URI;
import java.util.List;

@Path("/ambulances")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.HOPITAL, Role.ADMIN})   // <-- SECURITE : consultation pour tous
public class AmbulanceRest {

    private final AmbulanceDAO dao = new AmbulanceDAO();

    @GET
    public List<Ambulance> lister() {
        return dao.findAll();
    }

    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        Ambulance ambulance = dao.findById(id);
        if (ambulance == null) {
            return ReponsesApi.introuvable("Aucune ambulance avec l'identifiant " + id + ".");
        }
        return Response.ok(ambulance).build();
    }

    @POST
    @Autorise({Role.ADMIN, Role.REGULATEUR})                   // <-- SECURITE : gestion de la flotte
    public Response creer(Ambulance ambulance, @Context UriInfo uriInfo) {
        String erreur = valider(ambulance);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        if (dao.findByImmatriculation(ambulance.getImmatriculation()) != null) {
            return ReponsesApi.conflit("L'ambulance " + ambulance.getImmatriculation() + " existe deja.");
        }
        ambulance.setId(null);
        if (ambulance.getStatut() == null) {
            ambulance.setStatut(StatutAmbulance.DISPONIBLE);
        }
        dao.save(ambulance);
        URI adresse = uriInfo.getAbsolutePathBuilder().path(String.valueOf(ambulance.getId())).build();
        return Response.created(adresse).entity(ambulance).build();
    }

    @PUT
    @Path("/{id}")
    @Autorise({Role.ADMIN, Role.REGULATEUR})                   // <-- SECURITE
    public Response modifier(@PathParam("id") Long id, Ambulance donnees) {
        Ambulance existante = dao.findById(id);
        if (existante == null) {
            return ReponsesApi.introuvable("Aucune ambulance avec l'identifiant " + id + ".");
        }
        String erreur = valider(donnees);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        Ambulance memeImmatriculation = dao.findByImmatriculation(donnees.getImmatriculation());
        if (memeImmatriculation != null && !memeImmatriculation.getId().equals(id)) {
            return ReponsesApi.conflit("L'immatriculation " + donnees.getImmatriculation() + " est deja utilisee.");
        }
        existante.setImmatriculation(donnees.getImmatriculation());
        existante.setLatitude(donnees.getLatitude());
        existante.setLongitude(donnees.getLongitude());
        if (donnees.getStatut() != null) {
            existante.setStatut(donnees.getStatut());
        }
        return Response.ok(dao.update(existante)).build();
    }

    @DELETE
    @Path("/{id}")
    @Autorise({Role.ADMIN, Role.REGULATEUR})                   // <-- SECURITE
    public Response supprimer(@PathParam("id") Long id) {
        if (dao.findById(id) == null) {
            return ReponsesApi.introuvable("Aucune ambulance avec l'identifiant " + id + ".");
        }
        try {
            dao.delete(id);
        } catch (PersistenceException e) {
            return ReponsesApi.conflit("Cette ambulance est liee a des interventions : passez-la HORS_SERVICE "
                    + "au lieu de la supprimer.");
        }
        return Response.noContent().build();
    }

    private String valider(Ambulance ambulance) {
        if (ambulance == null) {
            return "Le corps de la requete est vide.";
        }
        if (ReponsesApi.estVide(ambulance.getImmatriculation())
                || !ambulance.getImmatriculation().matches("[A-Z]{3,8}-[A-Z]{3}-[0-9]{2}")) {
            return "immatriculation obligatoire, au format SAMU-SFX-01.";
        }
        if (!ReponsesApi.dansRegionSfax(ambulance.getLatitude(), ambulance.getLongitude())) {
            return "La position de l'ambulance doit etre dans la region de Sfax.";
        }
        return null;
    }
}