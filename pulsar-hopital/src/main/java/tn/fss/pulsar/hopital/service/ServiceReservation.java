package tn.fss.pulsar.hopital.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.hopital.config.ProfilHopital;
import tn.fss.pulsar.hopital.dao.GestionnaireJpa;
import tn.fss.pulsar.hopital.dao.ReservationDAO;
import tn.fss.pulsar.hopital.model.Lit;
import tn.fss.pulsar.hopital.model.Reservation;
import tn.fss.pulsar.hopital.model.StatutLit;
import tn.fss.pulsar.hopital.model.StatutReservation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/**
 * Logique métier des réservations de lits.
 * Gère l'idempotence, les conflits entre ambulances et l'expiration.
 */
public class ServiceReservation {

    /** Marge ajoutée au délai d'arrivée annoncé avant de libérer le lit */
    private static final int MARGE_MINUTES = 15;

    /** Nombre d'essais si deux demandes veulent le même lit au même moment */
    private static final int TENTATIVES_MAX = 3;

    private final ProfilHopital profil;
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public ServiceReservation(ProfilHopital profil) {
        this.profil = profil;
    }

    // ==================== PRE-RESERVATION ====================

    public ResultatReservation preReserver(String codeIntervention, Specialite specialite,
                                           int gravite, int delaiArriveeMinutes) {

        // 1) Idempotence : une demande deja traitee renvoie la meme reservation
        Reservation existante = reservationDAO.findByCodeIntervention(codeIntervention);
        if (existante != null) {
            return ResultatReservation.depuis(existante, profil, true, "DEJA_RESERVEE",
                    "Demande deja traitee : la reservation existante est renvoyee.");
        }

        // 2) Reservation, avec nouvel essai en cas de conflit sur un lit
        for (int tentative = 1; tentative <= TENTATIVES_MAX; tentative++) {
            EntityManager em = GestionnaireJpa.getEntityManager();
            try {
                em.getTransaction().begin();

                Lit lit = em.createQuery(
                                "SELECT l FROM Lit l JOIN FETCH l.service s "
                                        + "WHERE s.specialite = :specialite AND l.statut = :statut ORDER BY l.id",
                                Lit.class)
                        .setParameter("specialite", specialite)
                        .setParameter("statut", StatutLit.LIBRE)
                        .setMaxResults(1)
                        .getResultStream()
                        .findFirst()
                        .orElse(null);

                if (lit == null) {
                    em.getTransaction().rollback();
                    return ResultatReservation.echec(profil, "AUCUN_LIT_LIBRE",
                            "Aucun lit libre en " + specialite + ".");
                }

                lit.setStatut(StatutLit.RESERVE);

                LocalDateTime maintenant = LocalDateTime.now();
                Reservation reservation = new Reservation();
                reservation.setNumeroReservation(genererNumero());
                reservation.setCodeIntervention(codeIntervention);
                reservation.setLit(lit);
                reservation.setGravite(gravite);
                reservation.setStatut(StatutReservation.PRE_RESERVEE);
                reservation.setDateCreation(maintenant);
                reservation.setDateExpiration(maintenant.plusMinutes(delaiArriveeMinutes + MARGE_MINUTES));
                em.persist(reservation);

                // Si une autre demande a modifie ce lit entre-temps, @Version fait echouer ce commit
                em.getTransaction().commit();

                return ResultatReservation.depuis(reservation, profil, true, "PRE_RESERVEE",
                        "Lit " + lit.getNumero() + " reserve jusqu'a l'expiration indiquee.");

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                // Cas de deux demandes identiques simultanees : l'autre a deja cree la reservation
                Reservation deja = reservationDAO.findByCodeIntervention(codeIntervention);
                if (deja != null) {
                    return ResultatReservation.depuis(deja, profil, true, "DEJA_RESERVEE",
                            "Demande deja traitee : la reservation existante est renvoyee.");
                }
                System.out.println("Conflit sur un lit (tentative " + tentative + "/" + TENTATIVES_MAX
                        + "), nouvel essai...");
            } finally {
                em.close();
            }
        }
        return ResultatReservation.echec(profil, "CONFLIT",
                "Les lits disponibles ont ete pris par d'autres demandes. Reessayer.");
    }

    // ==================== CONFIRMATION / ANNULATION ====================

    public ResultatReservation confirmerArrivee(String numeroReservation) {
        return modifierPreReservation(numeroReservation, "CONFIRMEE", reservation -> {
            reservation.setStatut(StatutReservation.CONFIRMEE);
            reservation.setDateArrivee(LocalDateTime.now());
            reservation.getLit().setStatut(StatutLit.OCCUPE);
            return "Patient admis : lit " + reservation.getLit().getNumero() + " occupe.";
        });
    }

    public ResultatReservation annuler(String numeroReservation, String motif) {
        return modifierPreReservation(numeroReservation, "ANNULEE", reservation -> {
            reservation.setStatut(StatutReservation.ANNULEE);
            reservation.setMotifAnnulation(motif);
            reservation.getLit().setStatut(StatutLit.LIBRE);
            return "Reservation annulee : lit " + reservation.getLit().getNumero() + " libere.";
        });
    }

    /** Seule une reservation PRE_RESERVEE peut etre confirmee ou annulee. */
    private ResultatReservation modifierPreReservation(String numeroReservation, String codeSucces,
                                                       Function<Reservation, String> modification) {
        EntityManager em = GestionnaireJpa.getEntityManager();
        try {
            em.getTransaction().begin();
            Reservation reservation = chargerParNumero(em, numeroReservation);

            if (reservation == null) {
                em.getTransaction().rollback();
                return ResultatReservation.echec(profil, "INTROUVABLE",
                        "Aucune reservation portant le numero " + numeroReservation + ".");
            }
            if (reservation.getStatut() != StatutReservation.PRE_RESERVEE) {
                em.getTransaction().rollback();
                return ResultatReservation.depuis(reservation, profil, false, "STATUT_INVALIDE",
                        "Operation impossible : la reservation est deja " + reservation.getStatut() + ".");
            }

            String message = modification.apply(reservation);
            em.getTransaction().commit();
            return ResultatReservation.depuis(reservation, profil, true, codeSucces, message);

        } catch (PersistenceException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return ResultatReservation.echec(profil, "ERREUR", "Modification impossible : " + e.getMessage());
        } finally {
            em.close();
        }
    }

    // ==================== CONSULTATION ====================

    public ResultatReservation consulter(String numeroReservation) {
        Reservation reservation = reservationDAO.findByNumero(numeroReservation);
        if (reservation == null) {
            return ResultatReservation.echec(profil, "INTROUVABLE",
                    "Aucune reservation portant le numero " + numeroReservation + ".");
        }
        return ResultatReservation.depuis(reservation, profil, true,
                reservation.getStatut().name(), "Reservation trouvee.");
    }

    // ==================== EXPIRATION AUTOMATIQUE ====================

    /** Libère les lits des pré-réservations expirées. Renvoie le nombre de lits libérés. */
    public int libererReservationsExpirees() {
        EntityManager em = GestionnaireJpa.getEntityManager();
        try {
            em.getTransaction().begin();
            List<Reservation> expirees = em.createQuery(
                            "SELECT r FROM Reservation r JOIN FETCH r.lit "
                                    + "WHERE r.statut = :statut AND r.dateExpiration < :maintenant",
                            Reservation.class)
                    .setParameter("statut", StatutReservation.PRE_RESERVEE)
                    .setParameter("maintenant", LocalDateTime.now())
                    .getResultList();

            for (Reservation reservation : expirees) {
                reservation.setStatut(StatutReservation.EXPIREE);
                reservation.getLit().setStatut(StatutLit.LIBRE);
            }
            em.getTransaction().commit();
            return expirees.size();

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // ==================== OUTILS ====================

    private Reservation chargerParNumero(EntityManager em, String numeroReservation) {
        return em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.lit l JOIN FETCH l.service "
                                + "WHERE r.numeroReservation = :numero",
                        Reservation.class)
                .setParameter("numero", numeroReservation)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    /** Ex : RES-CHU-HB-4F9A1C */
    private String genererNumero() {
        return "RES-" + profil.getCode() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}