package tn.fss.pulsar.plateforme.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "hopital")
public class Hopital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    /** Adresse du service SOAP de l'établissement */
    @Column(nullable = false, length = 255)
    private String urlService;

    /** Un établissement inactif est ignoré par le moteur */
    @Column(nullable = false)
    private boolean actif = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutConnexion statutConnexion = StatutConnexion.INCONNU;

    private LocalDateTime derniereSynchronisation;

    public Hopital() {
    }

    public Hopital(String code, String nom, String type, double latitude, double longitude, String urlService) {
        this.code = code;
        this.nom = nom;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.urlService = urlService;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getUrlService() { return urlService; }
    public void setUrlService(String urlService) { this.urlService = urlService; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public StatutConnexion getStatutConnexion() { return statutConnexion; }
    public void setStatutConnexion(StatutConnexion statutConnexion) { this.statutConnexion = statutConnexion; }

    public LocalDateTime getDerniereSynchronisation() { return derniereSynchronisation; }
    public void setDerniereSynchronisation(LocalDateTime derniereSynchronisation) { this.derniereSynchronisation = derniereSynchronisation; }
}