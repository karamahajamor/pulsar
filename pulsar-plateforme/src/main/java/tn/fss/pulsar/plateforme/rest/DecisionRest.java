package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.pulsar.plateforme.dao.DecisionOrientationDAO;
import tn.fss.pulsar.plateforme.model.DecisionOrientation;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- SECURITE
import tn.fss.pulsar.plateforme.model.StatutIntervention;
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- SECURITE

import java.time.LocalDateTime;

/**
 * Décisions du moteur et leur validation par le médecin régulateur.
 */
@Path("/decisions")
@Produces(MediaType.APPLICATION_JSON)
@Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.ADMIN})     // <-- SECURITE : consultation
public class DecisionRest {

    private final DecisionOrientationDAO dao = new DecisionOrientationDAO();

    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        DecisionOrientation decision = dao.findById(id);
        if (decision == null) {
            return ReponsesApi.introuvable("Aucune decision avec l'identifiant " + id + ".");
        }
        return Response.ok(decision).build();
    }

    /** Le médecin régulateur valide la recommandation du moteur. Pas de corps de requête. */
    @PUT
    @Path("/{id}/validation")
    @Consumes(MediaType.WILDCARD)
    @Autorise({Role.REGULATEUR})                               // <-- SECURITE : seul un medecin regulateur valide
    public Response valider(@PathParam("id") Long id) {
        DecisionOrientation decision = dao.findById(id);
        if (decision == null) {
            return ReponsesApi.introuvable("Aucune decision avec l'identifiant " + id + ".");
        }
        if (decision.isValideeParRegulateur()) {
            return ReponsesApi.conflit("Cette decision est deja validee.");
        }
        if (decision.getHopitalChoisi() == null) {
            return ReponsesApi.conflit("Aucun etablissement a valider dans cette decision.");
        }
        if (decision.getIntervention().getStatut() != StatutIntervention.ORIENTEE) {
            return ReponsesApi.conflit("L'intervention est au statut " + decision.getIntervention().getStatut()
                    + " : validation impossible.");
        }
        // Seule la decision la plus recente peut etre validee (l'etat du patient ou du reseau a pu changer)
        DecisionOrientation derniere = dao.findDernierePourIntervention(decision.getIntervention().getId());
        if (!derniere.getId().equals(decision.getId())) {
            return ReponsesApi.conflit("Decision perimee : une orientation plus recente existe (decision n "
                    + derniere.getId() + ").");
        }
        decision.setValideeParRegulateur(true);
        decision.setDateValidation(LocalDateTime.now());
        return Response.ok(dao.update(decision)).build();
    }
}