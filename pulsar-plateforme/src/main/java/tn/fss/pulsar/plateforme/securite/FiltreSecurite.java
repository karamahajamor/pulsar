package tn.fss.pulsar.plateforme.securite;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import tn.fss.pulsar.plateforme.rest.ReponsesApi;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Exécuté avant chaque ressource REST :
 * 401 si l'utilisateur n'est pas connecté, 403 si son rôle n'est pas autorisé.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltreSecurite implements ContainerRequestFilter {

    public static final String PROPRIETE_SESSION = "pulsar.session";

    @Context
    private ResourceInfo ressource;

    @Override
    public void filter(ContainerRequestContext requete) {
        Autorise regle = regleApplicable();
        if (regle == null) {
            return; // ressource publique
        }

        Session session = GestionnaireSessions.trouver(extraireJeton(requete));
        if (session == null) {
            requete.abortWith(ReponsesApi.erreur(401, "Authentification requise : veuillez vous connecter."));
            return;
        }
        requete.setProperty(PROPRIETE_SESSION, session);

        if (!Arrays.asList(regle.value()).contains(session.role())) {
            requete.abortWith(ReponsesApi.erreur(403, "Acces refuse : le role " + session.role()
                    + " ne permet pas cette action."));
        }
    }

    private Autorise regleApplicable() {
        Method methode = ressource.getResourceMethod();
        if (methode != null && methode.isAnnotationPresent(Autorise.class)) {
            return methode.getAnnotation(Autorise.class);
        }
        Class<?> classe = ressource.getResourceClass();
        return classe != null ? classe.getAnnotation(Autorise.class) : null;
    }

    public static String extraireJeton(ContainerRequestContext requete) {
        String entete = requete.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (entete != null && entete.startsWith("Bearer ")) {
            return entete.substring(7).trim();
        }
        return null;
    }
}