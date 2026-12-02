package tn.fss.pulsar.commun.demo;

import tn.fss.pulsar.commun.xml.AnalyseurBulletin;
import tn.fss.pulsar.commun.xml.ResultatValidation;
import tn.fss.pulsar.commun.xml.ValidateurBulletin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Classe principale de démonstration :
 * 1) validation XSD, 2) contrôle de cohérence XPath, 3) interrogation XPath.
 */
public class TestBulletins {

    private static final String[] FICHIERS = {
            "bulletin-chu-hb.xml",
            "bulletin-chu-hc.xml",
            "incoherent-lits.xml",
            "invalide-specialite-inconnue.xml",
            "invalide-hors-region.xml",
            "invalide-specialite-doublon.xml",
            "invalide-sans-horodatage.xml"
    };

    public static void main(String[] args) throws IOException {
        ValidateurBulletin validateur = new ValidateurBulletin();

        for (String fichier : FICHIERS) {
            System.out.println("==========================================================");
            System.out.println("Bulletin : " + fichier);
            String xml = lireRessource("/exemples/" + fichier);

            // Etape 1 : validation contre le XSD
            ResultatValidation resultat = validateur.valider(xml);
            if (!resultat.valide()) {
                System.out.println("  [REJETE] Non conforme au XSD :");
                resultat.erreurs().forEach(erreur -> System.out.println("    - " + erreur));
                continue;
            }
            System.out.println("  [OK] Conforme au XSD");

            // Etape 2 : controle de coherence avec XPath
            AnalyseurBulletin analyseur = new AnalyseurBulletin(xml);
            if (!analyseur.estCoherent()) {
                System.out.println("  [REJETE] Incoherent : lits libres + reserves > lits total pour "
                        + analyseur.servicesIncoherents());
                continue;
            }
            System.out.println("  [OK] Coherent");

            // Etape 3 : interrogation avec XPath
            afficherAnalyse(analyseur);
        }
    }

    private static void afficherAnalyse(AnalyseurBulletin a) {
        System.out.println("  Hopital                       : " + a.nomEtablissement() + " (" + a.codeHopital() + ")");
        System.out.println("  Mis a jour le                 : " + a.horodatage());
        System.out.println("  Position GPS                  : " + a.latitude() + ", " + a.longitude());
        System.out.println("  Total lits libres             : " + a.totalLitsDisponibles());
        System.out.println("  Specialites avec lits libres  : " + a.specialitesAvecLitsLibres());
        System.out.println("  Lits libres en neurologie     : " + a.litsDisponibles("NEUROLOGIE"));
        System.out.println("  Scanner operationnel          : " + (a.equipementOperationnel("SCANNER") ? "oui" : "non"));
        System.out.println("  Equipements en panne          : " + a.equipementsEnPanne());
        System.out.println("  Urgences                      : " + a.niveauAlerte()
                + ", attente " + a.attenteUrgencesMinutes() + " min");

        // Avant-gout du moteur intelligent : cet hopital peut-il prendre en charge un AVC ?
        boolean avcPossible = a.litsDisponibles("NEUROLOGIE") > 0
                && a.equipementOperationnel("SCANNER")
                && a.specialisteDeGarde("NEUROLOGIE");
        System.out.println("  Peut accueillir un AVC        : " + (avcPossible ? "OUI" : "NON"));
    }

    private static String lireRessource(String chemin) throws IOException {
        try (InputStream in = TestBulletins.class.getResourceAsStream(chemin)) {
            if (in == null) {
                throw new IOException("Ressource introuvable : " + chemin);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}