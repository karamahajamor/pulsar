package tn.fss.pulsar.hopital.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import tn.fss.pulsar.hopital.config.ProfilHopital;

import java.util.HashMap;
import java.util.Map;

/**
 * Crée une seule EntityManagerFactory par programme,
 * connectée à la base de l'hôpital choisi.
 */
public final class GestionnaireJpa {

    private static EntityManagerFactory emf;

    private GestionnaireJpa() {
    }

    public static synchronized void initialiser(ProfilHopital profil) {
        if (emf != null) {
            throw new IllegalStateException("JPA est deja initialise");
        }
        // On remplace l'URL du persistence.xml par celle de la base de cet hopital
        Map<String, Object> proprietes = new HashMap<>();
        proprietes.put("jakarta.persistence.jdbc.url", profil.getUrlJdbc());
        proprietes.put("hibernate.show_sql", "false");
        emf = Persistence.createEntityManagerFactory("HopitalPU", proprietes);
    }

    public static EntityManager getEntityManager() {
        if (emf == null) {
            throw new IllegalStateException("Appeler GestionnaireJpa.initialiser() avant d'utiliser la base");
        }
        return emf.createEntityManager();
    }

    public static synchronized void fermer() {
        if (emf != null) {
            emf.close();
            emf = null;
        }
    }
}