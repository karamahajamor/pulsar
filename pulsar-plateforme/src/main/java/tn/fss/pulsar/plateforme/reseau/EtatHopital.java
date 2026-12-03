package tn.fss.pulsar.plateforme.reseau;

import tn.fss.pulsar.commun.xml.AnalyseurBulletin;
import tn.fss.pulsar.plateforme.model.Hopital;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Résultat de l'interrogation SOAP d'un établissement.
 * Seul un établissement "utilisable" peut être proposé par le moteur.
 */
public class EtatHopital {

    // Identite (annuaire de la plateforme)
    private String code;
    private String nom;
    private String type;
    private double latitude;
    private double longitude;

    // Resultat de l'appel
    private boolean enLigne;
    private boolean utilisable;
    private String statut;
    private String message;
    private long dureeAppelMs;

    // Contenu du bulletin (si recu et valide)
    private String horodatageBulletin;
    private Long ageBulletinSecondes;
    private String niveauAlerte;
    private Integer attenteUrgencesMinutes;
    private Integer totalLitsDisponibles;
    private List<EtatService> services = new ArrayList<>();
    private List<String> equipementsOperationnels = new ArrayList<>();
    private List<String> equipementsEnPanne = new ArrayList<>();

    private EtatHopital(Hopital hopital, long dureeAppelMs) {
        this.code = hopital.getCode();
        this.nom = hopital.getNom();
        this.type = hopital.getType();
        this.latitude = hopital.getLatitude();
        this.longitude = hopital.getLongitude();
        this.dureeAppelMs = dureeAppelMs;
    }

    /** L'hôpital n'a pas répondu. */
    public static EtatHopital horsLigne(Hopital hopital, String message, long dureeAppelMs) {
        EtatHopital etat = new EtatHopital(hopital, dureeAppelMs);
        etat.enLigne = false;
        etat.utilisable = false;
        etat.statut = "HORS_LIGNE";
        etat.message = message;
        return etat;
    }

    /** L'hôpital a répondu, mais son bulletin est refusé. */
    public static EtatHopital rejete(Hopital hopital, String statut, String message, long dureeAppelMs) {
        EtatHopital etat = new EtatHopital(hopital, dureeAppelMs);
        etat.enLigne = true;
        etat.utilisable = false;
        etat.statut = statut;
        etat.message = message;
        return etat;
    }

    /** Bulletin valide et cohérent : on en extrait toutes les informations. */
    public static EtatHopital depuisBulletin(Hopital hopital, AnalyseurBulletin analyse,
                                             long dureeAppelMs, int ageMaximalMinutes) {
        EtatHopital etat = new EtatHopital(hopital, dureeAppelMs);
        etat.enLigne = true;
        etat.utilisable = true;
        etat.statut = "EN_LIGNE";
        etat.message = "Bulletin valide (XSD) et coherent (XPath).";

        etat.horodatageBulletin = analyse.horodatage();
        try {
            LocalDateTime dateBulletin = LocalDateTime.parse(analyse.horodatage());
            etat.ageBulletinSecondes = Duration.between(dateBulletin, LocalDateTime.now()).getSeconds();
        } catch (DateTimeParseException e) {
            etat.ageBulletinSecondes = null;
        }
        if (etat.ageBulletinSecondes == null || etat.ageBulletinSecondes > ageMaximalMinutes * 60L) {
            etat.utilisable = false;
            etat.statut = "BULLETIN_OBSOLETE";
            etat.message = "Bulletin trop ancien (plus de " + ageMaximalMinutes + " minutes) : informations non fiables.";
        }

        etat.niveauAlerte = analyse.niveauAlerte();
        etat.attenteUrgencesMinutes = analyse.attenteUrgencesMinutes();
        etat.totalLitsDisponibles = analyse.totalLitsDisponibles();
        for (String specialite : analyse.specialites()) {
            etat.services.add(new EtatService(
                    specialite,
                    analyse.litsTotal(specialite),
                    analyse.litsDisponibles(specialite),
                    analyse.litsReserves(specialite),
                    analyse.sortiesPrevues2h(specialite),
                    analyse.specialisteDeGarde(specialite)));
        }
        etat.equipementsOperationnels = analyse.equipementsOperationnels();
        etat.equipementsEnPanne = analyse.equipementsEnPanne();
        return etat;
    }

    /** Retrouve un service par sa spécialité (null s'il n'existe pas). Utilisé par le moteur. */
    public EtatService trouverService(String specialite) {
        return services.stream()
                .filter(s -> s.getSpecialite().equals(specialite))
                .findFirst()
                .orElse(null);
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public String getType() { return type; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isEnLigne() { return enLigne; }
    public boolean isUtilisable() { return utilisable; }
    public String getStatut() { return statut; }
    public String getMessage() { return message; }
    public long getDureeAppelMs() { return dureeAppelMs; }
    public String getHorodatageBulletin() { return horodatageBulletin; }
    public Long getAgeBulletinSecondes() { return ageBulletinSecondes; }
    public String getNiveauAlerte() { return niveauAlerte; }
    public Integer getAttenteUrgencesMinutes() { return attenteUrgencesMinutes; }
    public Integer getTotalLitsDisponibles() { return totalLitsDisponibles; }
    public List<EtatService> getServices() { return services; }
    public List<String> getEquipementsOperationnels() { return equipementsOperationnels; }
    public List<String> getEquipementsEnPanne() { return equipementsEnPanne; }
}