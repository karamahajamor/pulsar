package tn.fss.pulsar.plateforme.reseau;

import tn.fss.pulsar.commun.xml.AnalyseurBulletin;
import tn.fss.pulsar.commun.xml.ResultatValidation;
import tn.fss.pulsar.commun.xml.ValidateurBulletin;
import tn.fss.pulsar.plateforme.client.ClientHopital;
import tn.fss.pulsar.plateforme.dao.HopitalDAO;
import tn.fss.pulsar.plateforme.model.Hopital;
import tn.fss.pulsar.plateforme.model.StatutConnexion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Interroge tous les hôpitaux actifs EN PARALLÈLE, puis contrôle chaque bulletin reçu
 * (XSD, cohérence XPath, identité, fraîcheur).
 */
public final class CollecteurCapacites {

    /** Temps maximal pour interroger tout le réseau */
    private static final long DELAI_GLOBAL_MS = 5000;

    /** Au-delà, un bulletin n'est plus considéré comme fiable */
    private static final int AGE_MAXIMAL_BULLETIN_MINUTES = 5;

    /** Fils d'exécution dédiés aux appels SOAP (fils "démons" : ils ne bloquent jamais l'arrêt de Tomcat) */
    private static final ExecutorService POOL = Executors.newFixedThreadPool(8, tache -> {
        Thread fil = new Thread(tache, "pulsar-collecte");
        fil.setDaemon(true);
        return fil;
    });

    /** Le schéma XSD est chargé une seule fois et partagé entre tous les appels */
    private static final ValidateurBulletin VALIDATEUR = new ValidateurBulletin();

    private CollecteurCapacites() {
    }

    public static EtatReseau interrogerReseau() {
        long debut = System.currentTimeMillis();
        HopitalDAO hopitalDAO = new HopitalDAO();
        List<Hopital> hopitaux = hopitalDAO.findActifs();

        // Une tache par hopital
        List<Callable<EtatHopital>> taches = new ArrayList<>();
        for (Hopital hopital : hopitaux) {
            taches.add(() -> interroger(hopital));
        }

        // Lancement de toutes les taches en meme temps, avec un delai global
        List<EtatHopital> etats = new ArrayList<>();
        try {
            List<Future<EtatHopital>> resultats = POOL.invokeAll(taches, DELAI_GLOBAL_MS, TimeUnit.MILLISECONDS);
            for (int i = 0; i < resultats.size(); i++) {
                try {
                    etats.add(resultats.get(i).get());
                } catch (CancellationException | ExecutionException e) {
                    etats.add(EtatHopital.horsLigne(hopitaux.get(i),
                            "Aucune reponse dans le delai global de " + DELAI_GLOBAL_MS + " ms.", DELAI_GLOBAL_MS));
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Mise a jour de l'etat de connexion de chaque hopital en base
        for (int i = 0; i < etats.size(); i++) {
            mettreAJourConnexion(hopitalDAO, hopitaux.get(i), etats.get(i));
        }

        return new EtatReseau(etats, System.currentTimeMillis() - debut);
    }

    /** Interroge UN hôpital puis contrôle son bulletin. Exécuté dans un fil du POOL. */
    private static EtatHopital interroger(Hopital hopital) {
        long debut = System.currentTimeMillis();
        String xml;
        try {
            xml = ClientHopital.pour(hopital.getUrlService()).getBulletinCapacite();
        } catch (Exception e) {
            return EtatHopital.horsLigne(hopital,
                    "Service SOAP injoignable (" + e.getClass().getSimpleName() + ").",
                    System.currentTimeMillis() - debut);
        }
        long duree = System.currentTimeMillis() - debut;

        // 1) Conformite au contrat XSD
        ResultatValidation validation = VALIDATEUR.valider(xml);
        if (!validation.valide()) {
            return EtatHopital.rejete(hopital, "BULLETIN_INVALIDE",
                    "Bulletin non conforme au XSD : " + validation.erreurs(), duree);
        }

        // 2) Coherence des chiffres (XPath)
        AnalyseurBulletin analyse = new AnalyseurBulletin(xml);
        if (!analyse.estCoherent()) {
            return EtatHopital.rejete(hopital, "BULLETIN_INCOHERENT",
                    "Lits libres + reserves > lits total pour " + analyse.servicesIncoherents(), duree);
        }

        // 3) Le bulletin vient-il bien de l'hopital interroge ?
        if (!hopital.getCode().equals(analyse.codeHopital())) {
            return EtatHopital.rejete(hopital, "BULLETIN_INVALIDE",
                    "Le bulletin annonce le code " + analyse.codeHopital()
                            + " au lieu de " + hopital.getCode() + ".", duree);
        }

        // 4) Extraction des informations (et controle de fraicheur)
        return EtatHopital.depuisBulletin(hopital, analyse, duree, AGE_MAXIMAL_BULLETIN_MINUTES);
    }

    private static void mettreAJourConnexion(HopitalDAO dao, Hopital hopital, EtatHopital etat) {
        hopital.setStatutConnexion(etat.isEnLigne() ? StatutConnexion.EN_LIGNE : StatutConnexion.HORS_LIGNE);
        if (etat.isEnLigne()) {
            hopital.setDerniereSynchronisation(LocalDateTime.now());
        }
        try {
            dao.update(hopital);
        } catch (RuntimeException e) {
            System.err.println("PULSAR : impossible d'enregistrer l'etat de " + hopital.getCode() + " : " + e.getMessage());
        }
    }

    /** Appelé à l'arrêt de Tomcat. */
    public static void arreter() {
        POOL.shutdownNow();
    }
}