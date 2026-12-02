package tn.fss.pulsar.hopital.model;

import jakarta.persistence.*;
import tn.fss.pulsar.commun.modele.TypeEquipement;

@Entity
@Table(name = "equipement")
public class Equipement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private TypeEquipement type;

    @Column(nullable = false)
    private boolean operationnel;

    public Equipement() {
    }

    public Equipement(TypeEquipement type, boolean operationnel) {
        this.type = type;
        this.operationnel = operationnel;
    }

    public Long getId() { return id; }

    public TypeEquipement getType() { return type; }
    public void setType(TypeEquipement type) { this.type = type; }

    public boolean isOperationnel() { return operationnel; }
    public void setOperationnel(boolean operationnel) { this.operationnel = operationnel; }
}