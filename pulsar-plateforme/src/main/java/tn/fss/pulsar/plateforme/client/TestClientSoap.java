package tn.fss.pulsar.plateforme.client;

import tn.fss.pulsar.commun.xml.AnalyseurBulletin;
import tn.fss.pulsar.commun.xml.ResultatValidation;
import tn.fss.pulsar.commun.xml.ValidateurBulletin;
import tn.fss.pulsar.plateforme.client.generated.ServiceCapaciteHopital;

/**
 * Test du client SOAP généré : récupère le bulletin de chaque hôpital,
 * le valide avec le XSD puis l'analyse avec XPath.
 */
public class TestClientSoap {

    private static final String[] ADRESSES = {
            "http://localhost:8081/pulsar/hopital",
            "http://localhost:8082/pulsar/hopital",
            "http://localhost:8083/pulsar/hopital"
    };

    public static void main(String[] args) {
        ValidateurBulletin validateur = new ValidateurBulletin();

        for (String adresse : ADRESSES) {
            System.out.println("==========================================================");
            System.out.println("Appel SOAP : " + adresse);
            long debut = System.currentTimeMillis();
            try {
                ServiceCapaciteHopital client = ClientHopital.pour(adresse);
                String xml = client.getBulletinCapacite();
                long duree = System.currentTimeMillis() - debut;

                ResultatValidation validation = validateur.valider(xml);
                if (!validation.valide()) {
                    System.out.println("  [REJETE] Bulletin non conforme au XSD : " + validation.erreurs());
                    continue;
                }
                AnalyseurBulletin analyse = new AnalyseurBulletin(xml);
                if (!analyse.estCoherent()) {
                    System.out.println("  [REJETE] Bulletin incoherent : " + analyse.servicesIncoherents());
                    continue;
                }
                System.out.println("  [OK] Bulletin recu en " + duree + " ms, valide et coherent");
                System.out.println("  Hopital           : " + analyse.nomEtablissement() + " (" + analyse.codeHopital() + ")");
                System.out.println("  Horodatage        : " + analyse.horodatage());
                System.out.println("  Lits libres       : " + analyse.totalLitsDisponibles()
                        + " " + analyse.specialitesAvecLitsLibres());
                System.out.println("  Scanner           : " + (analyse.equipementOperationnel("SCANNER") ? "operationnel" : "EN PANNE"));
                System.out.println("  Urgences          : " + analyse.niveauAlerte()
                        + ", attente " + analyse.attenteUrgencesMinutes() + " min");

            } catch (Exception e) {
                long duree = System.currentTimeMillis() - debut;
                System.out.println("  [HORS LIGNE] apres " + duree + " ms : " + e.getClass().getSimpleName());
            }
        }
    }
}