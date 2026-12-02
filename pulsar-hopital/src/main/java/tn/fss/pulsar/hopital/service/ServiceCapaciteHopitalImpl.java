package tn.fss.pulsar.hopital.service;

import jakarta.jws.WebService;
import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.hopital.config.ProfilHopital;

import java.time.LocalTime;
import java.util.Arrays;

@WebService(
        endpointInterface = "tn.fss.pulsar.hopital.service.ServiceCapaciteHopital",
        serviceName = "ServiceCapaciteHopitalService",
        portName = "ServiceCapaciteHopitalPort",
        targetNamespace = "http://pulsar.fss.tn/hopital")
public class ServiceCapaciteHopitalImpl implements ServiceCapaciteHopital {

    private final ProfilHopital profil;
    private final GenerateurBulletin generateur;
    private final ServiceReservation reservations;

    public ServiceCapaciteHopitalImpl(ProfilHopital profil) {
        this.profil = profil;
        this.generateur = new GenerateurBulletin(profil);
        this.reservations = new ServiceReservation(profil);
    }

    @Override
    public String getBulletinCapacite() {
        journaliser("getBulletinCapacite", "");
        return generateur.genererBulletin();
    }

    @Override
    public ResultatReservation preReserverLit(String codeIntervention, Specialite specialite,
                                              int gravite, int delaiArriveeMinutes)
            throws DemandeInvalideException {
        exigerTexte(codeIntervention, "codeIntervention");
        if (specialite == null) {
            throw new DemandeInvalideException("specialite absente ou inconnue. Valeurs possibles : "
                    + Arrays.toString(Specialite.values()));
        }
        if (gravite < 0 || gravite > 20) {
            throw new DemandeInvalideException("gravite doit etre comprise entre 0 et 20 (score NEWS2).");
        }
        if (delaiArriveeMinutes < 1 || delaiArriveeMinutes > 240) {
            throw new DemandeInvalideException("delaiArriveeMinutes doit etre compris entre 1 et 240.");
        }
        journaliser("preReserverLit", codeIntervention + " " + specialite + " gravite=" + gravite);
        return reservations.preReserver(codeIntervention.trim(), specialite, gravite, delaiArriveeMinutes);
    }

    @Override
    public ResultatReservation confirmerArrivee(String numeroReservation) throws DemandeInvalideException {
        exigerTexte(numeroReservation, "numeroReservation");
        journaliser("confirmerArrivee", numeroReservation);
        return reservations.confirmerArrivee(numeroReservation.trim());
    }

    @Override
    public ResultatReservation annulerReservation(String numeroReservation, String motif)
            throws DemandeInvalideException {
        exigerTexte(numeroReservation, "numeroReservation");
        exigerTexte(motif, "motif");
        journaliser("annulerReservation", numeroReservation + " motif=" + motif);
        return reservations.annuler(numeroReservation.trim(), motif.trim());
    }

    @Override
    public ResultatReservation consulterReservation(String numeroReservation) throws DemandeInvalideException {
        exigerTexte(numeroReservation, "numeroReservation");
        journaliser("consulterReservation", numeroReservation);
        return reservations.consulter(numeroReservation.trim());
    }

    private void exigerTexte(String valeur, String nomParametre) throws DemandeInvalideException {
        if (valeur == null || valeur.isBlank()) {
            throw new DemandeInvalideException("Le parametre " + nomParametre + " est obligatoire.");
        }
    }

    /** Trace de chaque appel recu (besoin non fonctionnel de tracabilite). */
    private void journaliser(String operation, String details) {
        System.out.println("[" + LocalTime.now().withNano(0) + "] " + profil.getCode()
                + " <- " + operation + " " + details);
    }
}