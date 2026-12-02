package tn.fss.pulsar.plateforme.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Une série de mesures prises sur le patient.
 * Ce sont exactement les paramètres du score NEWS2 (+ Glasgow pour les traumatismes).
 */
@Entity
@Table(name = "constantes_vitales")
public class ConstantesVitales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ignoré en JSON pour éviter une boucle infinie intervention -> constantes -> intervention */
    @JsonbTransient
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "intervention_id")
    private Intervention intervention;

    @Column(nullable = false)
    private LocalDateTime dateMesure;

    /** Respirations par minute */
    @Column(nullable = false)
    private int frequenceRespiratoire;

    /** Saturation en oxygène, en % */
    @Column(nullable = false)
    private int saturationO2;

    @Column(nullable = false)
    private boolean oxygeneSupplementaire;

    /** Pression artérielle systolique, en mmHg */
    @Column(nullable = false)
    private int pressionSystolique;

    /** Battements par minute */
    @Column(nullable = false)
    private int frequenceCardiaque;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NiveauConscience conscience;

    /** En degrés Celsius */
    @Column(nullable = false)
    private double temperature;

    /** Score de Glasgow (3 à 15), facultatif */
    private Integer scoreGlasgow;

    public ConstantesVitales() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Intervention getIntervention() { return intervention; }
    public void setIntervention(Intervention intervention) { this.intervention = intervention; }

    public LocalDateTime getDateMesure() { return dateMesure; }
    public void setDateMesure(LocalDateTime dateMesure) { this.dateMesure = dateMesure; }

    public int getFrequenceRespiratoire() { return frequenceRespiratoire; }
    public void setFrequenceRespiratoire(int frequenceRespiratoire) { this.frequenceRespiratoire = frequenceRespiratoire; }

    public int getSaturationO2() { return saturationO2; }
    public void setSaturationO2(int saturationO2) { this.saturationO2 = saturationO2; }

    public boolean isOxygeneSupplementaire() { return oxygeneSupplementaire; }
    public void setOxygeneSupplementaire(boolean oxygeneSupplementaire) { this.oxygeneSupplementaire = oxygeneSupplementaire; }

    public int getPressionSystolique() { return pressionSystolique; }
    public void setPressionSystolique(int pressionSystolique) { this.pressionSystolique = pressionSystolique; }

    public int getFrequenceCardiaque() { return frequenceCardiaque; }
    public void setFrequenceCardiaque(int frequenceCardiaque) { this.frequenceCardiaque = frequenceCardiaque; }

    public NiveauConscience getConscience() { return conscience; }
    public void setConscience(NiveauConscience conscience) { this.conscience = conscience; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public Integer getScoreGlasgow() { return scoreGlasgow; }
    public void setScoreGlasgow(Integer scoreGlasgow) { this.scoreGlasgow = scoreGlasgow; }
}