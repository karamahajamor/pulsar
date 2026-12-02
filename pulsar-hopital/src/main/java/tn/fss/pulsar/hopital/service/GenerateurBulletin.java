package tn.fss.pulsar.hopital.service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import tn.fss.pulsar.commun.modele.NiveauAlerte;
import tn.fss.pulsar.commun.modele.Specialite;
import tn.fss.pulsar.commun.xml.ResultatValidation;
import tn.fss.pulsar.commun.xml.ValidateurBulletin;
import tn.fss.pulsar.hopital.config.ProfilHopital;
import tn.fss.pulsar.hopital.dao.EquipementDAO;
import tn.fss.pulsar.hopital.dao.EtatUrgencesDAO;
import tn.fss.pulsar.hopital.dao.LitDAO;
import tn.fss.pulsar.hopital.dao.ServiceHospitalierDAO;
import tn.fss.pulsar.hopital.model.Equipement;
import tn.fss.pulsar.hopital.model.EtatUrgences;
import tn.fss.pulsar.hopital.model.ServiceHospitalier;
import tn.fss.pulsar.hopital.model.StatutLit;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

/**
 * Construit le bulletin de capacité XML à partir de l'état réel de la base,
 * puis le valide avec le XSD commun avant de le publier.
 */
public class GenerateurBulletin {

    private static final DateTimeFormatter FORMAT_HORODATAGE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final ProfilHopital profil;
    private final ServiceHospitalierDAO serviceDAO = new ServiceHospitalierDAO();
    private final LitDAO litDAO = new LitDAO();
    private final EquipementDAO equipementDAO = new EquipementDAO();
    private final EtatUrgencesDAO urgencesDAO = new EtatUrgencesDAO();
    private final ValidateurBulletin validateur = new ValidateurBulletin();

    public GenerateurBulletin(ProfilHopital profil) {
        this.profil = profil;
    }

    public String genererBulletin() {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();

            Element racine = doc.createElement("bulletinCapacite");
            racine.setAttribute("codeHopital", profil.getCode());
            racine.setAttribute("horodatage", LocalDateTime.now().format(FORMAT_HORODATAGE));
            doc.appendChild(racine);

            // ----- Etablissement -----
            Element etablissement = ajouter(doc, racine, "etablissement");
            ajouterTexte(doc, etablissement, "nom", profil.getNom());
            ajouterTexte(doc, etablissement, "type", profil.getTypeEtablissement());
            ajouterTexte(doc, etablissement, "latitude", String.valueOf(profil.getLatitude()));
            ajouterTexte(doc, etablissement, "longitude", String.valueOf(profil.getLongitude()));

            // ----- Comptage des lits en une seule requete -----
            Map<Specialite, Map<StatutLit, Long>> comptage = new EnumMap<>(Specialite.class);
            for (Object[] ligne : litDAO.compterParSpecialiteEtStatut()) {
                Specialite specialite = (Specialite) ligne[0];
                StatutLit statut = (StatutLit) ligne[1];
                Long nombre = (Long) ligne[2];
                comptage.computeIfAbsent(specialite, k -> new EnumMap<>(StatutLit.class)).put(statut, nombre);
            }

            // ----- Services -----
            Element services = ajouter(doc, racine, "services");
            long totalEtablissement = 0;
            long libresEtablissement = 0;
            for (ServiceHospitalier service : serviceDAO.findAll()) {
                Map<StatutLit, Long> parStatut = comptage.getOrDefault(service.getSpecialite(), Map.of());
                long libres = parStatut.getOrDefault(StatutLit.LIBRE, 0L);
                long reserves = parStatut.getOrDefault(StatutLit.RESERVE, 0L);
                long occupes = parStatut.getOrDefault(StatutLit.OCCUPE, 0L);
                long total = libres + reserves + occupes;
                totalEtablissement += total;
                libresEtablissement += libres;

                Element elementService = ajouter(doc, services, "service");
                elementService.setAttribute("specialite", service.getSpecialite().name());
                ajouterTexte(doc, elementService, "litsTotal", String.valueOf(total));
                ajouterTexte(doc, elementService, "litsDisponibles", String.valueOf(libres));
                ajouterTexte(doc, elementService, "litsReserves", String.valueOf(reserves));
                ajouterTexte(doc, elementService, "sortiesPrevues2h", String.valueOf(service.getSortiesPrevues2h()));
                ajouterTexte(doc, elementService, "specialisteDeGarde", String.valueOf(service.isSpecialisteDeGarde()));
            }

            // ----- Equipements -----
            Element equipements = ajouter(doc, racine, "equipements");
            for (Equipement equipement : equipementDAO.findAll()) {
                Element elementEquipement = ajouter(doc, equipements, "equipement");
                elementEquipement.setAttribute("type", equipement.getType().name());
                elementEquipement.setAttribute("operationnel", String.valueOf(equipement.isOperationnel()));
            }

            // ----- Urgences : niveau d'alerte deduit du taux d'occupation -----
            Element urgences = ajouter(doc, racine, "urgences");
            EtatUrgences etat = urgencesDAO.getEtat();
            ajouterTexte(doc, urgences, "attenteMoyenneMinutes",
                    String.valueOf(etat == null ? 0 : etat.getAttenteMoyenneMinutes()));
            double tauxOccupation = totalEtablissement == 0 ? 0
                    : (double) (totalEtablissement - libresEtablissement) / totalEtablissement;
            ajouterTexte(doc, urgences, "niveauAlerte", NiveauAlerte.depuisTauxOccupation(tauxOccupation).name());

            // ----- Autocontrole : on ne publie jamais un bulletin invalide -----
            String xml = enTexte(doc);
            ResultatValidation validation = validateur.valider(xml);
            if (!validation.valide()) {
                throw new IllegalStateException("Bulletin genere non conforme au XSD : " + validation.erreurs());
            }
            return xml;

        } catch (ParserConfigurationException | TransformerException e) {
            throw new IllegalStateException("Erreur lors de la generation du bulletin", e);
        }
    }

    private Element ajouter(Document doc, Element parent, String nom) {
        Element element = doc.createElement(nom);
        parent.appendChild(element);
        return element;
    }

    private void ajouterTexte(Document doc, Element parent, String nom, String valeur) {
        ajouter(doc, parent, nom).setTextContent(valeur);
    }

    private String enTexte(Document doc) throws TransformerException {
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        StringWriter sortie = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(sortie));
        return sortie.toString();
    }
}