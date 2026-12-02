package tn.fss.pulsar.hopital;

import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.hopital.config.InitialisationDonnees;
import tn.fss.pulsar.hopital.config.ProfilHopital;
import tn.fss.pulsar.hopital.dao.EquipementDAO;
import tn.fss.pulsar.hopital.dao.EtatUrgencesDAO;
import tn.fss.pulsar.hopital.dao.GestionnaireJpa;
import tn.fss.pulsar.hopital.dao.LitDAO;
import tn.fss.pulsar.hopital.dao.ServiceHospitalierDAO;
import tn.fss.pulsar.hopital.model.Equipement;
import tn.fss.pulsar.hopital.model.ServiceHospitalier;
import tn.fss.pulsar.hopital.model.StatutLit;

/**
 * Initialise la base d'un hôpital puis affiche son contenu.
 * Argument facultatif : le code de l'hôpital (CHU-HB par défaut).
 */
public class TestDonneesHopital {

    public static void main(String[] args) {
        ProfilHopital profil = args.length > 0 ? ProfilHopital.depuisCode(args[0]) : ProfilHopital.CHU_HB;
        System.out.println("=== " + profil.getNom() + " (" + profil.getCode() + ") ===");

        GestionnaireJpa.initialiser(profil);
        try {
            InitialisationDonnees.initialiserSiVide(profil);

            ServiceHospitalierDAO serviceDAO = new ServiceHospitalierDAO();
            LitDAO litDAO = new LitDAO();

            System.out.println("Services :");
            for (ServiceHospitalier service : serviceDAO.findAll()) {
                Specialite sp = service.getSpecialite();
                System.out.printf("  %-20s total=%3d  libres=%2d  occupes=%3d  garde=%s%n",
                        sp,
                        litDAO.compterTotal(sp),
                        litDAO.compterParStatut(sp, StatutLit.LIBRE),
                        litDAO.compterParStatut(sp, StatutLit.OCCUPE),
                        service.isSpecialisteDeGarde() ? "oui" : "non");
            }

            System.out.println("Equipements :");
            for (Equipement e : new EquipementDAO().findAll()) {
                System.out.println("  " + e.getType() + " : " + (e.isOperationnel() ? "operationnel" : "EN PANNE"));
            }

            System.out.println("Attente aux urgences : "
                    + new EtatUrgencesDAO().getEtat().getAttenteMoyenneMinutes() + " min");
        } finally {
            GestionnaireJpa.fermer();
        }
    }
}