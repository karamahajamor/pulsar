package tn.fss.pulsar.plateforme.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.fss.pulsar.plateforme.dao.GestionnaireJpa;
import tn.fss.pulsar.plateforme.reseau.CollecteurCapacites;
import tn.fss.pulsar.plateforme.client.ClientHopital;
import tn.fss.pulsar.plateforme.moteur.ApprentissageTrafic;
/**
 * Appelé par Tomcat au démarrage et à l'arrêt de l'application :
 * ouvre et ferme proprement la connexion JPA.
 */
@WebListener
public class DemarragePlateforme implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evenement) {
        System.out.println("PULSAR : demarrage de la plateforme...");
        GestionnaireJpa.initialiser();
        InitialisationDonneesPlateforme.initialiserSiVide();
        try {
            ApprentissageTrafic.charger();
        } catch (RuntimeException e) {
            // L'apprentissage est un bonus : on demarre quand meme avec les estimations theoriques
            System.err.println("PULSAR : apprentissage non charge (" + e.getMessage() + ")");
        }
        // Prechauffage du client SOAP en arriere-plan, sans ralentir le demarrage
        Thread prechauffage = new Thread(() -> {
            long debut = System.currentTimeMillis();
            ClientHopital.prechauffer();
            try {
                // Une interrogation complete initialise toute la chaine : SOAP, HTTP, XSD, XPath, JPA
                CollecteurCapacites.interrogerReseau();
            } catch (Exception e) {
                System.out.println("PULSAR : prechauffage partiel (" + e.getMessage() + ")");
            }
            System.out.println("PULSAR : prechauffage termine en " + (System.currentTimeMillis() - debut)
                    + " ms, la plateforme repond maintenant a pleine vitesse.");
        }, "pulsar-prechauffage");
        prechauffage.setDaemon(true);
        prechauffage.start();

        System.out.println("PULSAR : plateforme prete.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evenement) {
        CollecteurCapacites.arreter();
        GestionnaireJpa.fermer();
        System.out.println("PULSAR : plateforme arretee, connexions fermees.");
    }
}