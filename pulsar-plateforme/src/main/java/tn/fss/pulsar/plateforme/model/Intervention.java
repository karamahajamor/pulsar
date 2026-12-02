package tn.fss.pulsar.plateforme.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "intervention")
public class Intervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant transmis aux hôpitaux (clé d'idempotence des réservations) */
    @Column(nullable = false, unique = true, length = 30)
    private String codeIntervention;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ambulance_id")
    private Ambulance ambulance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Suspicion suspicion;

    /** Données anonymisées : ni nom ni identifiant du patient */
    @Column(nullable = false)
    private int agePatient;

    @Column(length = 1)
    private String sexe;

    @Column(nullable = false)
    private double latitudePatient;

    @Column(nullable = false)
    private double longitudePatient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutIntervention statut = StatutIntervention.CREEE;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "intervention", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateMesure ASC")
    private List<ConstantesVitales> constantes = new ArrayList<>();

    public Intervention() {
    }

    /** Ajoute une série de mesures en maintenant les deux côtés de la relation. */
    public void ajouterConstantes(ConstantesVitales mesures) {
        constantes.add(mesures);
        mesures.setIntervention(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodeIntervention() { return codeIntervention; }
    public void setCodeIntervention(String codeIntervention) { this.codeIntervention = codeIntervention; }

    public Ambulance getAmbulance() { return ambulance; }
    public void setAmbulance(Ambulance ambulance) { this.ambulance = ambulance; }

    public Suspicion getSuspicion() { return suspicion; }
    public void setSuspicion(Suspicion suspicion) { this.suspicion = suspicion; }

    public int getAgePatient() { return agePatient; }
    public void setAgePatient(int agePatient) { this.agePatient = agePatient; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public double getLatitudePatient() { return latitudePatient; }
    public void setLatitudePatient(double latitudePatient) { this.latitudePatient = latitudePatient; }

    public double getLongitudePatient() { return longitudePatient; }
    public void setLongitudePatient(double longitudePatient) { this.longitudePatient = longitudePatient; }

    public StatutIntervention getStatut() { return statut; }
    public void setStatut(StatutIntervention statut) { this.statut = statut; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public List<ConstantesVitales> getConstantes() { return constantes; }
    public void setConstantes(List<ConstantesVitales> constantes) { this.constantes = constantes; }
}