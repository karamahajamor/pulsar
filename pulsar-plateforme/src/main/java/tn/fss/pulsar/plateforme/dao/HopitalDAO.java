package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.Hopital;

import java.util.List;

public class HopitalDAO extends GenericDAO<Hopital> {

    public HopitalDAO() {
        super(Hopital.class);
    }

    public Hopital findByCode(String code) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT h FROM Hopital h WHERE h.code = :code", Hopital.class)
                .setParameter("code", code)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public List<Hopital> findActifs() {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT h FROM Hopital h WHERE h.actif = true ORDER BY h.code", Hopital.class)
                .getResultList());
    }
}