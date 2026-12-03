package tn.fss.pulsar.plateforme.securite;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import tn.fss.pulsar.plateforme.dao.JournalAuditDAO;
import tn.fss.pulsar.plateforme.model.JournalAudit;

import java.time.LocalDateTime;

/**
 * Journal d'audit : chaque requête qui modifie des données (POST, PUT, DELETE)
 * est enregistrée avec son auteur, son résultat et sa durée. Les consultations (GET) ne sont pas tracées.
 */
@Provider
@Priority(Priorities.USER)
public class FiltreAudit implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String PROPRIETE_DEBUT = "pulsar.debut";
    private static final JournalAuditDAO DAO = new JournalAuditDAO();

    @Override
    public void filter(ContainerRequestContext requete) {
        requete.setProperty(PROPRIETE_DEBUT, System.currentTimeMillis());
    }

    @Override
    public void filter(ContainerRequestContext requete, ContainerResponseContext reponse) {
        String methode = requete.getMethod();
        if ("GET".equals(methode) || "HEAD".equals(methode) || "OPTIONS".equals(methode)) {
            return;
        }
        Object debut = requete.getProperty(PROPRIETE_DEBUT);
        Session session = (Session) requete.getProperty(FiltreSecurite.PROPRIETE_SESSION);

        JournalAudit ligne = new JournalAudit();
        ligne.setDateAction(LocalDateTime.now());
        ligne.setIdentifiant(session != null ? session.identifiant() : "anonyme");
        ligne.setRole(session != null ? session.role().name() : null);
        ligne.setMethode(methode);
        String chemin = "/" + requete.getUriInfo().getPath();
        ligne.setChemin(chemin.length() > 255 ? chemin.substring(0, 255) : chemin);
        ligne.setStatutHttp(reponse.getStatus());
        ligne.setDureeMs(debut instanceof Long d ? System.currentTimeMillis() - d : -1);
        try {
            DAO.save(ligne);
        } catch (RuntimeException e) {
            System.err.println("PULSAR : audit non enregistre (" + e.getMessage() + ")");
        }
    }
}