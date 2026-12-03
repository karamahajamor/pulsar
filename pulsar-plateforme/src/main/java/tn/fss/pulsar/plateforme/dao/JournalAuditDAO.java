package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.JournalAudit;

import java.util.List;

public class JournalAuditDAO extends GenericDAO<JournalAudit> {

    public JournalAuditDAO() {
        super(JournalAudit.class);
    }

    public List<JournalAudit> findDernieres(int nombre) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT j FROM JournalAudit j ORDER BY j.dateAction DESC", JournalAudit.class)
                .setMaxResults(nombre)
                .getResultList());
    }
}