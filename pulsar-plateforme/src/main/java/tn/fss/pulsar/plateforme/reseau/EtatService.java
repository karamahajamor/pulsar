package tn.fss.pulsar.plateforme.reseau;

/**
 * État d'un service hospitalier, extrait du bulletin XML par XPath.
 */
public class EtatService {

    private final String specialite;
    private final int litsTotal;
    private final int litsDisponibles;
    private final int litsReserves;
    private final int sortiesPrevues2h;
    private final boolean specialisteDeGarde;

    public EtatService(String specialite, int litsTotal, int litsDisponibles, int litsReserves,
                       int sortiesPrevues2h, boolean specialisteDeGarde) {
        this.specialite = specialite;
        this.litsTotal = litsTotal;
        this.litsDisponibles = litsDisponibles;
        this.litsReserves = litsReserves;
        this.sortiesPrevues2h = sortiesPrevues2h;
        this.specialisteDeGarde = specialisteDeGarde;
    }

    public String getSpecialite() { return specialite; }
    public int getLitsTotal() { return litsTotal; }
    public int getLitsDisponibles() { return litsDisponibles; }
    public int getLitsReserves() { return litsReserves; }
    public int getSortiesPrevues2h() { return sortiesPrevues2h; }
    public boolean isSpecialisteDeGarde() { return specialisteDeGarde; }
}