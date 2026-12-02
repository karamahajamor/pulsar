package tn.fss.pulsar.hopital.model;

import jakarta.persistence.*;

@Entity
@Table(name = "lit")
public class Lit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutLit statut = StatutLit.LIBRE;

    /**
     * Verrouillage optimiste : si deux ambulances tentent de réserver
     * le même lit au même moment, la seconde modification est refusée.
     */
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id")
    private ServiceHospitalier service;

    public Lit() {
    }

    public Lit(String numero) {
        this.numero = numero;
    }

    public Long getId() { return id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public StatutLit getStatut() { return statut; }
    public void setStatut(StatutLit statut) { this.statut = statut; }

    public Long getVersion() { return version; }

    public ServiceHospitalier getService() { return service; }
    public void setService(ServiceHospitalier service) { this.service = service; }
}