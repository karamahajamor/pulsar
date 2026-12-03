package tn.fss.pulsar.plateforme.moteur;

import java.util.List;

/**
 * Résultat complet du moteur : gravité, besoins, recommandation, classement et justification.
 */
public class ResultatOrientation {

    /** ORIENTATION, STABILISATION ou AUCUNE_SOLUTION */
    private String typeDecision;

    private String codeIntervention;
    private String suspicion;
    private int scoreNews2;
    private String niveauGravite;
    private List<String> detailsGravite;
    private String besoins;
    private List<String> specialitesRequises;
    private List<String> equipementsRequis;

    private String hopitalRecommande;
    private String nomHopitalRecommande;
    private String specialiteRecommandee;
    private Integer dureeTrajetMinutes;
    private Double scoreHopital;

    private String justification;
    private List<CandidatHopital> classement;
    private int nombreHopitauxEvalues;
    private long dureeCalculMs;

    /** Identifiant de la décision enregistrée (rempli à l'étape 7B) */
    private Long decisionId;

    public ResultatOrientation() {
    }

    public String getTypeDecision() { return typeDecision; }
    public void setTypeDecision(String typeDecision) { this.typeDecision = typeDecision; }

    public String getCodeIntervention() { return codeIntervention; }
    public void setCodeIntervention(String codeIntervention) { this.codeIntervention = codeIntervention; }

    public String getSuspicion() { return suspicion; }
    public void setSuspicion(String suspicion) { this.suspicion = suspicion; }

    public int getScoreNews2() { return scoreNews2; }
    public void setScoreNews2(int scoreNews2) { this.scoreNews2 = scoreNews2; }

    public String getNiveauGravite() { return niveauGravite; }
    public void setNiveauGravite(String niveauGravite) { this.niveauGravite = niveauGravite; }

    public List<String> getDetailsGravite() { return detailsGravite; }
    public void setDetailsGravite(List<String> detailsGravite) { this.detailsGravite = detailsGravite; }

    public String getBesoins() { return besoins; }
    public void setBesoins(String besoins) { this.besoins = besoins; }

    public List<String> getSpecialitesRequises() { return specialitesRequises; }
    public void setSpecialitesRequises(List<String> specialitesRequises) { this.specialitesRequises = specialitesRequises; }

    public List<String> getEquipementsRequis() { return equipementsRequis; }
    public void setEquipementsRequis(List<String> equipementsRequis) { this.equipementsRequis = equipementsRequis; }

    public String getHopitalRecommande() { return hopitalRecommande; }
    public void setHopitalRecommande(String hopitalRecommande) { this.hopitalRecommande = hopitalRecommande; }

    public String getNomHopitalRecommande() { return nomHopitalRecommande; }
    public void setNomHopitalRecommande(String nomHopitalRecommande) { this.nomHopitalRecommande = nomHopitalRecommande; }

    public String getSpecialiteRecommandee() { return specialiteRecommandee; }
    public void setSpecialiteRecommandee(String specialiteRecommandee) { this.specialiteRecommandee = specialiteRecommandee; }

    public Integer getDureeTrajetMinutes() { return dureeTrajetMinutes; }
    public void setDureeTrajetMinutes(Integer dureeTrajetMinutes) { this.dureeTrajetMinutes = dureeTrajetMinutes; }

    public Double getScoreHopital() { return scoreHopital; }
    public void setScoreHopital(Double scoreHopital) { this.scoreHopital = scoreHopital; }

    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }

    public List<CandidatHopital> getClassement() { return classement; }
    public void setClassement(List<CandidatHopital> classement) { this.classement = classement; }

    public int getNombreHopitauxEvalues() { return nombreHopitauxEvalues; }
    public void setNombreHopitauxEvalues(int nombreHopitauxEvalues) { this.nombreHopitauxEvalues = nombreHopitauxEvalues; }

    public long getDureeCalculMs() { return dureeCalculMs; }
    public void setDureeCalculMs(long dureeCalculMs) { this.dureeCalculMs = dureeCalculMs; }

    public Long getDecisionId() { return decisionId; }
    public void setDecisionId(Long decisionId) { this.decisionId = decisionId; }
}