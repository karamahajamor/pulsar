package tn.fss.pulsar.plateforme.model;

/**
 * Échelle ACVPU utilisée par le score NEWS2 :
 * Alerte, Confusion, réponse à la Voix, réponse à la Douleur, aucune réponse.
 */
public enum NiveauConscience {
    ALERTE,
    CONFUSION,
    REPONSE_VOIX,
    REPONSE_DOULEUR,
    AUCUNE_REPONSE
}