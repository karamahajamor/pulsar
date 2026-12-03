package tn.fss.pulsar.plateforme.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String identifiant;

    @Column(nullable = false, length = 100)
    private String nomComplet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Role role;

    /** Pour le rôle HOPITAL : l'établissement auquel l'utilisateur est rattaché */
    @Column(length = 20)
    private String codeHopital;

    /** Jamais le mot de passe lui-même : seulement son empreinte (itérations:sel:hachage) */
    @JsonbTransient
    @Column(nullable = false, length = 200)
    private String motDePasseHache;

    @Column(nullable = false)
    private boolean actif = true;

    public Utilisateur() {
    }

    public Utilisateur(String identifiant, String nomComplet, Role role, String codeHopital, String motDePasseHache) {
        this.identifiant = identifiant;
        this.nomComplet = nomComplet;
        this.role = role;
        this.codeHopital = codeHopital;
        this.motDePasseHache = motDePasseHache;
    }

    public Long getId() { return id; }

    public String getIdentifiant() { return identifiant; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getCodeHopital() { return codeHopital; }
    public void setCodeHopital(String codeHopital) { this.codeHopital = codeHopital; }

    public String getMotDePasseHache() { return motDePasseHache; }
    public void setMotDePasseHache(String motDePasseHache) { this.motDePasseHache = motDePasseHache; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}