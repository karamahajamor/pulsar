package tn.fss.pulsar.plateforme.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Une seule EntityManagerFactory pour toute l'application web,
 * créée au démarrage de Tomcat et fermée à son arrêt.
 */
public final class GestionnaireJpa {

    private static EntityManagerFactory emf;

    private GestionnaireJpa() {
    }

    public static synchronized void initialiser() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("PlateformePU");
        }
    }

    public static EntityManager getEntityManager() {
        if (emf == null) {
            throw new IllegalStateException("JPA n'est pas initialise");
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