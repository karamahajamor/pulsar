package tn.fss.pulsar.commun.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Interroge un bulletin de capacité avec XPath.
 * À utiliser uniquement sur un bulletin déjà validé par ValidateurBulletin.
 */
public class AnalyseurBulletin {

    private final Document document;
    private final XPathFactory xPathFactory = XPathFactory.newInstance();

    public AnalyseurBulletin(String xml) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            // Sécurité : refuse les DTD (protection XXE)
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            this.document = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        } catch (Exception e) {
            throw new IllegalArgumentException("Bulletin XML illisible : " + e.getMessage(), e);
        }
    }

    // ================= Méthodes utilitaires XPath =================

    /**
     * Évalue une expression XPath. Les valeurs variables sont passées par $nom
     * (et non collées dans le texte de l'expression) : protection contre l'injection XPath.
     */
    private Object evaluer(String expression, QName typeRetour, Map<String, Object> variables) {
        try {
            XPath xpath = xPathFactory.newXPath();
            xpath.setXPathVariableResolver(nom -> variables.get(nom.getLocalPart()));
            XPathExpression expr = xpath.compile(expression);
            return expr.evaluate(document, typeRetour);
        } catch (XPathExpressionException e) {
            throw new IllegalStateException("Expression XPath invalide : " + expression, e);
        }
    }

    private Object evaluer(String expression, QName typeRetour) {
        return evaluer(expression, typeRetour, Map.of());
    }

    private String texte(String expression) {
        return (String) evaluer(expression, XPathConstants.STRING);
    }

    private int entier(String expression, Map<String, Object> variables) {
        Double valeur = (Double) evaluer(expression, XPathConstants.NUMBER, variables);
        return valeur.isNaN() ? 0 : valeur.intValue();
    }

    private double decimal(String expression) {
        return (Double) evaluer(expression, XPathConstants.NUMBER);
    }

    private boolean booleen(String expression, Map<String, Object> variables) {
        return (Boolean) evaluer(expression, XPathConstants.BOOLEAN, variables);
    }

    private List<String> liste(String expression) {
        NodeList noeuds = (NodeList) evaluer(expression, XPathConstants.NODESET);
        List<String> valeurs = new ArrayList<>();
        for (int i = 0; i < noeuds.getLength(); i++) {
            valeurs.add(noeuds.item(i).getTextContent());
        }
        return valeurs;
    }

    // ================= Identification de l'établissement =================

    public String codeHopital() {
        return texte("string(/bulletinCapacite/@codeHopital)");
    }

    public String horodatage() {
        return texte("string(/bulletinCapacite/@horodatage)");
    }

    public String nomEtablissement() {
        return texte("string(/bulletinCapacite/etablissement/nom)");
    }

    public double latitude() {
        return decimal("number(/bulletinCapacite/etablissement/latitude)");
    }

    public double longitude() {
        return decimal("number(/bulletinCapacite/etablissement/longitude)");
    }

    // ================= Lits =================

    /** Spécialités qui ont au moins un lit libre. */
    public List<String> specialitesAvecLitsLibres() {
        return liste("//service[litsDisponibles > 0]/@specialite");
    }

    /** Nombre de lits libres dans une spécialité (0 si la spécialité n'existe pas). */
    public int litsDisponibles(String specialite) {
        return entier("number(//service[@specialite = $specialite]/litsDisponibles)",
                Map.of("specialite", specialite));
    }

    /** Nombre de sorties prévues dans les 2 prochaines heures pour une spécialité. */
    public int sortiesPrevues2h(String specialite) {
        return entier("number(//service[@specialite = $specialite]/sortiesPrevues2h)",
                Map.of("specialite", specialite));
    }

    /** Total des lits libres de l'établissement. */
    public int totalLitsDisponibles() {
        return entier("sum(//service/litsDisponibles)", Map.of());
    }

    /** Un spécialiste de cette spécialité est-il de garde ? */
    public boolean specialisteDeGarde(String specialite) {
        return booleen("boolean(//service[@specialite = $specialite]"
                        + "[specialisteDeGarde = 'true' or specialisteDeGarde = '1'])",
                Map.of("specialite", specialite));
    }
    /** Toutes les spécialités présentes dans le bulletin. */
    public List<String> specialites() {
        return liste("//service/@specialite");
    }

    /** Nombre total de lits d'une spécialité. */
    public int litsTotal(String specialite) {
        return entier("number(//service[@specialite = $specialite]/litsTotal)",
                Map.of("specialite", specialite));
    }

    /** Nombre de lits déjà réservés par PULSAR dans une spécialité. */
    public int litsReserves(String specialite) {
        return entier("number(//service[@specialite = $specialite]/litsReserves)",
                Map.of("specialite", specialite));
    }

    /** Types d'équipements en état de marche. */
    public List<String> equipementsOperationnels() {
        return liste("//equipement[@operationnel = 'true' or @operationnel = '1']/@type");
    }

    // ================= Équipements =================

    public boolean equipementOperationnel(String type) {
        return booleen("boolean(//equipement[@type = $type]"
                        + "[@operationnel = 'true' or @operationnel = '1'])",
                Map.of("type", type));
    }

    public List<String> equipementsEnPanne() {
        return liste("//equipement[@operationnel = 'false' or @operationnel = '0']/@type");
    }

    // ================= Urgences =================

    public int attenteUrgencesMinutes() {
        return entier("number(/bulletinCapacite/urgences/attenteMoyenneMinutes)", Map.of());
    }

    public String niveauAlerte() {
        return texte("string(/bulletinCapacite/urgences/niveauAlerte)");
    }

    // ================= Cohérence (ce que le XSD ne sait pas vérifier) =================

    /**
     * Services où lits libres + lits réservés dépassent le nombre total de lits.
     * Le XSD vérifie chaque valeur isolément ; seul XPath peut comparer deux champs.
     */
    public List<String> servicesIncoherents() {
        return liste("//service[number(litsDisponibles) + number(litsReserves) > number(litsTotal)]/@specialite");
    }

    public boolean estCoherent() {
        return servicesIncoherents().isEmpty();
    }
}