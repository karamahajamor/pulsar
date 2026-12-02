
package tn.fss.pulsar.hopital.dao;

import tn.fss.pulsar.commun.modele.TypeEquipement;
import tn.fss.pulsar.hopital.model.Equipement;

public class EquipementDAO extends GenericDAO<Equipement> {

    public EquipementDAO() {
        super(Equipement.class);
    }

    public Equipement findByType(TypeEquipement type) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT e FROM Equipement e WHERE e.type = :type", Equipement.class)
                .setParameter("type", type)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
}