package tn.fss.pulsar.hopital.service;

import tn.fss.pulsar.hopital.config.ProfilHopital;
import tn.fss.pulsar.hopital.model.Reservation;

import java.time.format.DateTimeFormatter;

/**
 * Réponse des opérations de réservation.
 * JAX-WS la transforme automatiquement en type complexe dans le WSDL.
 */
public class ResultatReservation {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private boolean succes;
    private String code;
    private String message;
    private String codeHopital;
    private String numeroReservation;
    private String numeroLit;
    private String specialite;
    private String statut;
    private String dateExpiration;

    /** Constructeur vide obligatoire pour JAX-WS / JAXB */
    public ResultatReservation() {
    }

    static ResultatReservation echec(ProfilHopital profil, String code, String message) {
        ResultatReservation resultat = new ResultatReservation();
        resultat.succes = false;
        resultat.code = code;
        resultat.message = message;
        resultat.codeHopital = profil.getCode();
        return resultat;
    }

    static ResultatReservation depuis(Reservation reservation, ProfilHopital profil,
                                      boolean succes, String code, String message) {
        ResultatReservation resultat = new ResultatReservation();
        resultat.succes = succes;
        resultat.code = code;
        resultat.message = message;
        resultat.codeHopital = profil.getCode();
        resultat.numeroReservation = reservation.getNumeroReservation();
        resultat.numeroLit = reservation.getLit().getNumero();
        resultat.specialite = reservation.getLit().getService().getSpecialite().name();
        resultat.statut = reservation.getStatut().name();
        resultat.dateExpiration = reservation.getDateExpiration().format(FORMAT);
        return resultat;
    }

    public boolean isSucces() { return succes; }
    public void setSucces(boolean succes) { this.succes = succes; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCodeHopital() { return codeHopital; }
    public void setCodeHopital(String codeHopital) { this.codeHopital = codeHopital; }

    public String getNumeroReservation() { return numeroReservation; }
    public void setNumeroReservation(String numeroReservation) { this.numeroReservation = numeroReservation; }

    public String getNumeroLit() { return numeroLit; }
    public void setNumeroLit(String numeroLit) { this.numeroLit = numeroLit; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(String dateExpiration) { this.dateExpiration = dateExpiration; }
}