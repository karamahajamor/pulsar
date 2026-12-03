package tn.fss.pulsar.plateforme.moteur;

import tn.fss.pulsar.plateforme.model.ConstantesVitales;
import tn.fss.pulsar.plateforme.model.Intervention;
import tn.fss.pulsar.plateforme.reseau.EtatHopital;
import tn.fss.pulsar.plateforme.reseau.EtatReseau;
import tn.fss.pulsar.plateforme.reseau.EtatService;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Moteur intelligent d'orientation :
 * gravité (NEWS2) -> besoins -> filtrage -> prédiction -> score adaptatif -> justification.
 */
public final class MoteurOrientation {

    private MoteurOrientation() {
    }

    public static ResultatOrientation orienter(Intervention intervention, EtatReseau reseau) {
        long debut = System.currentTimeMillis();
        LocalTime heure = LocalTime.now();

        // ---------- 1) Gravite, a partir des mesures les plus recentes ----------
        List<ConstantesVitales> mesures = intervention.getConstantes();
        ConstantesVitales dernieresMesures = mesures.get(mesures.size() - 1);
        ResultatGravite gravite = EvaluateurNews2.evaluer(dernieresMesures);

        // ---------- 2) Besoins medicaux ----------
        BesoinsMedicaux besoins = BesoinsMedicaux.pour(intervention.getSuspicion(), gravite.getNiveau());

        // ---------- 3, 4, 5) Evaluation de chaque hopital ----------
        List<CandidatHopital> classement = new ArrayList<>();
        for (EtatHopital etat : reseau.getHopitaux()) {
            classement.add(evaluer(etat, intervention, besoins, gravite.getNiveau(), heure));
        }
        // Eligibles d'abord (meilleur score en tete), puis les hopitaux ecartes
        classement.sort(Comparator
                .comparing(CandidatHopital::isEligible).reversed()
                .thenComparing(c -> c.getScoreTotal() == null ? 0.0 : c.getScoreTotal(), Comparator.reverseOrder()));

        // ---------- Construction du resultat ----------
        ResultatOrientation resultat = new ResultatOrientation();
        resultat.setCodeIntervention(intervention.getCodeIntervention());
        resultat.setSuspicion(intervention.getSuspicion().name());
        resultat.setScoreNews2(gravite.getScoreNews2());
        resultat.setNiveauGravite(gravite.getNiveau().name());
        resultat.setDetailsGravite(gravite.getDetails());
        resultat.setBesoins(besoins.getDescription());
        resultat.setSpecialitesRequises(besoins.getSpecialites());
        resultat.setEquipementsRequis(besoins.getEquipements());
        resultat.setClassement(classement);
        resultat.setNombreHopitauxEvalues(classement.size());

        CandidatHopital meilleur = classement.stream().filter(CandidatHopital::isEligible).findFirst().orElse(null);

        if (meilleur != null) {
            resultat.setTypeDecision("ORIENTATION");
            resultat.setHopitalRecommande(meilleur.getCode());
            resultat.setNomHopitalRecommande(meilleur.getNom());
            resultat.setSpecialiteRecommandee(meilleur.getSpecialiteRetenue());
            resultat.setDureeTrajetMinutes(meilleur.getDureeTrajetMinutes());
            resultat.setScoreHopital(meilleur.getScoreTotal());
        } else {
            // ---------- Plan B : stabilisation dans l'etablissement le plus proche ----------
            CandidatHopital stabilisation = chercherStabilisation(reseau, intervention, heure);
            if (stabilisation != null) {
                resultat.setTypeDecision("STABILISATION");
                resultat.setHopitalRecommande(stabilisation.getCode());
                resultat.setNomHopitalRecommande(stabilisation.getNom());
                resultat.setSpecialiteRecommandee(stabilisation.getSpecialiteRetenue());
                resultat.setDureeTrajetMinutes(stabilisation.getDureeTrajetMinutes());
            } else {
                resultat.setTypeDecision("AUCUNE_SOLUTION");
            }
        }

        resultat.setJustification(construireJustification(resultat, gravite, besoins, classement));
        resultat.setDureeCalculMs(System.currentTimeMillis() - debut);
        return resultat;
    }

    // =====================================================================
    // Evaluation d'un hopital : contraintes obligatoires puis score
    // =====================================================================
    private static CandidatHopital evaluer(EtatHopital etat, Intervention intervention, BesoinsMedicaux besoins,
                                           NiveauGravite niveau, LocalTime heure) {
        // Contrainte : hopital joignable et bulletin fiable
        if (!etat.isUtilisable()) {
            return CandidatHopital.exclu(etat, "Indisponible (" + etat.getStatut() + ")");
        }

        // Contrainte : equipements operationnels
        for (String equipement : besoins.getEquipements()) {
            if (!etat.getEquipementsOperationnels().contains(equipement)) {
                String raison = etat.getEquipementsEnPanne().contains(equipement)
                        ? equipement + " hors service"
                        : "Pas de " + equipement;
                return CandidatHopital.exclu(etat, raison);
            }
        }

        // Contrainte : un service adapte, avec un lit libre (et un specialiste si necessaire)
        EtatService serviceRetenu = null;
        List<String> raisons = new ArrayList<>();
        for (String specialite : besoins.getSpecialites()) {
            EtatService service = etat.trouverService(specialite);
            if (service == null) {
                raisons.add("Pas de service " + specialite);
            } else if (besoins.isSpecialisteObligatoire() && !service.isSpecialisteDeGarde()) {
                raisons.add("Aucun specialiste de garde en " + specialite);
            } else if (service.getLitsDisponibles() < 1) {
                raisons.add("Aucun lit libre en " + specialite);
            } else {
                serviceRetenu = service;
                break;
            }
        }
        if (serviceRetenu == null) {
            return CandidatHopital.exclu(etat, String.join(" ; ", raisons));
        }

        // Contrainte : delai de transport compatible avec la pathologie
        double distance = EstimateurTrajet.distanceKm(intervention.getLatitudePatient(),
                intervention.getLongitudePatient(), etat.getLatitude(), etat.getLongitude());
        int duree = EstimateurTrajet.dureeTrajetMinutes(distance, heure);
        if (duree > besoins.getFenetreMinutes()) {
            return CandidatHopital.exclu(etat, "Trop eloigne : " + duree + " min de trajet pour une fenetre de "
                    + besoins.getFenetreMinutes() + " min");
        }

        // Prediction : lits libres a l'arrivee = libres + sorties prevues pendant le trajet
        double litsPrevus = serviceRetenu.getLitsDisponibles()
                + serviceRetenu.getSortiesPrevues2h() * Math.min(duree, 120) / 120.0;

        // Criteres, chacun entre 0 et 1
        double scoreTemps = Math.max(0.0, 1.0 - (double) duree / besoins.getFenetreMinutes());
        double scoreCapacite = Math.min(1.0, litsPrevus / 5.0);
        double scoreCharge = 0.5 * scoreAlerte(etat.getNiveauAlerte())
                + 0.5 * (1.0 - Math.min(valeur(etat.getAttenteUrgencesMinutes()), 120) / 120.0);
        double scoreGarde = serviceRetenu.isSpecialisteDeGarde() ? 1.0 : 0.0;

        // Ponderation adaptative selon la gravite
        double[] poids = poids(niveau);
        double scoreTotal = 100.0 * (poids[0] * scoreTemps + poids[1] * scoreCapacite
                + poids[2] * scoreCharge + poids[3] * scoreGarde);

        return CandidatHopital.eligible(etat, serviceRetenu.getSpecialite(), serviceRetenu.getLitsDisponibles(),
                litsPrevus, distance, duree, serviceRetenu.isSpecialisteDeGarde(),
                scoreTemps, scoreCapacite, scoreCharge, scoreGarde, scoreTotal);
    }

    /** Poids : [temps, capacite, charge de l'hopital, specialiste de garde] (somme = 1). */
    static double[] poids(NiveauGravite niveau) {
        return switch (niveau) {
            case CRITIQUE -> new double[]{0.55, 0.20, 0.10, 0.15};
            case ELEVE -> new double[]{0.45, 0.25, 0.15, 0.15};
            case MODERE -> new double[]{0.30, 0.30, 0.25, 0.15};
            case FAIBLE -> new double[]{0.20, 0.30, 0.35, 0.15};
        };
    }

    private static double scoreAlerte(String niveauAlerte) {
        if (niveauAlerte == null) {
            return 0.5;
        }
        return switch (niveauAlerte) {
            case "NORMAL" -> 1.0;
            case "TENSION" -> 0.5;
            default -> 0.1; // SATURATION
        };
    }

    private static int valeur(Integer nombre) {
        return nombre == null ? 0 : nombre;
    }

    // =====================================================================
    // Plan B : etablissement le plus proche ayant un lit pour stabiliser
    // =====================================================================
    private static CandidatHopital chercherStabilisation(EtatReseau reseau, Intervention intervention, LocalTime heure) {
        CandidatHopital meilleur = null;
        for (EtatHopital etat : reseau.getHopitaux()) {
            if (!etat.isUtilisable()) {
                continue;
            }
            // Reanimation en priorite, sinon le service ayant le plus de lits libres
            EtatService service = etat.trouverService("REANIMATION");
            if (service == null || service.getLitsDisponibles() < 1) {
                service = etat.getServices().stream()
                        .filter(s -> s.getLitsDisponibles() > 0)
                        .max(Comparator.comparingInt(EtatService::getLitsDisponibles))
                        .orElse(null);
            }
            if (service == null) {
                continue;
            }
            double distance = EstimateurTrajet.distanceKm(intervention.getLatitudePatient(),
                    intervention.getLongitudePatient(), etat.getLatitude(), etat.getLongitude());
            int duree = EstimateurTrajet.dureeTrajetMinutes(distance, heure);
            if (meilleur == null || duree < meilleur.getDureeTrajetMinutes()) {
                meilleur = CandidatHopital.eligible(etat, service.getSpecialite(), service.getLitsDisponibles(),
                        service.getLitsDisponibles(), distance, duree, service.isSpecialisteDeGarde(),
                        0, 0, 0, 0, 0);
            }
        }
        return meilleur;
    }

    // =====================================================================
    // Justification lisible par le medecin regulateur
    // =====================================================================
    private static String construireJustification(ResultatOrientation resultat, ResultatGravite gravite,
                                                  BesoinsMedicaux besoins, List<CandidatHopital> classement) {
        StringBuilder texte = new StringBuilder();
        texte.append("Suspicion : ").append(resultat.getSuspicion())
                .append(". Gravite : NEWS2 = ").append(gravite.getScoreNews2())
                .append(" (").append(gravite.getNiveau()).append("). ");
        texte.append("Besoins : ").append(besoins.getDescription())
                .append(" [").append(String.join(" ou ", besoins.getSpecialites()));
        if (!besoins.getEquipements().isEmpty()) {
            texte.append(" ; equipements : ").append(String.join(", ", besoins.getEquipements()));
        }
        if (besoins.isSpecialisteObligatoire()) {
            texte.append(" ; specialiste de garde obligatoire");
        }
        texte.append(" ; trajet maximal ").append(besoins.getFenetreMinutes()).append(" min]. ");

        switch (resultat.getTypeDecision()) {
            case "ORIENTATION" -> {
                CandidatHopital choix = classement.get(0);
                texte.append("Etablissement recommande : ").append(choix.getNom())
                        .append(" (score ").append(choix.getScoreTotal()).append("/100) - service ")
                        .append(choix.getSpecialiteRetenue()).append(", ")
                        .append(choix.getLitsDisponibles()).append(" lit(s) libre(s), arrivee estimee en ")
                        .append(choix.getDureeTrajetMinutes()).append(" min (")
                        .append(choix.getDistanceKm()).append(" km). ");
                texte.append(gravite.getNiveau().estGrave()
                        ? "Patient grave : le delai de trajet est le critere prioritaire. "
                        : "Patient stable : la charge des etablissements est privilegiee pour eviter de saturer les urgences. ");
            }
            case "STABILISATION" -> texte.append("Aucun etablissement ne reunit tous les besoins. Stabilisation recommandee a ")
                    .append(resultat.getNomHopitalRecommande()).append(" (service ")
                    .append(resultat.getSpecialiteRecommandee()).append(", arrivee en ")
                    .append(resultat.getDureeTrajetMinutes()).append(" min), puis transfert secondaire a organiser. ");
            default -> texte.append("Aucun etablissement disponible : contacter directement les etablissements. ");
        }

        // Alternatives eligibles
        List<String> alternatives = new ArrayList<>();
        for (int i = 1; i < classement.size(); i++) {
            CandidatHopital c = classement.get(i);
            if (c.isEligible()) {
                alternatives.add(c.getNom() + " (score " + c.getScoreTotal() + ")");
            }
        }
        if (!alternatives.isEmpty()) {
            texte.append("Alternatives : ").append(String.join(" ; ", alternatives)).append(". ");
        }

        // Hopitaux ecartes et pourquoi
        List<String> ecartes = new ArrayList<>();
        for (CandidatHopital c : classement) {
            if (!c.isEligible()) {
                ecartes.add(c.getNom() + " (" + c.getRaisonExclusion() + ")");
            }
        }
        if (!ecartes.isEmpty()) {
            texte.append("Ecartes : ").append(String.join(" ; ", ecartes)).append(".");
        }
        return texte.toString().trim();
    }
}