package tn.fss.pulsar.plateforme.rest.dto;

import tn.fss.pulsar.plateforme.model.ConstantesVitales;
import tn.fss.pulsar.plateforme.model.Suspicion;

/**
 * Données envoyées par l'ambulance pour créer (ou modifier) une intervention.
 */
public class DemandeIntervention {

    private String immatriculationAmbulance;
    private Suspicion suspicion;
    private int agePatient;
    private String sexe;
    private double latitudePatient;
    private double longitudePatient;
    private ConstantesVitales constantes;

    public DemandeIntervention() {
    }

    public String getImmatriculationAmbulance() { return immatriculationAmbulance; }
    public void setImmatriculationAmbulance(String immatriculationAmbulance) { this.immatriculationAmbulance = immatriculationAmbulance; }

    public Suspicion getSuspicion() { return suspicion; }
    public void setSuspicion(Suspicion suspicion) { this.suspicion = suspicion; }

    public int getAgePatient() { return agePatient; }
    public void setAgePatient(int agePatient) { this.agePatient = agePatient; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public double getLatitudePatient() { return latitudePatient; }
    public void setLatitudePatient(double latitudePatient) { this.latitudePatient = latitudePatient; }

    public double getLongitudePatient() { return longitudePatient; }
    public void setLongitudePatient(double longitudePatient) { this.longitudePatient = longitudePatient; }

    public ConstantesVitales getConstantes() { return constantes; }
    public void setConstantes(ConstantesVitales constantes) { this.constantes = constantes; }
}