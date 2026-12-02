package tn.fss.pulsar.hopital.config;

import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.commun.modele.TypeEquipement;
import tn.fss.pulsar.hopital.dao.EquipementDAO;
import tn.fss.pulsar.hopital.dao.EtatUrgencesDAO;
import tn.fss.pulsar.hopital.dao.ServiceHospitalierDAO;
import tn.fss.pulsar.hopital.model.Equipement;
import tn.fss.pulsar.hopital.model.EtatUrgences;
import tn.fss.pulsar.hopital.model.Lit;
import tn.fss.pulsar.hopital.model.ServiceHospitalier;
import tn.fss.pulsar.hopital.model.StatutLit;

/**
 * Remplit la base d'un hôpital lors de son tout premier démarrage.
 * Si la base contient déjà des données, rien n'est modifié.
 */
public final class InitialisationDonnees {

    private static final ServiceHospitalierDAO serviceDAO = new ServiceHospitalierDAO();
    private static final EquipementDAO equipementDAO = new EquipementDAO();
    private static final EtatUrgencesDAO urgencesDAO = new EtatUrgencesDAO();

    private InitialisationDonnees() {
    }

    public static void initialiserSiVide(ProfilHopital profil) {
        if (serviceDAO.count() > 0) {
            System.out.println("Base " + profil.getNomBase() + " deja initialisee : aucune modification.");
            return;
        }
        System.out.println("Initialisation de la base " + profil.getNomBase() + "...");

        switch (profil) {
            case CHU_HB -> {
                // specialite, lits total, lits libres, specialiste de garde, sorties prevues 2h
                creerService(Specialite.CARDIOLOGIE, 24, 2, true, 1);
                creerService(Specialite.NEUROLOGIE, 18, 1, true, 2);
                creerService(Specialite.REANIMATION, 12, 0, true, 1);
                creerService(Specialite.TRAUMATOLOGIE, 30, 4, false, 0);
                creerService(Specialite.NEUROCHIRURGIE, 10, 1, true, 0);
                creerEquipement(TypeEquipement.SCANNER, true);
                creerEquipement(TypeEquipement.IRM, true);
                creerEquipement(TypeEquipement.SALLE_CATHETERISME, true);
                creerEquipement(TypeEquipement.BLOC_OPERATOIRE, true);
                creerEquipement(TypeEquipement.RESPIRATEUR, true);
                urgencesDAO.save(new EtatUrgences(45));
            }
            case CHU_HC -> {
                creerService(Specialite.CARDIOLOGIE, 20, 3, true, 1);
                creerService(Specialite.NEUROLOGIE, 16, 3, true, 0);
                creerService(Specialite.PEDIATRIE, 25, 6, true, 2);
                creerService(Specialite.MATERNITE, 28, 5, true, 1);
                creerService(Specialite.REANIMATION, 10, 2, true, 0);
                creerEquipement(TypeEquipement.SCANNER, false); // en panne : sert dans la demo AVC
                creerEquipement(TypeEquipement.BLOC_OPERATOIRE, true);
                creerEquipement(TypeEquipement.RESPIRATEUR, true);
                urgencesDAO.save(new EtatUrgences(25));
            }
            case CLINIQUE -> {
                creerService(Specialite.CARDIOLOGIE, 8, 2, true, 0);
                creerService(Specialite.CHIRURGIE_GENERALE, 12, 3, true, 1);
                creerService(Specialite.MATERNITE, 10, 2, false, 0);
                creerEquipement(TypeEquipement.SCANNER, true);
                creerEquipement(TypeEquipement.IRM, true);
                creerEquipement(TypeEquipement.SALLE_CATHETERISME, true);
                creerEquipement(TypeEquipement.BLOC_OPERATOIRE, true);
                urgencesDAO.save(new EtatUrgences(15));
            }
        }
        System.out.println("Initialisation terminee.");
    }

    /**
     * Crée un service avec ses lits : les premiers sont LIBRES, les autres OCCUPES.
     * Numéros des lits : CARDIOLO-01, CARDIOLO-02, ...
     */
    private static void creerService(Specialite specialite, int litsTotal, int litsLibres,
                                     boolean specialisteDeGarde, int sortiesPrevues2h) {
        ServiceHospitalier service = new ServiceHospitalier(specialite, specialisteDeGarde);
        service.setSortiesPrevues2h(sortiesPrevues2h);

        String prefixe = specialite.name().substring(0, Math.min(8, specialite.name().length()));
        for (int i = 1; i <= litsTotal; i++) {
            Lit lit = new Lit(String.format("%s-%02d", prefixe, i));
            lit.setStatut(i <= litsLibres ? StatutLit.LIBRE : StatutLit.OCCUPE);
            service.ajouterLit(lit);
        }
        // Grace a cascade = ALL, enregistrer le service enregistre aussi tous ses lits
        serviceDAO.save(service);
    }

    private static void creerEquipement(TypeEquipement type, boolean operationnel) {
        equipementDAO.save(new Equipement(type, operationnel));
    }
}