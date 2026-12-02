package tn.fss.pulsar.hopital.dao;

import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.hopital.model.ServiceHospitalier;

public class ServiceHospitalierDAO extends GenericDAO<ServiceHospitalier> {

    public ServiceHospitalierDAO() {
        super(ServiceHospitalier.class);
    }

    public ServiceHospitalier findBySpecialite(Specialite specialite) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT s FROM ServiceHospitalier s WHERE s.specialite = :specialite",
                        ServiceHospitalier.class)
                .setParameter("specialite", specialite)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
}