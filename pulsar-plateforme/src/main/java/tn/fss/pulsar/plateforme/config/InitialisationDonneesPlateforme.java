package tn.fss.pulsar.plateforme.config;

import tn.fss.pulsar.plateforme.dao.AmbulanceDAO;
import tn.fss.pulsar.plateforme.dao.HopitalDAO;
import tn.fss.pulsar.plateforme.model.Ambulance;
import tn.fss.pulsar.plateforme.model.Hopital;

/**
 * Annuaire initial du réseau PULSAR : les 3 établissements et la flotte d'ambulances.
 */
public final class InitialisationDonneesPlateforme {

    private InitialisationDonneesPlateforme() {
    }

    public static void initialiserSiVide() {
        HopitalDAO hopitalDAO = new HopitalDAO();
        AmbulanceDAO ambulanceDAO = new AmbulanceDAO();

        if (hopitalDAO.count() == 0) {
            hopitalDAO.save(new Hopital("CHU-HB", "CHU Habib Bourguiba", "CHU",
                    34.7353, 10.7499, "http://localhost:8081/pulsar/hopital"));
            hopitalDAO.save(new Hopital("CHU-HC", "CHU Hedi Chaker", "CHU",
                    34.7432, 10.7445, "http://localhost:8082/pulsar/hopital"));
            hopitalDAO.save(new Hopital("CLIN-SC", "Clinique Sfax Centre", "CLINIQUE_PRIVEE",
                    34.7400, 10.7600, "http://localhost:8083/pulsar/hopital"));
            System.out.println("PULSAR : annuaire des hopitaux initialise (3 etablissements).");
        }

        if (ambulanceDAO.count() == 0) {
            ambulanceDAO.save(new Ambulance("SAMU-SFX-01", 34.7406, 10.7603));
            ambulanceDAO.save(new Ambulance("SAMU-SFX-02", 34.7950, 10.7450));
            ambulanceDAO.save(new Ambulance("SAMU-SFX-03", 34.6700, 10.7000));
            ambulanceDAO.save(new Ambulance("PROTCIV-SFX-04", 34.7600, 10.6900));
            System.out.println("PULSAR : flotte d'ambulances initialisee (4 vehicules).");
        }
    }
}