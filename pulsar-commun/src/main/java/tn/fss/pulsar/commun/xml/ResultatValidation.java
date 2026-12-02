package tn.fss.pulsar.commun.xml;

import java.util.List;

/**
 * Résultat de la validation d'un bulletin de capacité contre le XSD.
 */
public record ResultatValidation(boolean valide, List<String> erreurs) {

    public static ResultatValidation succes() {
        return new ResultatValidation(true, List.of());
    }

    public static ResultatValidation echec(List<String> erreurs) {
        return new ResultatValidation(false, List.copyOf(erreurs));
    }
}