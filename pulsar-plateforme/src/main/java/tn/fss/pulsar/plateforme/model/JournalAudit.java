package tn.fss.pulsar.plateforme.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Une action effectuée sur l'API : qui, quoi, quand, avec quel résultat.
 */
@Entity
@Table(name = "journal_audit")
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateAction;

    @Column(nullable = false, length = 40)
    private String identifiant;

    @Column(length = 15)
    private String role;

    @Column(nullable = false, length = 10)
    private String methode;

    @Column(nullable = false, length = 255)
    private String chemin;

    @Column(nullable = false)
    private int statutHttp;

    private long dureeMs;

    public JournalAudit() {
    }

    public Long getId() { return id; }

    public LocalDateTime getDateAction() { return dateAction; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }

    public String getIdentifiant() { return identifiant; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getMethode() { return methode; }
    public void setMethode(String methode) { this.methode = methode; }

    public String getChemin() { return chemin; }
    public void setChemin(String chemin) { this.chemin = chemin; }

    public int getStatutHttp() { return statutHttp; }
    public void setStatutHttp(int statutHttp) { this.statutHttp = statutHttp; }

    public long getDureeMs() { return dureeMs; }
    public void setDureeMs(long dureeMs) { this.dureeMs = dureeMs; }
}