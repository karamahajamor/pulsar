package tn.fss.pulsar.plateforme.securite;

import tn.fss.pulsar.plateforme.model.Role;

import java.time.Instant;

/** Une connexion ouverte : le jeton et l'utilisateur qu'il représente. */
public record Session(String jeton, Long utilisateurId, String identifiant, String nomComplet,
                      Role role, String codeHopital, Instant expiration) {
}