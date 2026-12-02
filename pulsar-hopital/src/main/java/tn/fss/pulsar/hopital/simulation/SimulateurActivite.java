package tn.fss.pulsar.hopital.simulation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import tn.fss.pulsar.hopital.config.ProfilHopital;
import tn.fss.pulsar.hopital.dao.GestionnaireJpa;
import tn.fss.pulsar.hopital.model.EtatUrgences;
import tn.fss.pulsar.hopital.model.Lit;
import tn.fss.pulsar.hopital.model.ServiceHospitalier;
import tn.fss.pulsar.hopital.model.StatutLit;

import java.time.LocalTime;
import java.util.List;
import java.util.Random;

/**
 * Fait vivre l'hôpital : arrivées et sorties de patients hors PULSAR,
 * évolution des sorties prévues et du temps d'attente aux urgences.
 * Les lits RESERVES par PULSAR ne sont jamais touchés.
 */
public class SimulateurActivite implements Runnable {

    /** Taux d'occupation autour duquel chaque service tend à se stabiliser */
    private static final double TAUX_CIBLE = 0.85;

    private final ProfilHopital profil;
    private final Random hasard = new Random();

    public SimulateurActivite(ProfilHopital profil) {
        this.profil = profil;
    }

    @Override
    public void run() {
        try {
            simulerUnCycle();
        } catch (Exception e) {
            // Une erreur ne doit jamais arreter la simulation
            System.err.println("Simulation " + profil.getCode() + " : erreur ignoree (" + e.getMessage() + ")");
        }
    }

    private void simulerUnCycle() {
        EntityManager em = GestionnaireJpa.getEntityManager();
        int admissions = 0;
        int sorties = 0;
        try {
            em.getTransaction().begin();

            List<ServiceHospitalier> services = em.createQuery(
                    "SELECT s FROM ServiceHospitalier s", ServiceHospitalier.class).getResultList();

            for (ServiceHospitalier service : services) {
                List<Lit> lits = service.getLits();
                List<Lit> libres = lits.stream().filter(l -> l.getStatut() == StatutLit.LIBRE).toList();
                List<Lit> occupes = lits.stream().filter(l -> l.getStatut() == StatutLit.OCCUPE).toList();
                double taux = lits.isEmpty() ? 0 : (double) (lits.size() - libres.size()) / lits.size();

                // Plus le service est plein, plus les sorties sont probables (et inversement)
                double probaSortie = borner(0.30 + (taux - TAUX_CIBLE));
                double probaAdmission = borner(0.30 - (taux - TAUX_CIBLE));

                if (!occupes.isEmpty() && hasard.nextDouble() < probaSortie) {
                    occupes.get(hasard.nextInt(occupes.size())).setStatut(StatutLit.LIBRE);
                    sorties++;
                }
                if (!libres.isEmpty() && hasard.nextDouble() < probaAdmission) {
                    libres.get(hasard.nextInt(libres.size())).setStatut(StatutLit.OCCUPE);
                    admissions++;
                }
                service.setSortiesPrevues2h(hasard.nextInt(Math.min(3, occupes.size()) + 1));
            }

            // Attente aux urgences : variation de -10 a +10 minutes, entre 5 et 180 minutes
            EtatUrgences etat = em.createQuery("SELECT e FROM EtatUrgences e", EtatUrgences.class)
                    .getResultStream().findFirst().orElse(null);
            if (etat != null) {
                int attente = etat.getAttenteMoyenneMinutes() + hasard.nextInt(21) - 10;
                etat.setAttenteMoyenneMinutes(Math.max(5, Math.min(180, attente)));
            }

            em.getTransaction().commit();

            if (admissions + sorties > 0) {
                System.out.println("[" + LocalTime.now().withNano(0) + "] Simulation " + profil.getCode()
                        + " : " + admissions + " admission(s), " + sorties + " sortie(s)");
            }
        } catch (PersistenceException e) {
            // Un lit modifie au meme moment par une reservation PULSAR : @Version refuse ce cycle
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Simulation " + profil.getCode()
                    + " : conflit avec une reservation, cycle ignore (verrouillage optimiste).");
        } finally {
            em.close();
        }
    }

    private double borner(double probabilite) {
        return Math.max(0.05, Math.min(0.90, probabilite));
    }
}