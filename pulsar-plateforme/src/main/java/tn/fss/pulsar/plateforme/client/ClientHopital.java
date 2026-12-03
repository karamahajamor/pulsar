package tn.fss.pulsar.plateforme.client;

import jakarta.xml.ws.BindingProvider;
import tn.fss.pulsar.plateforme.client.generated.ServiceCapaciteHopital;
import tn.fss.pulsar.plateforme.client.generated.ServiceCapaciteHopitalService;

import java.net.URL;
import java.util.Map;

/**
 * Fabrique de clients SOAP vers les hôpitaux du réseau.
 * Tous les hôpitaux partagent le même contrat : seule l'adresse change.
 */
public final class ClientHopital {

    /** Délai maximal pour établir la connexion avec un hôpital */
    public static final int DELAI_CONNEXION_MS = 2000;

    /** Délai maximal pour recevoir la réponse */
    public static final int DELAI_REPONSE_MS = 3000;

    /** Copie locale du contrat : la plateforme démarre même si un hôpital est éteint */
    private static final URL WSDL_LOCAL = ClientHopital.class.getResource("/wsdl/hopital.wsdl");

    /** La création du service (lecture du WSDL) est coûteuse : on la fait une seule fois */
    private static final ServiceCapaciteHopitalService SERVICE = new ServiceCapaciteHopitalService(WSDL_LOCAL);

    private ClientHopital() {
    }

    /**
     * Crée un client vers l'hôpital situé à l'adresse donnée.
     * Un nouveau client est créé à chaque appel, car un client JAX-WS
     * ne doit pas être partagé entre plusieurs fils d'exécution.
     */
    public static ServiceCapaciteHopital pour(String urlService) {
        ServiceCapaciteHopital client = SERVICE.getServiceCapaciteHopitalPort();
        Map<String, Object> contexte = ((BindingProvider) client).getRequestContext();
        contexte.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, urlService);
        contexte.put("com.sun.xml.ws.connect.timeout", DELAI_CONNEXION_MS);
        contexte.put("com.sun.xml.ws.request.timeout", DELAI_REPONSE_MS);
        return client;
    }
    /**
     * Préchauffage : construit dès le démarrage le modèle JAX-WS et JAXB du contrat,
     * pour que la première vraie requête ne paie pas ce coût.
     */
    public static void prechauffer() {
        long debut = System.currentTimeMillis();
        SERVICE.getServiceCapaciteHopitalPort();
        System.out.println("PULSAR : client SOAP prechauffe en " + (System.currentTimeMillis() - debut) + " ms.");
    }
}