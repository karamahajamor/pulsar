package tn.fss.pulsar.plateforme.rest;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.pulsar.plateforme.dao.HopitalDAO;
import tn.fss.pulsar.plateforme.model.Hopital;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- NOUVEAU
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- NOUVEAU

import java.net.URI;
import java.util.List;
import java.util.Set;

@Path("/hopitaux")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.HOPITAL, Role.ADMIN})   // <-- NOUVEAU : consultation pour tous
public class HopitalRest {

    private static final Set<String> TYPES_VALIDES = Set.of("CHU", "HOPITAL_REGIONAL", "CLINIQUE_PRIVEE");

    private final HopitalDAO dao = new HopitalDAO();

    // ===================== READ =====================
    @GET
    public List<Hopital> lister() {
        return dao.findAll();
    }

    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        Hopital hopital = dao.findById(id);
        if (hopital == null) {
            return ReponsesApi.introuvable("Aucun hopital avec l'identifiant " + id + ".");
        }
        return Response.ok(hopital).build();
    }

    // ===================== CREATE =====================
    @POST
    @Autorise({Role.ADMIN})                                    // <-- NOUVEAU : seul l'administrateur
    public Response creer(Hopital hopital, @Context UriInfo uriInfo) {
        String erreur = valider(hopital);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        if (dao.findByCode(hopital.getCode()) != null) {
            return ReponsesApi.conflit("Un hopital avec le code " + hopital.getCode() + " existe deja.");
        }
        hopital.setId(null);
        dao.save(hopital);
        URI adresse = uriInfo.getAbsolutePathBuilder().path(String.valueOf(hopital.getId())).build();
        return Response.created(adresse).entity(hopital).build();
    }

    // ===================== UPDATE =====================
    @PUT
    @Path("/{id}")
    @Autorise({Role.ADMIN})                                    // <-- NOUVEAU : seul l'administrateur
    public Response modifier(@PathParam("id") Long id, Hopital donnees) {
        Hopital existant = dao.findById(id);
        if (existant == null) {
            return ReponsesApi.introuvable("Aucun hopital avec l'identifiant " + id + ".");
        }
        String erreur = valider(donnees);
        if (erreur != null) {
            return ReponsesApi.requeteInvalide(erreur);
        }
        Hopital memeCode = dao.findByCode(donnees.getCode());
        if (memeCode != null && !memeCode.getId().equals(id)) {
            return ReponsesApi.conflit("Le code " + donnees.getCode() + " est deja utilise par un autre hopital.");
        }
        existant.setCode(donnees.getCode());
        existant.setNom(donnees.getNom());
        existant.setType(donnees.getType());
        existant.setLatitude(donnees.getLatitude());
        existant.setLongitude(donnees.getLongitude());
        existant.setUrlService(donnees.getUrlService());
        existant.setActif(donnees.isActif());
        return Response.ok(dao.update(existant)).build();
    }

    // ===================== DELETE =====================
    @DELETE
    @Path("/{id}")
    @Autorise({Role.ADMIN})                                    // <-- NOUVEAU : seul l'administrateur
    public Response supprimer(@PathParam("id") Long id) {
        if (dao.findById(id) == null) {
            return ReponsesApi.introuvable("Aucun hopital avec l'identifiant " + id + ".");
        }
        try {
            dao.delete(id);
        } catch (PersistenceException e) {
            return ReponsesApi.conflit("Cet hopital est lie a des interventions : desactivez-le (actif = false) "
                    + "au lieu de le supprimer, pour conserver l'historique.");
        }
        return Response.noContent().build();
    }

    // ===================== Validation =====================
    private String valider(Hopital hopital) {
        if (hopital == null) {
            return "Le corps de la requete est vide.";
        }
        if (ReponsesApi.estVide(hopital.getCode()) || !hopital.getCode().matches("[A-Z]{2,6}(-[A-Z]{2,6})?")) {
            return "code obligatoire, en majuscules, au format CHU-HB.";
        }
        if (ReponsesApi.estVide(hopital.getNom()) || hopital.getNom().length() < 3) {
            return "nom obligatoire (3 caracteres minimum).";
        }
        if (hopital.getType() == null || !TYPES_VALIDES.contains(hopital.getType())) {
            return "type doit valoir CHU, HOPITAL_REGIONAL ou CLINIQUE_PRIVEE.";
        }
        if (!ReponsesApi.dansRegionSfax(hopital.getLatitude(), hopital.getLongitude())) {
            return "L'etablissement doit etre situe dans la region de Sfax "
                    + "(latitude 34.0 a 35.5, longitude 10.0 a 11.5).";
        }
        if (ReponsesApi.estVide(hopital.getUrlService()) || !hopital.getUrlService().startsWith("http")) {
            return "urlService doit etre une adresse http valide.";
        }
        return null;
    }
}