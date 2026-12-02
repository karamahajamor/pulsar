package tn.fss.pulsar.hopital.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numéro communiqué à l'ambulance, ex : RES-CHU-HB-0001 */
    @Column(nullable = false, unique = true, length = 40)
    private String numeroReservation;

    /**
     * Identifiant de l'intervention côté plateforme.
     * Unique : si la plateforme renvoie deux fois la même demande
     * (panne réseau), on ne crée pas deux réservations (idempotence).
     */
    @Column(nullable = false, unique = true, length = 40)
    private String codeIntervention;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lit_id")
    private Lit lit;

    /** Score de gravité du patient transmis par la plateforme */
    @Column(nullable = false)
    private int gravite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutReservation statut = StatutReservation.PRE_RESERVEE;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    /** Au-delà de cette date, le lit est libéré automatiquement */
    @Column(nullable = false)
    private LocalDateTime dateExpiration;

    private LocalDateTime dateArrivee;

    @Column(length = 255)
    private String motifAnnulation;

    public Reservation() {
    }

    public Long getId() { return id; }

    public String getNumeroReservation() { return numeroReservation; }
    public void setNumeroReservation(String numeroReservation) { this.numeroReservation = numeroReservation; }

    public String getCodeIntervention() { return codeIntervention; }
    public void setCodeIntervention(String codeIntervention) { this.codeIntervention = codeIntervention; }

    public Lit getLit() { return lit; }
    public void setLit(Lit lit) { this.lit = lit; }

    public int getGravite() { return gravite; }
    public void setGravite(int gravite) { this.gravite = gravite; }

    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDateTime dateExpiration) { this.dateExpiration = dateExpiration; }

    public LocalDateTime getDateArrivee() { return dateArrivee; }
    public void setDateArrivee(LocalDateTime dateArrivee) { this.dateArrivee = dateArrivee; }

    public String getMotifAnnulation() { return motifAnnulation; }
    public void setMotifAnnulation(String motifAnnulation) { this.motifAnnulation = motifAnnulation; }
}