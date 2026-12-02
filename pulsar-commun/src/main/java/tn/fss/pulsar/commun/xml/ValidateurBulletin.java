package tn.fss.pulsar.commun.xml;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Valide un bulletin de capacité hospitalière contre le schéma XSD commun.
 */
public class ValidateurBulletin {

    private static final String CHEMIN_XSD = "/xsd/bulletin-capacite.xsd";

    // Le schéma est chargé une seule fois, puis réutilisé pour chaque bulletin
    private final Schema schema;

    public ValidateurBulletin() {
        try (InputStream xsd = ValidateurBulletin.class.getResourceAsStream(CHEMIN_XSD)) {
            if (xsd == null) {
                throw new IllegalStateException("Schema introuvable dans le classpath : " + CHEMIN_XSD);
            }
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            // Sécurité : interdit le chargement de fichiers externes (protection contre les attaques XXE)
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            this.schema = factory.newSchema(new StreamSource(xsd));
        } catch (SAXException | IOException e) {
            throw new IllegalStateException("Impossible de charger le schema XSD", e);
        }
    }

    /**
     * Valide un bulletin reçu sous forme de texte XML.
     * Toutes les erreurs sont collectées, pas seulement la première.
     */
    public ResultatValidation valider(String xml) {
        if (xml == null || xml.isBlank()) {
            return ResultatValidation.echec(List.of("Bulletin vide"));
        }

        List<String> erreurs = new ArrayList<>();
        try {
            Validator validator = schema.newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.setErrorHandler(new CollecteurErreurs(erreurs));
            validator.validate(new StreamSource(new StringReader(xml)));
        } catch (SAXException e) {
            // Erreur fatale (XML mal formé) : on s'assure qu'elle est bien enregistrée
            if (erreurs.isEmpty()) {
                erreurs.add(e.getMessage());
            }
        } catch (IOException e) {
            erreurs.add("Erreur de lecture : " + e.getMessage());
        }

        return erreurs.isEmpty() ? ResultatValidation.succes() : ResultatValidation.echec(erreurs);
    }

    /**
     * Gestionnaire qui enregistre chaque erreur au lieu de s'arrêter à la première.
     */
    private static class CollecteurErreurs implements ErrorHandler {

        private final List<String> erreurs;

        CollecteurErreurs(List<String> erreurs) {
            this.erreurs = erreurs;
        }

        @Override
        public void warning(SAXParseException e) {
            // Les avertissements sont ignorés
        }

        @Override
        public void error(SAXParseException e) {
            erreurs.add(formater(e));
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            erreurs.add(formater(e));
            throw e;
        }

        private String formater(SAXParseException e) {
            return "ligne " + e.getLineNumber() + ", colonne " + e.getColumnNumber() + " : " + e.getMessage();
        }
    }
}