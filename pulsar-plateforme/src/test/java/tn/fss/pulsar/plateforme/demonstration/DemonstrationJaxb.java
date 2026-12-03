package tn.fss.pulsar.plateforme.demonstration;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import tn.fss.pulsar.plateforme.client.ClientHopital;
import tn.fss.pulsar.plateforme.client.generated.ResultatReservation;

import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * Démonstration de JAXB : conversion d'un objet métier en XML et inversement,
 * puis affichage du vrai message SOAP échangé avec un hôpital.
 */
public class DemonstrationJaxb {

    private static final String ESPACE_DE_NOMS = "http://pulsar.fss.tn/hopital";
    private static final String ADRESSE_HOPITAL = "http://localhost:8081/pulsar/hopital";

    public static void main(String[] args) throws Exception {
        // Affiche dans la console les messages SOAP envoyés et reçus (à activer avant le premier appel)
        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");

        // =====================================================================
        // PARTIE 1 : JAXB utilisé directement
        // =====================================================================
        System.out.println("==========================================================");
        System.out.println("PARTIE 1 : objet metier -> XML -> objet metier (JAXB)");
        System.out.println("==========================================================");

        // Un objet métier Java ordinaire
        ResultatReservation objet = new ResultatReservation();
        objet.setSucces(true);
        objet.setCode("PRE_RESERVEE");
        objet.setMessage("Lit reserve pour la demonstration JAXB");
        objet.setCodeHopital("CHU-HB");
        objet.setNumeroReservation("RES-CHU-HB-DEMO01");
        objet.setNumeroLit("NEUROLOG-04");
        objet.setSpecialite("NEUROLOGIE");
        objet.setStatut("PRE_RESERVEE");
        objet.setDateExpiration("2026-12-03T18:45:00");

        // Le contexte JAXB lit les annotations de la classe (@XmlType, @XmlAccessorType...)
        JAXBContext contexte = JAXBContext.newInstance(ResultatReservation.class);

        // ---- Marshalling : objet Java -> document XML ----
        Marshaller marshaller = contexte.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        // La classe générée n'a pas d'élément racine : on le fournit avec un JAXBElement
        JAXBElement<ResultatReservation> element = new JAXBElement<>(
                new QName(ESPACE_DE_NOMS, "resultatReservation"), ResultatReservation.class, objet);
        StringWriter xml = new StringWriter();
        marshaller.marshal(element, xml);

        System.out.println("1) Objet Java converti en XML (marshalling) :");
        System.out.println(xml);

        // ---- Unmarshalling : document XML -> objet Java ----
        Unmarshaller unmarshaller = contexte.createUnmarshaller();
        ResultatReservation relu = unmarshaller
                .unmarshal(new StreamSource(new StringReader(xml.toString())), ResultatReservation.class)
                .getValue();

        System.out.println("2) XML reconverti en objet Java (unmarshalling) :");
        System.out.println("   numeroReservation = " + relu.getNumeroReservation());
        System.out.println("   numeroLit         = " + relu.getNumeroLit());
        System.out.println("   specialite        = " + relu.getSpecialite());
        System.out.println("   succes            = " + relu.isSucces());
        System.out.println("   Objet identique a l'original : "
                + (objet.getNumeroReservation().equals(relu.getNumeroReservation())
                && objet.getNumeroLit().equals(relu.getNumeroLit()) ? "OUI" : "NON"));

        // =====================================================================
        // PARTIE 2 : JAXB dans un vrai échange SOAP
        // =====================================================================
        System.out.println();
        System.out.println("==========================================================");
        System.out.println("PARTIE 2 : le vrai message SOAP (objet metier converti par JAXB)");
        System.out.println("==========================================================");

        ResultatReservation reponse = ClientHopital.pour(ADRESSE_HOPITAL)
                .consulterReservation("RES-CHU-HB-2579D8");

        System.out.println();
        System.out.println("Reponse SOAP reconvertie en objet Java par JAXB :");
        System.out.println("   code = " + reponse.getCode() + ", lit = " + reponse.getNumeroLit()
                + ", statut = " + reponse.getStatut());
    }
}