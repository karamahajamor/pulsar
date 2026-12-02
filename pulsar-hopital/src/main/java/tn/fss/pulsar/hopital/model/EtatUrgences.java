package tn.fss.pulsar.hopital.model;

import jakarta.persistence.*;

/**
 * État courant du service des urgences (une seule ligne en base).
 */
@Entity
@Table(name = "etat_urgences")
public class EtatUrgences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int attenteMoyenneMinutes;

    public EtatUrgences() {
    }

    public EtatUrgences(int attenteMoyenneMinutes) {
        this.attenteMoyenneMinutes = attenteMoyenneMinutes;
    }

    public Long getId() { return id; }

    public int getAttenteMoyenneMinutes() { return attenteMoyenneMinutes; }
    public void setAttenteMoyenneMinutes(int attenteMoyenneMinutes) { this.attenteMoyenneMinutes = attenteMoyenneMinutes; }
}
