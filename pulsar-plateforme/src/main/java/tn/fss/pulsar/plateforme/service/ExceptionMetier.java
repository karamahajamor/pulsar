package tn.fss.pulsar.plateforme.service;

/**
 * Erreur métier portant directement le code HTTP à renvoyer au client
 * (404 introuvable, 409 conflit, 503 hôpital injoignable...).
 */
public class ExceptionMetier extends RuntimeException {

    private final int codeHttp;

    public ExceptionMetier(int codeHttp, String message) {
        super(message);
        this.codeHttp = codeHttp;
    }

    public int getCodeHttp() {
        return codeHttp;
    }
}