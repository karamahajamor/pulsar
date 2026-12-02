package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Format unique des réponses d'erreur de l'API :
 * { "statut": 404, "erreur": "Not Found", "message": "...", "horodatage": "..." }
 */
public final class ReponsesApi {

    private ReponsesApi() {
    }

    public static Response erreur(int codeHttp, String message) {
        Response.Status statut = Response.Status.fromStatusCode(codeHttp);
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", codeHttp);
        corps.put("erreur", statut != null ? statut.getReasonPhrase() : "Erreur");
        corps.put("message", message);
        corps.put("horodatage", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return Response.status(codeHttp).entity(corps).type(MediaType.APPLICATION_JSON).build();
    }

    public static Response requeteInvalide(String message) {
        return erreur(400, message);
    }

    public static Response introuvable(String message) {
        return erreur(404, message);
    }

    public static Response conflit(String message) {
        return erreur(409, message);
    }

    public static boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }

    public static boolean dansRegionSfax(double latitude, double longitude) {
        return latitude >= 34.0 && latitude <= 35.5 && longitude >= 10.0 && longitude <= 11.5;
    }
}