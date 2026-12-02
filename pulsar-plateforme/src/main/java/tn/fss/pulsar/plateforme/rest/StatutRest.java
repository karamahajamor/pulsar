package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Indique si la plateforme est en ligne.
 * Sert à vérifier la chaîne complète : client -> Tomcat -> Jersey -> ressource.
 */
@Path("/statut")
public class StatutRest {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStatut() {
        Map<String, Object> statut = new LinkedHashMap<>();
        statut.put("application", "PULSAR");
        statut.put("description", "Plateforme d'Urgence pour la Localisation et la Selection Automatique des Ressources hospitalieres");
        statut.put("version", "1.0");
        statut.put("statut", "EN_LIGNE");
        statut.put("horodatage", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        statut.put("java", System.getProperty("java.version"));
        return Response.ok(statut).build();
    }
}