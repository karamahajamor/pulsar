package tn.fss.pulsar.plateforme.moteur;

import tn.fss.pulsar.plateforme.dao.GestionnaireJpa;
import tn.fss.pulsar.plateforme.model.ConstantesVitales;
import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.model.NiveauConscience;
import tn.fss.pulsar.plateforme.model.Suspicion;
import tn.fss.pulsar.plateforme.reseau.CollecteurCapacites;
import tn.fss.pulsar.plateforme.reseau.EtatReseau;

import java.time.LocalDateTime;

/**
 * Teste le moteur sur le réseau réel avec plusieurs patients fictifs.
 * Les 3 hôpitaux doivent être lancés ; Tomcat n'est pas nécessaire.
 */
public class TestMoteur {

    public static void main(String[] args) {
        GestionnaireJpa.initialiser();
        try {
            EtatReseau reseau = CollecteurCapacites.interrogerReseau();
            System.out.println("Reseau interroge : " + reseau.getNombreUtilisables() + "/"
                    + reseau.getNombreHopitaux() + " hopitaux utilisables");

            // AVC grave : confusion, tension tres elevee
            tester(reseau, "AVC grave", Suspicion.AVC, 67,
                    mesures(22, 94, false, 175, 98, NiveauConscience.CONFUSION, 37.2, null));

            // Infarctus : patient conscient mais tachycarde
            tester(reseau, "Infarctus", Suspicion.INFARCTUS, 58,
                    mesures(20, 95, false, 140, 112, NiveauConscience.ALERTE, 36.8, null));

            // Accouchement sans complication : patiente stable
            tester(reseau, "Accouchement", Suspicion.ACCOUCHEMENT, 29,
                    mesures(18, 98, false, 120, 88, NiveauConscience.ALERTE, 37.0, null));

            // Enfant fievreux
            tester(reseau, "Urgence pediatrique", Suspicion.URGENCE_PEDIATRIQUE, 6,
                    mesures(24, 96, false, 105, 125, NiveauConscience.ALERTE, 39.4, null));

            // Polytraumatise dans le coma (Glasgow 7)
            tester(reseau, "Polytraumatisme coma", Suspicion.POLYTRAUMATISME, 34,
                    mesures(28, 90, true, 85, 135, NiveauConscience.REPONSE_DOULEUR, 35.5, 7));
        } finally {
            CollecteurCapacites.arreter();
            GestionnaireJpa.fermer();
        }
    }

    private static void tester(EtatReseau reseau, String titre, Suspicion suspicion, int age,
                               ConstantesVitales mesures) {
        Intervention intervention = new Intervention();
        intervention.setCodeIntervention("TEST-" + suspicion.name());
        intervention.setSuspicion(suspicion);
        intervention.setAgePatient(age);
        // Patient au centre de Sfax
        intervention.setLatitudePatient(34.7500);
        intervention.setLongitudePatient(10.7200);
        intervention.ajouterConstantes(mesures);

        ResultatOrientation resultat = MoteurOrientation.orienter(intervention, reseau);

        System.out.println("==========================================================");
        System.out.println(titre.toUpperCase());
        System.out.println("  NEWS2 = " + resultat.getScoreNews2() + " -> " + resultat.getNiveauGravite());
        resultat.getDetailsGravite().forEach(d -> System.out.println("     . " + d));
        System.out.println("  Decision : " + resultat.getTypeDecision() + " -> "
                + resultat.getNomHopitalRecommande() + " (" + resultat.getSpecialiteRecommandee() + ")");
        System.out.println("  Classement :");
        for (CandidatHopital c : resultat.getClassement()) {
            if (c.isEligible()) {
                System.out.printf("     %-22s score %5.1f  (temps %.1f, capacite %.1f, charge %.1f, garde %.1f) %d min%n",
                        c.getNom(), c.getScoreTotal(), c.getScoreTemps(), c.getScoreCapacite(),
                        c.getScoreCharge(), c.getScoreGarde(), c.getDureeTrajetMinutes());
            } else {
                System.out.printf("     %-22s ECARTE : %s%n", c.getNom(), c.getRaisonExclusion());
            }
        }
        System.out.println("  Justification : " + resultat.getJustification());
        System.out.println("  Calcul du moteur : " + resultat.getDureeCalculMs() + " ms");
    }

    private static ConstantesVitales mesures(int fr, int spo2, boolean oxygene, int pas, int fc,
                                             NiveauConscience conscience, double temperature, Integer glasgow) {
        ConstantesVitales c = new ConstantesVitales();
        c.setDateMesure(LocalDateTime.now());
        c.setFrequenceRespiratoire(fr);
        c.setSaturationO2(spo2);
        c.setOxygeneSupplementaire(oxygene);
        c.setPressionSystolique(pas);
        c.setFrequenceCardiaque(fc);
        c.setConscience(conscience);
        c.setTemperature(temperature);
        c.setScoreGlasgow(glasgow);
        return c;
    }
}