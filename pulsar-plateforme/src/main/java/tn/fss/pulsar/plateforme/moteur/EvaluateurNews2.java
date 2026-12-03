package tn.fss.pulsar.plateforme.moteur;

import tn.fss.pulsar.plateforme.model.ConstantesVitales;
import tn.fss.pulsar.plateforme.model.NiveauConscience;

import java.util.ArrayList;
import java.util.List;

/**
 * Calcule le score NEWS2 (National Early Warning Score 2) à partir des constantes vitales,
 * puis en déduit un niveau de gravité. Chaque point attribué est expliqué.
 */
public final class EvaluateurNews2 {

    private EvaluateurNews2() {
    }

    public static ResultatGravite evaluer(ConstantesVitales c) {
        List<String> details = new ArrayList<>();
        int total = 0;
        boolean parametreCritique = false;
        int points;

        points = pointsFrequenceRespiratoire(c.getFrequenceRespiratoire());
        total += points;
        parametreCritique |= points == 3;
        details.add("Frequence respiratoire " + c.getFrequenceRespiratoire() + "/min : " + points + " pt");

        points = pointsSaturation(c.getSaturationO2());
        total += points;
        parametreCritique |= points == 3;
        details.add("Saturation O2 " + c.getSaturationO2() + " % : " + points + " pt");

        points = c.isOxygeneSupplementaire() ? 2 : 0;
        total += points;
        details.add("Oxygene d'appoint " + (c.isOxygeneSupplementaire() ? "oui" : "non") + " : " + points + " pt");

        points = pointsPressionSystolique(c.getPressionSystolique());
        total += points;
        parametreCritique |= points == 3;
        details.add("Pression systolique " + c.getPressionSystolique() + " mmHg : " + points + " pt");

        points = pointsPouls(c.getFrequenceCardiaque());
        total += points;
        parametreCritique |= points == 3;
        details.add("Pouls " + c.getFrequenceCardiaque() + "/min : " + points + " pt");

        points = c.getConscience() == NiveauConscience.ALERTE ? 0 : 3;
        total += points;
        parametreCritique |= points == 3;
        details.add("Conscience " + c.getConscience() + " : " + points + " pt");

        points = pointsTemperature(c.getTemperature());
        total += points;
        parametreCritique |= points == 3;
        details.add("Temperature " + c.getTemperature() + " C : " + points + " pt");

        // Niveau de gravite selon les seuils du NEWS2
        NiveauGravite niveau;
        if (total >= 7) {
            niveau = NiveauGravite.CRITIQUE;
        } else if (total >= 5) {
            niveau = NiveauGravite.ELEVE;
        } else if (parametreCritique) {
            niveau = NiveauGravite.MODERE;
        } else {
            niveau = NiveauGravite.FAIBLE;
        }

        // Le score de Glasgow complete le NEWS2 pour les atteintes neurologiques
        if (c.getScoreGlasgow() != null && c.getScoreGlasgow() <= 8) {
            niveau = NiveauGravite.CRITIQUE;
            details.add("Glasgow " + c.getScoreGlasgow() + " (coma) : gravite portee a CRITIQUE");
        }

        return new ResultatGravite(total, niveau, parametreCritique, details);
    }

    static int pointsFrequenceRespiratoire(int fr) {
        if (fr <= 8) return 3;
        if (fr <= 11) return 1;
        if (fr <= 20) return 0;
        if (fr <= 24) return 2;
        return 3;
    }

    static int pointsSaturation(int spo2) {
        if (spo2 <= 91) return 3;
        if (spo2 <= 93) return 2;
        if (spo2 <= 95) return 1;
        return 0;
    }

    static int pointsPressionSystolique(int pas) {
        if (pas <= 90) return 3;
        if (pas <= 100) return 2;
        if (pas <= 110) return 1;
        if (pas <= 219) return 0;
        return 3;
    }

    static int pointsPouls(int fc) {
        if (fc <= 40) return 3;
        if (fc <= 50) return 1;
        if (fc <= 90) return 0;
        if (fc <= 110) return 1;
        if (fc <= 130) return 2;
        return 3;
    }

    static int pointsTemperature(double t) {
        if (t <= 35.0) return 3;
        if (t <= 36.0) return 1;
        if (t <= 38.0) return 0;
        if (t <= 39.0) return 1;
        return 2;
    }
}