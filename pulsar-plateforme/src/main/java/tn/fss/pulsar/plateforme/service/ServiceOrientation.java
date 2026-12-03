package tn.fss.pulsar.plateforme.service;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import tn.fss.pulsar.plateforme.dao.DecisionOrientationDAO;
import tn.fss.pulsar.plateforme.dao.HopitalDAO;
import tn.fss.pulsar.plateforme.dao.InterventionDAO;
import tn.fss.pulsar.plateforme.model.DecisionOrientation;
import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.model.StatutIntervention;
import tn.fss.pulsar.plateforme.moteur.MoteurOrientation;
import tn.fss.pulsar.plateforme.moteur.ResultatOrientation;
import tn.fss.pulsar.plateforme.reseau.CollecteurCapacites;
import tn.fss.pulsar.plateforme.reseau.EtatReseau;

import java.time.LocalDateTime;

/**
 * Orchestration complète d'une orientation :
 * interrogation du réseau (SOAP) -> moteur intelligent -> enregistrement de la décision (JPA).
 */
public class ServiceOrientation {

    /** Convertisseur JSON partagé (sa création est coûteuse, il est réutilisable) */
    private static final Jsonb JSONB = JsonbBuilder.create();

    private final InterventionDAO interventionDAO = new InterventionDAO();
    private final HopitalDAO hopitalDAO = new HopitalDAO();
    private final DecisionOrientationDAO decisionDAO = new DecisionOrientationDAO();

    public ResultatOrientation orienter(Intervention intervention) {
        // 1) Etat du reseau en temps reel (appels SOAP paralleles + controles XSD/XPath)
        EtatReseau reseau = CollecteurCapacites.interrogerReseau();

        // 2) Decision du moteur intelligent
        ResultatOrientation resultat = MoteurOrientation.orienter(intervention, reseau);

        // 3) Enregistrement de la decision, avec son classement complet (tracabilite)
        DecisionOrientation decision = new DecisionOrientation();
        decision.setIntervention(intervention);
        if (resultat.getHopitalRecommande() != null) {
            decision.setHopitalChoisi(hopitalDAO.findByCode(resultat.getHopitalRecommande()));
        }
        decision.setScoreNews2(resultat.getScoreNews2());
        decision.setNiveauGravite(resultat.getNiveauGravite());
        decision.setScoreHopital(resultat.getScoreHopital());
        decision.setJustification(tronquer(resultat.getJustification(), 2000));
        decision.setClassement(JSONB.toJson(resultat.getClassement()));
        decision.setDateDecision(LocalDateTime.now());
        decision.setValideeParRegulateur(false);
        decision.setTypeDecision(resultat.getTypeDecision());
        decision.setSpecialiteRecommandee(resultat.getSpecialiteRecommandee());
        decision.setDureeTrajetMinutes(resultat.getDureeTrajetMinutes());
        decisionDAO.save(decision);

        // 4) L'intervention passe au statut ORIENTEE
        intervention.setStatut(StatutIntervention.ORIENTEE);
        interventionDAO.update(intervention);

        resultat.setDecisionId(decision.getId());
        return resultat;
    }

    private static String tronquer(String texte, int longueurMax) {
        return texte == null || texte.length() <= longueurMax ? texte : texte.substring(0, longueurMax);
    }
}