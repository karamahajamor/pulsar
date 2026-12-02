package tn.fss.pulsar.hopital.dao;

import tn.fss.pulsar.hopital.model.EtatUrgences;

public class EtatUrgencesDAO extends GenericDAO<EtatUrgences> {

    public EtatUrgencesDAO() {
        super(EtatUrgences.class);
    }

    /** L'état des urgences est stocké sur une seule ligne. */
    public EtatUrgences getEtat() {
        return findAll().stream().findFirst().orElse(null);
    }
}