package tn.fss.pulsar.plateforme.moteur;

import tn.fss.pulsar.plateforme.dao.MesureTrajetDAO;
import tn.fss.pulsar.plateforme.model.MesureTrajet;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Apprentissage des temps de trajet réels.
 * Pour chaque tranche horaire, le facteur de correction est la moyenne des ratios
 * (durée réelle / durée théorique) des 20 derniers trajets observés.
 */
public final class ApprentissageTrafic {

    public static final String NUIT = "NUIT";
    public static final String JOURNEE = "JOURNEE";
    public static final String POINTE = "POINTE";
    private static final String[] TRANCHES = {NUIT, JOURNEE, POINTE};

    private static final int NOMBRE_MESURES = 20;
    private static final double FACTEUR_MIN = 0.5;
    private static final double FACTEUR_MAX = 2.5;

    /** Facteurs en mémoire : le moteur les lit sans interroger la base */
    private static final Map<String, Double> FACTEURS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> NOMBRES = new ConcurrentHashMap<>();

    private ApprentissageTrafic() {
    }

    /** Tranche horaire d'une heure de la journée (mêmes règles que les vitesses). */
    public static String tranche(LocalTime heure) {
        int h = heure.getHour();
        if (h >= 22 || h < 6) {
            return NUIT;
        }
        if ((h >= 7 && h < 9) || (h >= 12 && h < 14) || (h >= 17 && h < 19)) {
            return POINTE;
        }
        return JOURNEE;
    }

    /** Facteur de correction actuel (1.0 tant qu'aucun trajet n'a été observé). */
    public static double facteur(String tranche) {
        return FACTEURS.getOrDefault(tranche, 1.0);
    }

    /** Recalcule le facteur d'une tranche à partir des dernières mesures en base. */
    public static void recalculer(String tranche) {
        List<MesureTrajet> mesures = new MesureTrajetDAO().findDernieres(tranche, NOMBRE_MESURES);
        if (mesures.isEmpty()) {
            FACTEURS.remove(tranche);
            NOMBRES.put(tranche, 0);
            return;
        }
        double moyenne = mesures.stream().mapToDouble(MesureTrajet::getRatio).average().orElse(1.0);
        FACTEURS.put(tranche, Math.max(FACTEUR_MIN, Math.min(FACTEUR_MAX, moyenne)));
        NOMBRES.put(tranche, mesures.size());
    }

    /** Au démarrage de la plateforme : on reprend ce qui a été appris lors des sessions précédentes. */
    public static void charger() {
        for (String tranche : TRANCHES) {
            recalculer(tranche);
        }
        System.out.println("PULSAR : facteurs de trafic appris " + FACTEURS);
    }

    /** État de l'apprentissage, pour l'API. */
    public static List<Map<String, Object>> etat() {
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (String tranche : TRANCHES) {
            double facteur = facteur(tranche);
            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("trancheHoraire", tranche);
            ligne.put("facteur", Math.round(facteur * 100.0) / 100.0);
            ligne.put("nombreMesures", NOMBRES.getOrDefault(tranche, 0));
            ligne.put("interpretation", NOMBRES.getOrDefault(tranche, 0) == 0
                    ? "Aucun trajet observe : estimation theorique utilisee."
                    : "Les trajets durent en moyenne " + Math.round(facteur * 100.0) / 100.0
                    + " fois la duree theorique.");
            resultat.add(ligne);
        }
        return resultat;
    }
}