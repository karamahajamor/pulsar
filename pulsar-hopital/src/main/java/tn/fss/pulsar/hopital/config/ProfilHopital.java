package tn.fss.pulsar.hopital.config;

/**
 * Carte d'identité de chaque établissement du réseau PULSAR.
 * Le même programme devient l'un ou l'autre selon le profil choisi au lancement.
 */
public enum ProfilHopital {

    CHU_HB("CHU-HB", "CHU Habib Bourguiba", "CHU", 34.7353, 10.7499, 8081, "pulsar_hopital_hb"),
    CHU_HC("CHU-HC", "CHU Hedi Chaker", "CHU", 34.7432, 10.7445, 8082, "pulsar_hopital_hc"),
    CLINIQUE("CLIN-SC", "Clinique Sfax Centre", "CLINIQUE_PRIVEE", 34.7400, 10.7600, 8083, "pulsar_clinique");

    private final String code;
    private final String nom;
    private final String typeEtablissement;
    private final double latitude;
    private final double longitude;
    private final int port;
    private final String nomBase;

    ProfilHopital(String code, String nom, String typeEtablissement,
                  double latitude, double longitude, int port, String nomBase) {
        this.code = code;
        this.nom = nom;
        this.typeEtablissement = typeEtablissement;
        this.latitude = latitude;
        this.longitude = longitude;
        this.port = port;
        this.nomBase = nomBase;
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public String getTypeEtablissement() { return typeEtablissement; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getPort() { return port; }
    public String getNomBase() { return nomBase; }

    public String getUrlJdbc() {
        return "jdbc:mysql://localhost:3306/" + nomBase + "?useSSL=false&serverTimezone=UTC";
    }

    /** Retrouve un profil à partir de son code, ex : "CHU-HC". */
    public static ProfilHopital depuisCode(String code) {
        for (ProfilHopital profil : values()) {
            if (profil.code.equalsIgnoreCase(code)) {
                return profil;
            }
        }
        throw new IllegalArgumentException("Code hopital inconnu : " + code
                + " (codes possibles : CHU-HB, CHU-HC, CLIN-SC)");
    }
}