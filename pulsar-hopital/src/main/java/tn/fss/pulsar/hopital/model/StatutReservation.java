package tn.fss.pulsar.hopital.model;

/**
 * Cycle de vie d'une réservation :
 * PRE_RESERVEE -> CONFIRMEE (patient arrivé)
 * PRE_RESERVEE -> EXPIREE   (patient non arrivé à temps)
 * PRE_RESERVEE -> ANNULEE   (annulation par la plateforme)
 */
public enum StatutReservation {
    PRE_RESERVEE,
    CONFIRMEE,
    EXPIREE,
    ANNULEE
}