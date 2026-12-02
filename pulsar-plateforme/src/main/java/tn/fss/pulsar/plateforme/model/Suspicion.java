package tn.fss.pulsar.plateforme.model;

/**
 * Pathologie suspectée par l'équipe de l'ambulance.
 * Le moteur intelligent en déduit les ressources nécessaires.
 */
public enum Suspicion {
    AVC,
    INFARCTUS,
    POLYTRAUMATISME,
    DETRESSE_RESPIRATOIRE,
    ACCOUCHEMENT,
    URGENCE_PEDIATRIQUE,
    AUTRE
}