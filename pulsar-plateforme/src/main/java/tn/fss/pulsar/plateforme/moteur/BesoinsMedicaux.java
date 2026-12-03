package tn.fss.pulsar.plateforme.moteur;

import tn.fss.pulsar.plateforme.model.Suspicion;

import java.util.List;

/**
 * Ce dont le patient a besoin, déduit de la suspicion et de la gravité.
 */
public class BesoinsMedicaux {

    /** Spécialités acceptables, par ordre de préférence */
    private final List<String> specialites;

    /** Équipements qui doivent être opérationnels */
    private final List<String> equipements;

    /** Un spécialiste doit-il être de garde ? */
    private final boolean specialisteObligatoire;

    /** Durée de transport maximale recommandée */
    private final int fenetreMinutes;

    private final String description;

    private BesoinsMedicaux(List<String> specialites, List<String> equipements,
                            boolean specialisteObligatoire, int fenetreMinutes, String description) {
        this.specialites = specialites;
        this.equipements = equipements;
        this.specialisteObligatoire = specialisteObligatoire;
        this.fenetreMinutes = fenetreMinutes;
        this.description = description;
    }

    public static BesoinsMedicaux pour(Suspicion suspicion, NiveauGravite gravite) {
        boolean grave = gravite.estGrave();
        return switch (suspicion) {
            case AVC -> new BesoinsMedicaux(
                    List.of("NEUROLOGIE"), List.of("SCANNER"), true, 30,
                    "AVC : neurologie et imagerie cerebrale en urgence");
            case INFARCTUS -> new BesoinsMedicaux(
                    List.of("CARDIOLOGIE"), List.of("SALLE_CATHETERISME"), true, 30,
                    "Infarctus : cardiologie interventionnelle (salle de catheterisme)");
            case POLYTRAUMATISME -> grave
                    ? new BesoinsMedicaux(List.of("REANIMATION", "TRAUMATOLOGIE"),
                    List.of("SCANNER", "BLOC_OPERATOIRE"), false, 20,
                    "Polytraumatisme grave : reanimation, scanner et bloc operatoire")
                    : new BesoinsMedicaux(List.of("TRAUMATOLOGIE", "CHIRURGIE_GENERALE"),
                    List.of("SCANNER"), false, 30,
                    "Polytraumatisme : traumatologie et scanner");
            case DETRESSE_RESPIRATOIRE -> grave
                    ? new BesoinsMedicaux(List.of("REANIMATION"), List.of("RESPIRATEUR"), false, 20,
                    "Detresse respiratoire grave : reanimation avec respirateur")
                    : new BesoinsMedicaux(List.of("PNEUMOLOGIE", "REANIMATION"), List.of(), false, 30,
                    "Detresse respiratoire : pneumologie");
            case ACCOUCHEMENT -> new BesoinsMedicaux(
                    List.of("MATERNITE"), List.of(), false, 30,
                    "Accouchement : maternite");
            case URGENCE_PEDIATRIQUE -> new BesoinsMedicaux(
                    List.of("PEDIATRIE"), List.of(), false, 40,
                    "Urgence pediatrique : service de pediatrie");
            case AUTRE -> grave
                    ? new BesoinsMedicaux(List.of("REANIMATION", "CHIRURGIE_GENERALE"), List.of(), false, 30,
                    "Urgence grave non specifique : reanimation")
                    : new BesoinsMedicaux(List.of("CHIRURGIE_GENERALE", "TRAUMATOLOGIE"), List.of(), false, 60,
                    "Urgence non specifique : chirurgie generale");
        };
    }

    public List<String> getSpecialites() { return specialites; }
    public List<String> getEquipements() { return equipements; }
    public boolean isSpecialisteObligatoire() { return specialisteObligatoire; }
    public int getFenetreMinutes() { return fenetreMinutes; }
    public String getDescription() { return description; }
}