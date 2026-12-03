# PULSAR

**Plateforme d'Urgence pour la Localisation et la Sélection Automatique des Ressources hospitalières**

*Du patient au bon lit, avant même l'arrivée de l'ambulance.*

Mini-projet du module **Architecture SOA et services web**, LSI3, Faculté des Sciences de Sfax, année universitaire 2026-2027.

Enseignants responsables : Corinne Amel ZAYANI, Hela HAKIM, Nader BENHMED.

Réalisé par : Haj amor karama & Baha essid

## Le problème

Une ambulance part souvent vers l'hôpital le plus proche sans savoir s'il a un lit libre, le bon spécialiste de garde ou un scanner en état de marche. PULSAR interroge en temps réel les hôpitaux de la région de Sfax, choisit l'établissement le plus adapté à l'état du patient, puis réserve le lit avant l'arrivée de l'ambulance.

## Architecture

```
 Navigateur (ambulance, régulation, hôpital)
              │  HTTP / JSON
              ▼
 ┌──────────────────────────────┐        SOAP / XML         ┌──────────────────────┐
 │  Plateforme PULSAR (Tomcat)  │ ─────────────────────────▶ │ CHU Habib Bourguiba  │ :8081
 │  REST (JAX-RS / Jersey)      │ ─────────────────────────▶ │ CHU Hédi Chaker      │ :8082
 │  Moteur intelligent          │ ─────────────────────────▶ │ Clinique Sfax Centre │ :8083
 │  Validation XSD + XPath      │                            │ (JAX-WS + JPA)       │
 └──────────────┬───────────────┘                            └──────────┬───────────┘
                │ JPA / Hibernate                                       │ JPA / Hibernate
                ▼                                                       ▼
        pulsar_plateforme                           pulsar_hopital_hb / _hc / pulsar_clinique
```

| Module | Rôle | Technologies |
|---|---|---|
| `pulsar-commun` | Contrat XML partagé : XSD du bulletin de capacité, validation, requêtes XPath | JAXP (SchemaFactory, XPath) |
| `pulsar-hopital` | Nœud hôpital : service SOAP, réservation des lits, simulation d'activité | JAX-WS, JAXB, JPA/Hibernate, MySQL |
| `pulsar-plateforme` | API REST, client SOAP, moteur intelligent, sécurité, interface web | JAX-RS (Jersey), JAX-WS, JPA/Hibernate, MySQL, Leaflet |

## Fonctionnalités principales

- **Interrogation parallèle** des hôpitaux en SOAP, avec contrôle de chaque bulletin (XSD, cohérence XPath, identité, fraîcheur)
- **Moteur d'orientation intelligent** : score de gravité NEWS2 (et Glasgow), besoins médicaux par pathologie, contraintes obligatoires, prédiction des lits libres à l'arrivée, score multicritère à pondération adaptative, plan B de stabilisation, justification en français
- **Apprentissage** des temps de trajet réels par tranche horaire
- **Réservation distribuée** du lit : validation obligatoire par le médecin régulateur, idempotence, verrouillage optimiste, expiration automatique, synchronisation
- **Interface web** : écran ambulance, tableau de bord de régulation avec carte en temps réel, écran d'accueil des urgences
- **Sécurité** : connexion par jeton, 4 rôles, cloisonnement des hôpitaux, mots de passe PBKDF2, journal d'audit

## Fichiers XML, XSD et WSDL

| Fichier | Emplacement |
|---|---|
| Schéma du bulletin de capacité (XSD) et bulletins d'exemple (XML, valides et invalides) | `pulsar-commun/src/main/resources` |
| Contrat du service SOAP des hôpitaux (WSDL et XSD), utilisé pour générer le client | `pulsar-plateforme/src/main/resources/wsdl` |
| Script de création des bases avec un jeu de données de test | `database/pulsar-base-de-donnees.sql` |

## Prérequis

- JDK 17 ou plus récent (testé avec Java 25, code compilé en Java 17)
- Maven 3.9
- Apache Tomcat 10.1
- MySQL ou MariaDB (XAMPP)

## Installation

1. Créer les bases de données, au choix :
   - **avec le script fourni** (structure et jeu de données de test) : dans phpMyAdmin, onglet **Importer**, choisir le fichier `database/pulsar-base-de-donnees.sql`, puis **Importer**. En ligne de commande :
     ```
     mysql -u root < database/pulsar-base-de-donnees.sql
     ```
     Attention : ce script supprime puis recrée les 4 bases PULSAR.
   - **automatiquement** : créer seulement les 4 bases vides ; les tables et les données de démonstration sont alors créées au premier démarrage.
     ```sql
     CREATE DATABASE pulsar_plateforme CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
     CREATE DATABASE pulsar_hopital_hb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
     CREATE DATABASE pulsar_hopital_hc CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
     CREATE DATABASE pulsar_clinique CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
     ```
2. Construire le projet (génère aussi le client SOAP à partir du WSDL) :
   ```
   mvn clean install
   ```

## Lancement

1. Les 3 hôpitaux : classe `tn.fss.pulsar.hopital.serveur.ServeurHopital`, avec l'argument `CHU-HB`, `CHU-HC` ou `CLIN-SC` (ajouter `stable` pour désactiver la simulation d'activité).
2. La plateforme : déployer `pulsar-plateforme/target/pulsar.war` dans Tomcat 10.1.
3. Ouvrir `http://localhost:8080/pulsar/`.

## Comptes de démonstration

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `ambulance` | `ambulance123` | Ambulancier |
| `regulateur` | `regulateur123` | Médecin régulateur |
| `hb` / `hc` / `clinique` | `hopital123` | Accueil des urgences d'un établissement |
| `admin` | `admin123` | Administrateur |

## Tests

- `soapui/` : projet SoapUI de test du service SOAP des hôpitaux (opérations et SOAP Fault)
- `postman/` : collection Postman de l'API REST (se connecter d'abord avec `Securite > S1`)
- `pulsar-commun` : `TestBulletins` (validation XSD et requêtes XPath)
- `pulsar-plateforme/src/test/java` : `TestConcurrence` (aucune double réservation) et `TestCharge` (temps de réponse sous charge)
- `pulsar-plateforme/src/test/java` : `DemonstrationJaxb` (conversion d'un objet métier en XML et inversement, et affichage du message SOAP réellement échangé)

## Principaux points d'accès REST

| Méthode | Adresse | Rôle |
|---|---|---|
| POST | `/api/auth/connexion` | Connexion |
| GET | `/api/reseau/capacites` | État du réseau en temps réel |
| GET, POST, PUT, DELETE | `/api/hopitaux`, `/api/ambulances` | Gestion (CRUD) des hôpitaux et des ambulances |
| POST | `/api/interventions` | Créer une intervention |
| POST | `/api/interventions/{id}/orientation` | Lancer le moteur intelligent |
| PUT | `/api/decisions/{id}/validation` | Validation par le régulateur |
| POST | `/api/interventions/{id}/reservation` | Réserver le lit (SOAP vers l'hôpital) |
| POST | `/api/interventions/{id}/arrivee` | Confirmer l'arrivée du patient |
| GET | `/api/regulation/hopitaux/{code}/arrivees` | Patients attendus par un hôpital |
| GET | `/api/audit` | Journal d'audit |
