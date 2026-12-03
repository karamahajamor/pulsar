package tn.fss.pulsar.plateforme.securite;

import tn.fss.pulsar.plateforme.model.Utilisateur;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Jetons de connexion, gardés en mémoire avec une durée de validité de 8 heures (une garde).
 */
public final class GestionnaireSessions {

    private static final Duration DUREE_VALIDITE = Duration.ofHours(8);
    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();

    private GestionnaireSessions() {
    }

    public static Session ouvrir(Utilisateur utilisateur) {
        // Jeton imprévisible (UUID aléatoires générés par un générateur cryptographique)
        String jeton = UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
        Session session = new Session(jeton, utilisateur.getId(), utilisateur.getIdentifiant(),
                utilisateur.getNomComplet(), utilisateur.getRole(), utilisateur.getCodeHopital(),
                Instant.now().plus(DUREE_VALIDITE));
        SESSIONS.put(jeton, session);
        return session;
    }

    public static Session trouver(String jeton) {
        if (jeton == null) {
            return null;
        }
        Session session = SESSIONS.get(jeton);
        if (session == null) {
            return null;
        }
        if (session.expiration().isBefore(Instant.now())) {
            SESSIONS.remove(jeton);
            return null;
        }
        return session;
    }

    public static void fermer(String jeton) {
        if (jeton != null) {
            SESSIONS.remove(jeton);
        }
    }
}