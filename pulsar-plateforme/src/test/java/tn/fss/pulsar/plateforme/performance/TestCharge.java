package tn.fss.pulsar.plateforme.performance;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Test de charge de l'API REST : nombreuses requêtes envoyées en parallèle,
 * puis calcul du débit et des temps de réponse (moyenne, médiane, 95e centile, maximum).
 */
public class TestCharge {

    private static final String BASE = "http://localhost:8080/pulsar/api";
    private static final int CONCURRENCE = 20;   // utilisateurs simultanes

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) throws Exception {
        String jeton = connecter("regulateur", "regulateur123");
        System.out.println("Connexion reussie, " + CONCURRENCE + " utilisateurs simultanes.");
        System.out.println();
        System.out.printf("%-48s %6s %8s %8s %8s %8s %8s %7s%n",
                "Scenario", "Requ.", "Debit/s", "Moy.ms", "Med.ms", "P95 ms", "Max ms", "Erreurs");

        mesurer("GET /statut (REST seul)", "/statut", null, 300);
        mesurer("GET /hopitaux (REST + base de donnees)", "/hopitaux", jeton, 300);
        mesurer("GET /reseau/capacites (REST + 3 SOAP + XSD + XPath)", "/reseau/capacites", jeton, 100);
    }

    private static void mesurer(String scenario, String chemin, String jeton, int nombre) throws Exception {
        // Echauffement : quelques requetes non comptees
        for (int i = 0; i < 5; i++) {
            envoyer(chemin, jeton);
        }

        ExecutorService pool = Executors.newFixedThreadPool(CONCURRENCE);
        List<Future<long[]>> futurs = new ArrayList<>();
        long debut = System.nanoTime();
        for (int i = 0; i < nombre; i++) {
            futurs.add(pool.submit(() -> {
                long t0 = System.nanoTime();
                int statut = envoyer(chemin, jeton);
                return new long[]{(System.nanoTime() - t0) / 1_000_000, statut};
            }));
        }

        List<Long> durees = new ArrayList<>();
        int erreurs = 0;
        for (Future<long[]> futur : futurs) {
            long[] resultat = futur.get();
            durees.add(resultat[0]);
            if (resultat[1] != 200) {
                erreurs++;
            }
        }
        double secondes = (System.nanoTime() - debut) / 1e9;
        pool.shutdown();

        Collections.sort(durees);
        double moyenne = durees.stream().mapToLong(Long::longValue).average().orElse(0);
        long mediane = durees.get(durees.size() / 2);
        long p95 = durees.get((int) Math.ceil(durees.size() * 0.95) - 1);
        long max = durees.get(durees.size() - 1);

        System.out.printf("%-48s %6d %8.1f %8.1f %8d %8d %8d %7d%n",
                scenario, nombre, nombre / secondes, moyenne, mediane, p95, max, erreurs);
    }

    private static int envoyer(String chemin, String jeton) throws Exception {
        HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create(BASE + chemin))
                .timeout(Duration.ofSeconds(30))
                .GET();
        if (jeton != null) {
            requete.header("Authorization", "Bearer " + jeton);
        }
        return CLIENT.send(requete.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private static String connecter(String identifiant, String motDePasse) throws Exception {
        String corps = "{\"identifiant\":\"" + identifiant + "\",\"motDePasse\":\"" + motDePasse + "\"}";
        HttpRequest requete = HttpRequest.newBuilder(URI.create(BASE + "/auth/connexion"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corps))
                .build();
        String reponse = CLIENT.send(requete, HttpResponse.BodyHandlers.ofString()).body();
        Matcher m = Pattern.compile("\"jeton\"\\s*:\\s*\"([^\"]+)\"").matcher(reponse);
        if (!m.find()) {
            throw new IllegalStateException("Connexion impossible : " + reponse);
        }
        return m.group(1);
    }
}