package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.pulsar.plateforme.dao.UtilisateurDAO;
import tn.fss.pulsar.plateforme.model.Role;
import tn.fss.pulsar.plateforme.model.Utilisateur;
import tn.fss.pulsar.plateforme.rest.dto.DemandeConnexion;
import tn.fss.pulsar.plateforme.securite.Autorise;
import tn.fss.pulsar.plateforme.securite.FiltreSecurite;
import tn.fss.pulsar.plateforme.securite.GestionnaireSessions;
import tn.fss.pulsar.plateforme.securite.MotDePasse;
import tn.fss.pulsar.plateforme.securite.Session;

import java.util.LinkedHashMap;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthRest {

    private final UtilisateurDAO dao = new UtilisateurDAO();

    /** Connexion : publique (pas d'annotation @Autorise). */
    @POST
    @Path("/connexion")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response connexion(DemandeConnexion demande) {
        if (demande == null || ReponsesApi.estVide(demande.getIdentifiant())
                || ReponsesApi.estVide(demande.getMotDePasse())) {
            return ReponsesApi.requeteInvalide("Identifiant et mot de passe obligatoires.");
        }
        Utilisateur utilisateur = dao.findByIdentifiant(demande.getIdentifiant().trim());
        // Même message dans tous les cas d'échec : on ne révèle pas si l'identifiant existe
        if (utilisateur == null || !utilisateur.isActif()
                || !MotDePasse.verifier(demande.getMotDePasse(), utilisateur.getMotDePasseHache())) {
            return ReponsesApi.erreur(401, "Identifiant ou mot de passe incorrect.");
        }
        return Response.ok(decrire(GestionnaireSessions.ouvrir(utilisateur))).build();
    }

    @POST
    @Path("/deconnexion")
    @Consumes(MediaType.WILDCARD)
    @Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.HOPITAL, Role.ADMIN})
    public Response deconnexion(@Context ContainerRequestContext requete) {
        GestionnaireSessions.fermer(FiltreSecurite.extraireJeton(requete));
        return Response.noContent().build();
    }

    @GET
    @Path("/moi")
    @Autorise({Role.REGULATEUR, Role.AMBULANCIER, Role.HOPITAL, Role.ADMIN})
    public Response moi(@Context ContainerRequestContext requete) {
        Session session = (Session) requete.getProperty(FiltreSecurite.PROPRIETE_SESSION);
        return Response.ok(decrire(session)).build();
    }

    private Map<String, Object> decrire(Session session) {
        Map<String, Object> resultat = new LinkedHashMap<>();
        resultat.put("jeton", session.jeton());
        resultat.put("identifiant", session.identifiant());
        resultat.put("nomComplet", session.nomComplet());
        resultat.put("role", session.role());
        resultat.put("codeHopital", session.codeHopital());
        resultat.put("expiration", session.expiration().toString());
        return resultat;
    }
}