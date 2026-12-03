package tn.fss.pulsar.plateforme.moteur;

import tn.fss.pulsar.plateforme.reseau.EtatHopital;

/**
 * Évaluation d'un hôpital pour un patient donné : éligible avec un score, ou écarté avec une raison.
 */
public class CandidatHopital {

    private String code;
    private String nom;
    private boolean eligible;
    private String raisonExclusion;

    private String specialiteRetenue;
    private Integer litsDisponibles;
    private Double litsPrevusArrivee;
    private Double distanceKm;
    private Integer dureeTrajetMinutes;
    private Boolean specialisteDeGarde;
    private String niveauAlerte;
    private Integer attenteUrgencesMinutes;

    // Detail du score (chaque critere entre 0 et 1)
    private Double scoreTemps;
    private Double scoreCapacite;
    private Double scoreCharge;
    private Double scoreGarde;
    private Double scoreTotal;

    private CandidatHopital(EtatHopital etat) {
        this.code = etat.getCode();
        this.nom = etat.getNom();
        this.niveauAlerte = etat.getNiveauAlerte();
        this.attenteUrgencesMinutes = etat.getAttenteUrgencesMinutes();
    }

    public static CandidatHopital exclu(EtatHopital etat, String raison) {
        CandidatHopital candidat = new CandidatHopital(etat);
        candidat.eligible = false;
        candidat.raisonExclusion = raison;
        return candidat;
    }

    public static CandidatHopital eligible(EtatHopital etat, String specialite, int litsDisponibles,
                                           double litsPrevusArrivee, double distanceKm, int dureeTrajetMinutes,
                                           boolean specialisteDeGarde, double scoreTemps, double scoreCapacite,
                                           double scoreCharge, double scoreGarde, double scoreTotal) {
        CandidatHopital candidat = new CandidatHopital(etat);
        candidat.eligible = true;
        candidat.specialiteRetenue = specialite;
        candidat.litsDisponibles = litsDisponibles;
        candidat.litsPrevusArrivee = arrondir(litsPrevusArrivee);
        candidat.distanceKm = arrondir(distanceKm);
        candidat.dureeTrajetMinutes = dureeTrajetMinutes;
        candidat.specialisteDeGarde = specialisteDeGarde;
        candidat.scoreTemps = arrondir(scoreTemps);
        candidat.scoreCapacite = arrondir(scoreCapacite);
        candidat.scoreCharge = arrondir(scoreCharge);
        candidat.scoreGarde = arrondir(scoreGarde);
        candidat.scoreTotal = arrondir(scoreTotal);
        return candidat;
    }

    private static double arrondir(double valeur) {
        return Math.round(valeur * 10.0) / 10.0;
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public boolean isEligible() { return eligible; }
    public String getRaisonExclusion() { return raisonExclusion; }
    public String getSpecialiteRetenue() { return specialiteRetenue; }
    public Integer getLitsDisponibles() { return litsDisponibles; }
    public Double getLitsPrevusArrivee() { return litsPrevusArrivee; }
    public Double getDistanceKm() { return distanceKm; }
    public Integer getDureeTrajetMinutes() { return dureeTrajetMinutes; }
    public Boolean getSpecialisteDeGarde() { return specialisteDeGarde; }
    public String getNiveauAlerte() { return niveauAlerte; }
    public Integer getAttenteUrgencesMinutes() { return attenteUrgencesMinutes; }
    public Double getScoreTemps() { return scoreTemps; }
    public Double getScoreCapacite() { return scoreCapacite; }
    public Double getScoreCharge() { return scoreCharge; }
    public Double getScoreGarde() { return scoreGarde; }
    public Double getScoreTotal() { return scoreTotal; }
}