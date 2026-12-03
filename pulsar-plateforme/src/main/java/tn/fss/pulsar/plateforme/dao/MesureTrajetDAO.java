package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.MesureTrajet;

import java.util.List;

public class MesureTrajetDAO extends GenericDAO<MesureTrajet> {

    public MesureTrajetDAO() {
        super(MesureTrajet.class);
    }

    /** Les N mesures les plus récentes d'une tranche horaire. */
    public List<MesureTrajet> findDernieres(String trancheHoraire, int nombre) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT m FROM MesureTrajet m WHERE m.trancheHoraire = :tranche ORDER BY m.dateMesure DESC",
                        MesureTrajet.class)
                .setParameter("tranche", trancheHoraire)
                .setMaxResults(nombre)
                .getResultList());
    }
}