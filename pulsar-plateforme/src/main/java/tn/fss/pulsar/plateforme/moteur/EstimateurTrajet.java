package tn.fss.pulsar.plateforme.moteur;

import java.time.LocalTime;

/**
 * Estime la distance et la durée du trajet de l'ambulance vers un hôpital.
 */
public final class EstimateurTrajet {

    private static final double RAYON_TERRE_KM = 6371.0;

    /** La route est en moyenne 30 % plus longue que la ligne droite */
    private static final double FACTEUR_ROUTE = 1.3;

    /** Temps de prise en charge à l'arrivée (déchargement du patient) */
    private static final double MINUTES_ARRIVEE = 2.0;

    private EstimateurTrajet() {
    }

    /** Distance à vol d'oiseau entre deux points GPS (formule de Haversine). */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * RAYON_TERRE_KM * Math.asin(Math.sqrt(a));
    }

    /** Vitesse moyenne d'une ambulance à Sfax selon l'heure (heures de pointe plus lentes). */
    public static double vitesseMoyenneKmh(LocalTime heure) {
        int h = heure.getHour();
        if (h >= 22 || h < 6) {
            return 60.0;  // nuit : routes degagees
        }
        if ((h >= 7 && h < 9) || (h >= 12 && h < 14) || (h >= 17 && h < 19)) {
            return 30.0;  // heures de pointe
        }
        return 45.0;      // journee normale
    }

    /** Durée théorique du modèle de base, sans correction apprise. */
    public static int dureeTrajetTheoriqueMinutes(double distanceKm, LocalTime heure) {
        double minutesRoute = distanceKm * FACTEUR_ROUTE / vitesseMoyenneKmh(heure) * 60.0;
        return (int) Math.ceil(minutesRoute + MINUTES_ARRIVEE);
    }

    /** Durée estimée, corrigée par le facteur appris pour cette tranche horaire. */
    public static int dureeTrajetMinutes(double distanceKm, LocalTime heure) {
        double facteur = ApprentissageTrafic.facteur(ApprentissageTrafic.tranche(heure));
        double minutesRoute = distanceKm * FACTEUR_ROUTE / vitesseMoyenneKmh(heure) * 60.0 * facteur;
        return (int) Math.ceil(minutesRoute + MINUTES_ARRIVEE);
    }
}