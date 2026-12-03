package tn.fss.pulsar.plateforme.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Un trajet réel observé : sert à l'apprentissage des temps de trajet.
 */
@Entity
@Table(name = "mesure_trajet")
public class MesureTrajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** NUIT, JOURNEE ou POINTE */
    @Column(nullable = false, length = 10)
    private String trancheHoraire;

    @Column(nullable = false, length = 20)
    private String codeHopital;

    @Column(nullable = false, length = 30)
    private String codeIntervention;

    @Column(nullable = false)
    private double distanceKm;

    /** Durée calculée par le modèle de base (sans correction apprise) */
    @Column(nullable = false)
    private int dureeTheoriqueMinutes;

    @Column(nullable = false)
    private int dureeReelleMinutes;

    /** dureeReelle / dureeTheorique : supérieur à 1 si le trajet a été plus long que prévu */
    @Column(nullable = false)
    private double ratio;

    @Column(nullable = false)
    private LocalDateTime dateMesure;

    public MesureTrajet() {
    }

    public Long getId() { return id; }

    public String getTrancheHoraire() { return trancheHoraire; }
    public void setTrancheHoraire(String trancheHoraire) { this.trancheHoraire = trancheHoraire; }

    public String getCodeHopital() { return codeHopital; }
    public void setCodeHopital(String codeHopital) { this.codeHopital = codeHopital; }

    public String getCodeIntervention() { return codeIntervention; }
    public void setCodeIntervention(String codeIntervention) { this.codeIntervention = codeIntervention; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public int getDureeTheoriqueMinutes() { return dureeTheoriqueMinutes; }
    public void setDureeTheoriqueMinutes(int dureeTheoriqueMinutes) { this.dureeTheoriqueMinutes = dureeTheoriqueMinutes; }

    public int getDureeReelleMinutes() { return dureeReelleMinutes; }
    public void setDureeReelleMinutes(int dureeReelleMinutes) { this.dureeReelleMinutes = dureeReelleMinutes; }

    public double getRatio() { return ratio; }
    public void setRatio(double ratio) { this.ratio = ratio; }

    public LocalDateTime getDateMesure() { return dateMesure; }
    public void setDateMesure(LocalDateTime dateMesure) { this.dateMesure = dateMesure; }
}