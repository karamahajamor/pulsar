package tn.fss.pulsar.plateforme.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Décision du moteur intelligent, conservée avec tous ses scores
 * et sa justification (traçabilité et responsabilité médicale).
 */
@Entity
@Table(name = "decision_orientation")
public class DecisionOrientation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonbTransient
    @ManyToOne(optional = false)
    @JoinColumn(name = "intervention_id")
    private Intervention intervention;

    /** Null si aucun établissement ne convient */
    @ManyToOne
    @JoinColumn(name = "hopital_choisi_id")
    private Hopital hopitalChoisi;

    @Column(nullable = false)
    private int scoreNews2;

    @Column(nullable = false, length = 20)
    private String niveauGravite;

    private Double scoreHopital;

    /** Explication lisible du choix */
    @Column(length = 2000)
    private String justification;

    /** Classement complet de tous les établissements évalués */
    @Column(columnDefinition = "TEXT")
    private String classement;

    @Column(nullable = false)
    private LocalDateTime dateDecision;

    /** Le médecin régulateur doit valider avant toute réservation */
    @Column(nullable = false)
    private boolean valideeParRegulateur;
    /** ORIENTATION, STABILISATION ou AUCUNE_SOLUTION */
    @Column(length = 20)
    private String typeDecision;

    @Column(length = 30)
    private String specialiteRecommandee;

    private Integer dureeTrajetMinutes;

    private LocalDateTime dateValidation;

    public DecisionOrientation() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Intervention getIntervention() { return intervention; }
    public void setIntervention(Intervention intervention) { this.intervention = intervention; }

    public Hopital getHopitalChoisi() { return hopitalChoisi; }
    public void setHopitalChoisi(Hopital hopitalChoisi) { this.hopitalChoisi = hopitalChoisi; }

    public int getScoreNews2() { return scoreNews2; }
    public void setScoreNews2(int scoreNews2) { this.scoreNews2 = scoreNews2; }

    public String getNiveauGravite() { return niveauGravite; }
    public void setNiveauGravite(String niveauGravite) { this.niveauGravite = niveauGravite; }

    public Double getScoreHopital() { return scoreHopital; }
    public void setScoreHopital(Double scoreHopital) { this.scoreHopital = scoreHopital; }

    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }

    public String getClassement() { return classement; }
    public void setClassement(String classement) { this.classement = classement; }

    public LocalDateTime getDateDecision() { return dateDecision; }
    public void setDateDecision(LocalDateTime dateDecision) { this.dateDecision = dateDecision; }

    public boolean isValideeParRegulateur() { return valideeParRegulateur; }
    public void setValideeParRegulateur(boolean valideeParRegulateur) { this.valideeParRegulateur = valideeParRegulateur; }
    public String getTypeDecision() { return typeDecision; }
    public void setTypeDecision(String typeDecision) { this.typeDecision = typeDecision; }

    public String getSpecialiteRecommandee() { return specialiteRecommandee; }
    public void setSpecialiteRecommandee(String specialiteRecommandee) { this.specialiteRecommandee = specialiteRecommandee; }

    public Integer getDureeTrajetMinutes() { return dureeTrajetMinutes; }
    public void setDureeTrajetMinutes(Integer dureeTrajetMinutes) { this.dureeTrajetMinutes = dureeTrajetMinutes; }

    public LocalDateTime getDateValidation() { return dateValidation; }
    public void setDateValidation(LocalDateTime dateValidation) { this.dateValidation = dateValidation; }
}