package tn.fss.pulsar.plateforme.moteur;

import java.util.List;

/**
 * Résultat de l'évaluation de la gravité : score, niveau et détail des points.
 */
public class ResultatGravite {

    private final int scoreNews2;
    private final NiveauGravite niveau;
    private final boolean parametreCritique;
    private final List<String> details;

    public ResultatGravite(int scoreNews2, NiveauGravite niveau, boolean parametreCritique, List<String> details) {
        this.scoreNews2 = scoreNews2;
        this.niveau = niveau;
        this.parametreCritique = parametreCritique;
        this.details = details;
    }

    public int getScoreNews2() { return scoreNews2; }
    public NiveauGravite getNiveau() { return niveau; }
    public boolean isParametreCritique() { return parametreCritique; }
    public List<String> getDetails() { return details; }
}