package tn.fss.pulsar.plateforme.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Copie locale d'une réservation obtenue auprès d'un hôpital via SOAP.
 */
@Entity
@Table(name = "reservation_lit")
public class ReservationLit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonbTransient
    @ManyToOne(optional = false)
    @JoinColumn(name = "intervention_id")
    private Intervention intervention;

    @ManyToOne(optional = false)
    @JoinColumn(name = "hopital_id")
    private Hopital hopital;

    @Column(nullable = false, unique = true, length = 40)
    private String numeroReservation;

    @Column(length = 20)
    private String numeroLit;

    @Column(length = 30)
    private String specialite;

    /** Statut renvoyé par l'hôpital : PRE_RESERVEE, CONFIRMEE, EXPIREE, ANNULEE */
    @Column(nullable = false, length = 15)
    private String statut;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    private LocalDateTime dateExpiration;
    private LocalDateTime dateArrivee;

    public ReservationLit() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Intervention getIntervention() { return intervention; }
    public void setIntervention(Intervention intervention) { this.intervention = intervention; }

    public Hopital getHopital() { return hopital; }
    public void setHopital(Hopital hopital) { this.hopital = hopital; }

    public String getNumeroReservation() { return numeroReservation; }
    public void setNumeroReservation(String numeroReservation) { this.numeroReservation = numeroReservation; }

    public String getNumeroLit() { return numeroLit; }
    public void setNumeroLit(String numeroLit) { this.numeroLit = numeroLit; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDateTime dateExpiration) { this.dateExpiration = dateExpiration; }
    public LocalDateTime getDateArrivee() { return dateArrivee; }
    public void setDateArrivee(LocalDateTime dateArrivee) { this.dateArrivee = dateArrivee; }
}