package tn.fss.pulsar.plateforme.rest;
import tn.fss.pulsar.plateforme.service.ExceptionMetier;
import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Intercepte toutes les exceptions de l'API et les transforme en réponse JSON propre.
 * Le client ne voit jamais de page d'erreur HTML ni de trace Java.
 */
@Provider
public class GestionnaireErreurs implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof ExceptionMetier metier) {
            return ReponsesApi.erreur(metier.getCodeHttp(), metier.getMessage());
        }
        if (estErreurJson(exception)) {
            return ReponsesApi.requeteInvalide(
                    "Corps JSON invalide : verifier la syntaxe et les valeurs (par exemple une suspicion inconnue).");
        }
        if (exception instanceof WebApplicationException wae) {
            // Erreurs HTTP prevues par JAX-RS (404 adresse inconnue, 405 methode non autorisee...)
            return ReponsesApi.erreur(wae.getResponse().getStatus(), wae.getMessage());
        }
        // Erreur inattendue : trace complete dans la console du serveur, message neutre pour le client
        exception.printStackTrace();
        return ReponsesApi.erreur(500, "Erreur interne de la plateforme.");
    }

    private boolean estErreurJson(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof JsonbException || cause instanceof ProcessingException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}