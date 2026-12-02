package tn.fss.pulsar.hopital.serveur;

import jakarta.xml.ws.Endpoint;
import tn.fss.pulsar.hopital.config.InitialisationDonnees;
import tn.fss.pulsar.hopital.config.ProfilHopital;
import tn.fss.pulsar.hopital.dao.GestionnaireJpa;
import tn.fss.pulsar.hopital.service.ServiceCapaciteHopitalImpl;
import tn.fss.pulsar.hopital.service.ServiceReservation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Démarre un nœud hôpital : base de données + service SOAP + libération des réservations expirées.
 * Argument : CHU-HB (par défaut), CHU-HC ou CLIN-SC.
 */
public class ServeurHopital {

    public static void main(String[] args) {
        ProfilHopital profil = args.length > 0 ? ProfilHopital.depuisCode(args[0]) : ProfilHopital.CHU_HB;

        // 1) Base de donnees de cet hopital
        GestionnaireJpa.initialiser(profil);
        InitialisationDonnees.initialiserSiVide(profil);

        // 2) Publication du service SOAP, avec 10 fils d'execution pour traiter
        //    plusieurs demandes en parallele
        String adresse = "http://localhost:" + profil.getPort() + "/pulsar/hopital";
        ExecutorService poolRequetes = Executors.newFixedThreadPool(10);
        Endpoint endpoint = Endpoint.create(new ServiceCapaciteHopitalImpl(profil));
        endpoint.setExecutor(poolRequetes);
        endpoint.publish(adresse);

        // 3) Toutes les 30 secondes : liberation des lits dont la reservation a expire
        ServiceReservation serviceReservation = new ServiceReservation(profil);
        ScheduledExecutorService planificateur = Executors.newSingleThreadScheduledExecutor();
        planificateur.scheduleAtFixedRate(() -> {
            try {
                int liberes = serviceReservation.libererReservationsExpirees();
                if (liberes > 0) {
                    System.out.println(liberes + " reservation(s) expiree(s) : lit(s) libere(s).");
                }
            } catch (Exception e) {
                System.err.println("Erreur lors de la liberation des reservations : " + e.getMessage());
            }
        }, 30, 30, TimeUnit.SECONDS);

        // 4) Arret propre
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Arret de " + profil.getNom() + "...");
            planificateur.shutdownNow();
            endpoint.stop();
            poolRequetes.shutdownNow();
            GestionnaireJpa.fermer();
        }));

        System.out.println("==========================================================");
        System.out.println(" " + profil.getNom() + " (" + profil.getCode() + ") est en ligne");
        System.out.println(" Service SOAP : " + adresse);
        System.out.println(" WSDL         : " + adresse + "?wsdl");
        System.out.println("==========================================================");
    }
}