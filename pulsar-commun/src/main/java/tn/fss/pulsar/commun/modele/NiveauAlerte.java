package tn.fss.pulsar.commun.modele;

/**
 * Niveau d'alerte d'un établissement, calculé à partir de son taux d'occupation.
 */
public enum NiveauAlerte {
    NORMAL,
    TENSION,
    SATURATION;

    /**
     * Déduit le niveau d'alerte du taux d'occupation (entre 0.0 et 1.0).
     * Au-delà de 90 % : saturation ; au-delà de 75 % : tension.
     */
    public static NiveauAlerte depuisTauxOccupation(double taux) {
        if (taux >= 0.90) {
            return SATURATION;
        }
        if (taux >= 0.75) {
            return TENSION;
        }
        return NORMAL;
    }
}