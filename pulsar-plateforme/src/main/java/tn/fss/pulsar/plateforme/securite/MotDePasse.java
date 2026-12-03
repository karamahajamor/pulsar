package tn.fss.pulsar.plateforme.securite;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Hachage des mots de passe avec PBKDF2 (fourni par Java).
 * Format stocké : iterations:sel:hachage (sel et hachage en Base64).
 */
public final class MotDePasse {

    private static final int ITERATIONS = 120_000;
    private static final int LONGUEUR_BITS = 256;
    private static final SecureRandom ALEA = new SecureRandom();

    private MotDePasse() {
    }

    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        ALEA.nextBytes(sel);
        byte[] hachage = pbkdf2(motDePasse.toCharArray(), sel, ITERATIONS, LONGUEUR_BITS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(sel)
                + ":" + Base64.getEncoder().encodeToString(hachage);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) {
            return false;
        }
        String[] parties = stocke.split(":");
        if (parties.length != 3) {
            return false;
        }
        int iterations = Integer.parseInt(parties[0]);
        byte[] sel = Base64.getDecoder().decode(parties[1]);
        byte[] attendu = Base64.getDecoder().decode(parties[2]);
        byte[] calcule = pbkdf2(motDePasse.toCharArray(), sel, iterations, attendu.length * 8);
        // Comparaison en temps constant : ne révèle pas d'information par sa durée
        return MessageDigest.isEqual(attendu, calcule);
    }

    private static byte[] pbkdf2(char[] motDePasse, byte[] sel, int iterations, int longueurBits) {
        try {
            PBEKeySpec specification = new PBEKeySpec(motDePasse, sel, iterations, longueurBits);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(specification).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Hachage impossible", e);
        }
    }
}