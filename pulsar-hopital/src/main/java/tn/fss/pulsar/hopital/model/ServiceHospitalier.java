package tn.fss.pulsar.hopital.model;

import jakarta.persistence.*;
import tn.fss.pulsar.commun.modele.Specialite;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "service_hospitalier")
public class ServiceHospitalier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private Specialite specialite;

    @Column(nullable = false)
    private boolean specialisteDeGarde;

    @Column(nullable = false)
    private int sortiesPrevues2h;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lit> lits = new ArrayList<>();

    public ServiceHospitalier() {
    }

    public ServiceHospitalier(Specialite specialite, boolean specialisteDeGarde) {
        this.specialite = specialite;
        this.specialisteDeGarde = specialisteDeGarde;
    }

    /** Ajoute un lit en maintenant les deux côtés de la relation. */
    public void ajouterLit(Lit lit) {
        lits.add(lit);
        lit.setService(this);
    }

    public Long getId() { return id; }

    public Specialite getSpecialite() { return specialite; }
    public void setSpecialite(Specialite specialite) { this.specialite = specialite; }

    public boolean isSpecialisteDeGarde() { return specialisteDeGarde; }
    public void setSpecialisteDeGarde(boolean specialisteDeGarde) { this.specialisteDeGarde = specialisteDeGarde; }

    public int getSortiesPrevues2h() { return sortiesPrevues2h; }
    public void setSortiesPrevues2h(int sortiesPrevues2h) { this.sortiesPrevues2h = sortiesPrevues2h; }

    public List<Lit> getLits() { return lits; }
}