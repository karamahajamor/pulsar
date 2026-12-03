package tn.fss.pulsar.plateforme.performance;

import tn.fss.pulsar.commun.xml.AnalyseurBulletin;
import tn.fss.pulsar.plateforme.client.ClientHopital;
import tn.fss.pulsar.plateforme.client.generated.ResultatReservation;
import tn.fss.pulsar.plateforme.client.generated.Specialite;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Test de concurrence sur un nœud hôpital (SOAP).
 * 1) Plus d'ambulances que de lits libres demandent un lit AU MÊME INSTANT :
 *    on vérifie qu'il n'y a jamais deux réservations sur le même lit.
 * 2) La même demande est envoyée 5 fois simultanément :
 *    on vérifie qu'un seul lit est bloqué (idempotence).
 * Les réservations créées sont annulées à la fin.
 */
public class TestConcurrence {

    private static final String ADRESSE = "http://localhost:8081/pulsar/hopital"; // CHU Habib Bourguiba
    private static final String SPECIALITE = "TRAUMATOLOGIE";
    private static final int DEMANDES_EN_TROP = 5;

    public static void main(String[] args) throws Exception {
        List<String> aNettoyer = new ArrayList<>();

        // ---------- 1) Etat initial ----------
        AnalyseurBulletin avant = new AnalyseurBulletin(ClientHopital.pour(ADRESSE).getBulletinCapacite());
        int litsLibres = avant.litsDisponibles(SPECIALITE);
        int nombreDemandes = litsLibres + DEMANDES_EN_TROP;
        System.out.println("==========================================================");
        System.out.println("TEST 1 : " + nombreDemandes + " ambulances demandent un lit en " + SPECIALITE
                + " au meme instant (" + litsLibres + " lits libres)");

        if (litsLibres == 0) {
            System.out.println("Aucun lit libre : relancez le test un peu plus tard ou changez de specialite.");
            return;
        }

        // ---------- 2) Toutes les demandes partent au meme signal ----------
        List<Callable<ResultatReservation>> taches = new ArrayList<>();
        CountDownLatch depart = new CountDownLatch(1);
        for (int i = 0; i < nombreDemandes; i++) {
            String code = "TEST-CONC-" + UUID.randomUUID().toString().substring(0, 8);
            taches.add(() -> {
                depart.await(); // tous les fils attendent le top depart
                return ClientHopital.pour(ADRESSE)
                        .preReserverLit(code, Specialite.valueOf(SPECIALITE), 5, 10);
            });
        }
        List<ResultatReservation> resultats = lancerEnMemeTemps(taches, depart);

        // ---------- 3) Analyse ----------
        int succes = 0;
        int refus = 0;
        Set<String> litsAttribues = new HashSet<>();
        for (ResultatReservation r : resultats) {
            if (r.isSucces()) {
                succes++;
                litsAttribues.add(r.getNumeroLit());
                aNettoyer.add(r.getNumeroReservation());
            } else {
                refus++;
            }
        }
        System.out.println("  Reservations accordees : " + succes);
        System.out.println("  Demandes refusees      : " + refus + " (AUCUN_LIT_LIBRE ou CONFLIT)");
        System.out.println("  Lits differents        : " + litsAttribues.size() + " " + litsAttribues);
        boolean coherent = litsAttribues.size() == succes && succes <= litsLibres;
        System.out.println("  Verdict : " + (coherent
                ? "OK - aucune double reservation, jamais plus de reservations que de lits libres"
                : "PROBLEME - incoherence detectee"));

        // ---------- 4) Idempotence : la meme demande 5 fois en meme temps ----------
        System.out.println("==========================================================");
        System.out.println("TEST 2 : la meme demande envoyee 5 fois simultanement (idempotence)");
        String codeUnique = "TEST-IDEM-" + UUID.randomUUID().toString().substring(0, 8);
        List<Callable<ResultatReservation>> repetitions = new ArrayList<>();
        CountDownLatch depart2 = new CountDownLatch(1);
        for (int i = 0; i < 5; i++) {
            repetitions.add(() -> {
                depart2.await();
                return ClientHopital.pour(ADRESSE)
                        .preReserverLit(codeUnique, Specialite.valueOf(SPECIALITE), 5, 10);
            });
        }
        List<ResultatReservation> resultats2 = lancerEnMemeTemps(repetitions, depart2);
        Set<String> numeros = new HashSet<>();
        for (ResultatReservation r : resultats2) {
            System.out.println("  -> " + r.getCode() + " " + r.getNumeroReservation());
            if (r.getNumeroReservation() != null) {
                numeros.add(r.getNumeroReservation());
            }
        }
        aNettoyer.addAll(numeros);
        System.out.println("  Verdict : " + (numeros.size() == 1
                ? "OK - une seule reservation pour 5 demandes identiques"
                : "PROBLEME - " + numeros.size() + " reservations differentes"));

        // ---------- 5) Nettoyage ----------
        System.out.println("==========================================================");
        for (String numero : aNettoyer) {
            ClientHopital.pour(ADRESSE).annulerReservation(numero, "Nettoyage test de concurrence");
        }
        System.out.println("Nettoyage : " + aNettoyer.size() + " reservation(s) de test annulee(s), lits liberes.");
    }

    private static List<ResultatReservation> lancerEnMemeTemps(List<Callable<ResultatReservation>> taches,
                                                               CountDownLatch depart) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(taches.size());
        List<Future<ResultatReservation>> futurs = new ArrayList<>();
        for (Callable<ResultatReservation> tache : taches) {
            futurs.add(pool.submit(tache));
        }
        Thread.sleep(300);   // laisse le temps a tous les fils d'etre prets
        long debut = System.currentTimeMillis();
        depart.countDown();  // TOP DEPART : toutes les demandes partent ensemble
        List<ResultatReservation> resultats = new ArrayList<>();
        for (Future<ResultatReservation> futur : futurs) {
            resultats.add(futur.get(30, TimeUnit.SECONDS));
        }
        System.out.println("  (" + taches.size() + " demandes traitees en "
                + (System.currentTimeMillis() - debut) + " ms)");
        pool.shutdown();
        return resultats;
    }
}