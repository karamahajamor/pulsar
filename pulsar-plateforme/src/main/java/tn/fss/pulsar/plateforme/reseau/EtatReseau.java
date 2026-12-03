package tn.fss.pulsar.plateforme.reseau;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Vue d'ensemble du réseau à un instant donné.
 */
public class EtatReseau {

    private final String horodatage;
    private final long dureeTotaleMs;
    private final long sommeDureesAppelsMs;
    private final int nombreHopitaux;
    private final long nombreUtilisables;
    private final List<EtatHopital> hopitaux;

    public EtatReseau(List<EtatHopital> hopitaux, long dureeTotaleMs) {
        this.horodatage = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.dureeTotaleMs = dureeTotaleMs;
        this.sommeDureesAppelsMs = hopitaux.stream().mapToLong(EtatHopital::getDureeAppelMs).sum();
        this.nombreHopitaux = hopitaux.size();
        this.nombreUtilisables = hopitaux.stream().filter(EtatHopital::isUtilisable).count();
        this.hopitaux = hopitaux;
    }

    public String getHorodatage() { return horodatage; }

    /** Temps réel de l'interrogation de tout le réseau (appels en parallèle) */
    public long getDureeTotaleMs() { return dureeTotaleMs; }

    /** Temps qu'aurait pris une interrogation séquentielle (un hôpital après l'autre) */
    public long getSommeDureesAppelsMs() { return sommeDureesAppelsMs; }

    public int getNombreHopitaux() { return nombreHopitaux; }
    public long getNombreUtilisables() { return nombreUtilisables; }
    public List<EtatHopital> getHopitaux() { return hopitaux; }
}