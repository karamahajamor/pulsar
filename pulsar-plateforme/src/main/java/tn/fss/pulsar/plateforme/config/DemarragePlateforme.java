package tn.fss.pulsar.plateforme.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.fss.pulsar.plateforme.dao.GestionnaireJpa;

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
        System.out.println("PULSAR : plateforme prete.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evenement) {
        GestionnaireJpa.fermer();
        System.out.println("PULSAR : plateforme arretee, connexions fermees.");
    }
}