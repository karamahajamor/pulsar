package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.Ambulance;
import tn.fss.pulsar.plateforme.model.StatutAmbulance;

import java.util.List;

public class AmbulanceDAO extends GenericDAO<Ambulance> {

    public AmbulanceDAO() {
        super(Ambulance.class);
    }

    public Ambulance findByImmatriculation(String immatriculation) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT a FROM Ambulance a WHERE a.immatriculation = :immatriculation", Ambulance.class)
                .setParameter("immatriculation", immatriculation)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public List<Ambulance> findDisponibles() {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT a FROM Ambulance a WHERE a.statut = :statut", Ambulance.class)
                .setParameter("statut", StatutAmbulance.DISPONIBLE)
                .getResultList());
    }
}