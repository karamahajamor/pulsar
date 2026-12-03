package tn.fss.pulsar.plateforme.moteur;

/**
 * Niveau de gravité déduit du score NEWS2.
 */
public enum NiveauGravite {
    FAIBLE,
    MODERE,
    ELEVE,
    CRITIQUE;

    /** Les cas graves privilégient le temps de trajet dans le classement. */
    public boolean estGrave() {
        return this == ELEVE || this == CRITIQUE;
    }
}