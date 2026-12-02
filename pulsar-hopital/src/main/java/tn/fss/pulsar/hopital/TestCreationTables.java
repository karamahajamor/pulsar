package tn.fss.pulsar.hopital;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Vérifie la connexion à MySQL et laisse Hibernate créer les tables.
 */
public class TestCreationTables {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("HopitalPU");
        System.out.println("Connexion reussie : tables creees ou mises a jour dans pulsar_hopital_hb");
        emf.close();
    }
}