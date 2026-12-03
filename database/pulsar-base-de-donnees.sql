-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : jeu. 03 déc. 2026 à 18:08
-- Version du serveur : 10.11.19-MariaDB
-- Version de PHP : 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `pulsar_clinique`
--
DROP DATABASE IF EXISTS `pulsar_clinique`;
CREATE DATABASE IF NOT EXISTS `pulsar_clinique` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pulsar_clinique`;

-- --------------------------------------------------------

--
-- Structure de la table `equipement`
--

CREATE TABLE `equipement` (
  `id` bigint(20) NOT NULL,
  `operationnel` bit(1) NOT NULL,
  `type` enum('BLOC_OPERATOIRE','IRM','RESPIRATEUR','SALLE_CATHETERISME','SCANNER') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `equipement`
--

INSERT INTO `equipement` (`id`, `operationnel`, `type`) VALUES
(1, b'1', 'SCANNER'),
(2, b'1', 'IRM'),
(3, b'1', 'SALLE_CATHETERISME'),
(4, b'1', 'BLOC_OPERATOIRE');

-- --------------------------------------------------------

--
-- Structure de la table `etat_urgences`
--

CREATE TABLE `etat_urgences` (
  `id` bigint(20) NOT NULL,
  `attenteMoyenneMinutes` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `etat_urgences`
--

INSERT INTO `etat_urgences` (`id`, `attenteMoyenneMinutes`) VALUES
(1, 159);

-- --------------------------------------------------------

--
-- Structure de la table `lit`
--

CREATE TABLE `lit` (
  `id` bigint(20) NOT NULL,
  `numero` varchar(20) NOT NULL,
  `statut` enum('LIBRE','OCCUPE','RESERVE') NOT NULL,
  `version` bigint(20) DEFAULT NULL,
  `service_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `lit`
--

INSERT INTO `lit` (`id`, `numero`, `statut`, `version`, `service_id`) VALUES
(1, 'CARDIOLO-01', 'LIBRE', 66, 1),
(2, 'CARDIOLO-02', 'OCCUPE', 71, 1),
(3, 'CARDIOLO-03', 'OCCUPE', 52, 1),
(4, 'CARDIOLO-04', 'LIBRE', 55, 1),
(5, 'CARDIOLO-05', 'OCCUPE', 50, 1),
(6, 'CARDIOLO-06', 'OCCUPE', 52, 1),
(7, 'CARDIOLO-07', 'OCCUPE', 64, 1),
(8, 'CARDIOLO-08', 'OCCUPE', 60, 1),
(9, 'CHIRURGI-01', 'OCCUPE', 43, 2),
(10, 'CHIRURGI-02', 'OCCUPE', 37, 2),
(11, 'CHIRURGI-03', 'LIBRE', 38, 2),
(12, 'CHIRURGI-04', 'OCCUPE', 42, 2),
(13, 'CHIRURGI-05', 'LIBRE', 33, 2),
(14, 'CHIRURGI-06', 'OCCUPE', 34, 2),
(15, 'CHIRURGI-07', 'OCCUPE', 36, 2),
(16, 'CHIRURGI-08', 'OCCUPE', 48, 2),
(17, 'CHIRURGI-09', 'OCCUPE', 42, 2),
(18, 'CHIRURGI-10', 'OCCUPE', 30, 2),
(19, 'CHIRURGI-11', 'OCCUPE', 38, 2),
(20, 'CHIRURGI-12', 'LIBRE', 41, 2),
(21, 'MATERNIT-01', 'OCCUPE', 37, 3),
(22, 'MATERNIT-02', 'OCCUPE', 51, 3),
(23, 'MATERNIT-03', 'OCCUPE', 44, 3),
(24, 'MATERNIT-04', 'OCCUPE', 44, 3),
(25, 'MATERNIT-05', 'OCCUPE', 38, 3),
(26, 'MATERNIT-06', 'OCCUPE', 50, 3),
(27, 'MATERNIT-07', 'OCCUPE', 58, 3),
(28, 'MATERNIT-08', 'LIBRE', 37, 3),
(29, 'MATERNIT-09', 'OCCUPE', 50, 3),
(30, 'MATERNIT-10', 'OCCUPE', 48, 3);

-- --------------------------------------------------------

--
-- Structure de la table `reservation`
--

CREATE TABLE `reservation` (
  `id` bigint(20) NOT NULL,
  `codeIntervention` varchar(40) NOT NULL,
  `dateArrivee` datetime(6) DEFAULT NULL,
  `dateCreation` datetime(6) NOT NULL,
  `dateExpiration` datetime(6) NOT NULL,
  `gravite` int(11) NOT NULL,
  `motifAnnulation` varchar(255) DEFAULT NULL,
  `numeroReservation` varchar(40) NOT NULL,
  `statut` enum('ANNULEE','CONFIRMEE','EXPIREE','PRE_RESERVEE') NOT NULL,
  `lit_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Structure de la table `service_hospitalier`
--

CREATE TABLE `service_hospitalier` (
  `id` bigint(20) NOT NULL,
  `sortiesPrevues2h` int(11) NOT NULL,
  `specialisteDeGarde` bit(1) NOT NULL,
  `specialite` enum('CARDIOLOGIE','CHIRURGIE_GENERALE','MATERNITE','NEUROCHIRURGIE','NEUROLOGIE','PEDIATRIE','PNEUMOLOGIE','REANIMATION','TRAUMATOLOGIE') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `service_hospitalier`
--

INSERT INTO `service_hospitalier` (`id`, `sortiesPrevues2h`, `specialisteDeGarde`, `specialite`) VALUES
(1, 2, b'1', 'CARDIOLOGIE'),
(2, 3, b'1', 'CHIRURGIE_GENERALE'),
(3, 1, b'0', 'MATERNITE');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `equipement`
--
ALTER TABLE `equipement`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKex4xxo5sfa68xq825tmq5mle0` (`type`);

--
-- Index pour la table `etat_urgences`
--
ALTER TABLE `etat_urgences`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `lit`
--
ALTER TABLE `lit`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK67l21igu4ytksgvgaiimat2ao` (`numero`),
  ADD KEY `FKf53g3cpaq1k6er83bu7q0v3nt` (`service_id`);

--
-- Index pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK9de8hgy1x0ktjcm21vfavh2sy` (`codeIntervention`),
  ADD UNIQUE KEY `UK8pa2gevvrc6wagi3c6f7qp2ss` (`numeroReservation`),
  ADD KEY `FK6yf12foir6yhwtyj7uaeptrqx` (`lit_id`);

--
-- Index pour la table `service_hospitalier`
--
ALTER TABLE `service_hospitalier`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkfq0dy8lb45ku18lmy11wxntm` (`specialite`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `equipement`
--
ALTER TABLE `equipement`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `etat_urgences`
--
ALTER TABLE `etat_urgences`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT pour la table `lit`
--
ALTER TABLE `lit`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=31;

--
-- AUTO_INCREMENT pour la table `reservation`
--
ALTER TABLE `reservation`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `service_hospitalier`
--
ALTER TABLE `service_hospitalier`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `lit`
--
ALTER TABLE `lit`
  ADD CONSTRAINT `FKf53g3cpaq1k6er83bu7q0v3nt` FOREIGN KEY (`service_id`) REFERENCES `service_hospitalier` (`id`);

--
-- Contraintes pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD CONSTRAINT `FK6yf12foir6yhwtyj7uaeptrqx` FOREIGN KEY (`lit_id`) REFERENCES `lit` (`id`);
--
-- Base de données : `pulsar_hopital_hb`
--
DROP DATABASE IF EXISTS `pulsar_hopital_hb`;
CREATE DATABASE IF NOT EXISTS `pulsar_hopital_hb` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pulsar_hopital_hb`;

-- --------------------------------------------------------

--
-- Structure de la table `equipement`
--

CREATE TABLE `equipement` (
  `id` bigint(20) NOT NULL,
  `operationnel` bit(1) NOT NULL,
  `type` enum('BLOC_OPERATOIRE','IRM','RESPIRATEUR','SALLE_CATHETERISME','SCANNER') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `equipement`
--

INSERT INTO `equipement` (`id`, `operationnel`, `type`) VALUES
(1, b'1', 'SCANNER'),
(2, b'1', 'IRM'),
(3, b'1', 'SALLE_CATHETERISME'),
(4, b'1', 'BLOC_OPERATOIRE'),
(5, b'1', 'RESPIRATEUR');

-- --------------------------------------------------------

--
-- Structure de la table `etat_urgences`
--

CREATE TABLE `etat_urgences` (
  `id` bigint(20) NOT NULL,
  `attenteMoyenneMinutes` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `etat_urgences`
--

INSERT INTO `etat_urgences` (`id`, `attenteMoyenneMinutes`) VALUES
(1, 154);

-- --------------------------------------------------------

--
-- Structure de la table `lit`
--

CREATE TABLE `lit` (
  `id` bigint(20) NOT NULL,
  `numero` varchar(20) NOT NULL,
  `statut` enum('LIBRE','OCCUPE','RESERVE') NOT NULL,
  `version` bigint(20) DEFAULT NULL,
  `service_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `lit`
--

INSERT INTO `lit` (`id`, `numero`, `statut`, `version`, `service_id`) VALUES
(1, 'CARDIOLO-01', 'OCCUPE', 30, 1),
(2, 'CARDIOLO-02', 'OCCUPE', 9, 1),
(3, 'CARDIOLO-03', 'OCCUPE', 20, 1),
(4, 'CARDIOLO-04', 'LIBRE', 15, 1),
(5, 'CARDIOLO-05', 'OCCUPE', 32, 1),
(6, 'CARDIOLO-06', 'OCCUPE', 20, 1),
(7, 'CARDIOLO-07', 'OCCUPE', 30, 1),
(8, 'CARDIOLO-08', 'LIBRE', 15, 1),
(9, 'CARDIOLO-09', 'OCCUPE', 24, 1),
(10, 'CARDIOLO-10', 'OCCUPE', 32, 1),
(11, 'CARDIOLO-11', 'OCCUPE', 14, 1),
(12, 'CARDIOLO-12', 'OCCUPE', 16, 1),
(13, 'CARDIOLO-13', 'OCCUPE', 12, 1),
(14, 'CARDIOLO-14', 'OCCUPE', 18, 1),
(15, 'CARDIOLO-15', 'OCCUPE', 26, 1),
(16, 'CARDIOLO-16', 'OCCUPE', 20, 1),
(17, 'CARDIOLO-17', 'LIBRE', 13, 1),
(18, 'CARDIOLO-18', 'LIBRE', 17, 1),
(19, 'CARDIOLO-19', 'OCCUPE', 14, 1),
(20, 'CARDIOLO-20', 'OCCUPE', 28, 1),
(21, 'CARDIOLO-21', 'OCCUPE', 20, 1),
(22, 'CARDIOLO-22', 'OCCUPE', 14, 1),
(23, 'CARDIOLO-23', 'OCCUPE', 16, 1),
(24, 'CARDIOLO-24', 'LIBRE', 21, 1),
(25, 'NEUROLOG-01', 'LIBRE', 38, 2),
(26, 'NEUROLOG-02', 'OCCUPE', 12, 2),
(27, 'NEUROLOG-03', 'OCCUPE', 20, 2),
(28, 'NEUROLOG-04', 'OCCUPE', 24, 2),
(29, 'NEUROLOG-05', 'OCCUPE', 28, 2),
(30, 'NEUROLOG-06', 'OCCUPE', 27, 2),
(31, 'NEUROLOG-07', 'OCCUPE', 32, 2),
(32, 'NEUROLOG-08', 'LIBRE', 19, 2),
(33, 'NEUROLOG-09', 'OCCUPE', 24, 2),
(34, 'NEUROLOG-10', 'OCCUPE', 39, 2),
(35, 'NEUROLOG-11', 'OCCUPE', 16, 2),
(36, 'NEUROLOG-12', 'OCCUPE', 20, 2),
(37, 'NEUROLOG-13', 'OCCUPE', 26, 2),
(38, 'NEUROLOG-14', 'OCCUPE', 30, 2),
(39, 'NEUROLOG-15', 'OCCUPE', 22, 2),
(40, 'NEUROLOG-16', 'OCCUPE', 20, 2),
(41, 'NEUROLOG-17', 'OCCUPE', 22, 2),
(42, 'NEUROLOG-18', 'OCCUPE', 34, 2),
(43, 'REANIMAT-01', 'OCCUPE', 44, 3),
(44, 'REANIMAT-02', 'OCCUPE', 44, 3),
(45, 'REANIMAT-03', 'OCCUPE', 42, 3),
(46, 'REANIMAT-04', 'OCCUPE', 46, 3),
(47, 'REANIMAT-05', 'OCCUPE', 38, 3),
(48, 'REANIMAT-06', 'OCCUPE', 42, 3),
(49, 'REANIMAT-07', 'OCCUPE', 30, 3),
(50, 'REANIMAT-08', 'LIBRE', 57, 3),
(51, 'REANIMAT-09', 'OCCUPE', 42, 3),
(52, 'REANIMAT-10', 'OCCUPE', 38, 3),
(53, 'REANIMAT-11', 'OCCUPE', 42, 3),
(54, 'REANIMAT-12', 'OCCUPE', 34, 3),
(55, 'TRAUMATO-01', 'OCCUPE', 19, 4),
(56, 'TRAUMATO-02', 'OCCUPE', 19, 4),
(57, 'TRAUMATO-03', 'OCCUPE', 15, 4),
(58, 'TRAUMATO-04', 'OCCUPE', 13, 4),
(59, 'TRAUMATO-05', 'LIBRE', 19, 4),
(60, 'TRAUMATO-06', 'OCCUPE', 18, 4),
(61, 'TRAUMATO-07', 'LIBRE', 21, 4),
(62, 'TRAUMATO-08', 'OCCUPE', 20, 4),
(63, 'TRAUMATO-09', 'LIBRE', 31, 4),
(64, 'TRAUMATO-10', 'OCCUPE', 10, 4),
(65, 'TRAUMATO-11', 'OCCUPE', 18, 4),
(66, 'TRAUMATO-12', 'OCCUPE', 14, 4),
(67, 'TRAUMATO-13', 'OCCUPE', 10, 4),
(68, 'TRAUMATO-14', 'LIBRE', 15, 4),
(69, 'TRAUMATO-15', 'OCCUPE', 6, 4),
(70, 'TRAUMATO-16', 'OCCUPE', 12, 4),
(71, 'TRAUMATO-17', 'OCCUPE', 14, 4),
(72, 'TRAUMATO-18', 'OCCUPE', 10, 4),
(73, 'TRAUMATO-19', 'OCCUPE', 8, 4),
(74, 'TRAUMATO-20', 'OCCUPE', 10, 4),
(75, 'TRAUMATO-21', 'OCCUPE', 18, 4),
(76, 'TRAUMATO-22', 'LIBRE', 11, 4),
(77, 'TRAUMATO-23', 'OCCUPE', 18, 4),
(78, 'TRAUMATO-24', 'OCCUPE', 24, 4),
(79, 'TRAUMATO-25', 'OCCUPE', 14, 4),
(80, 'TRAUMATO-26', 'OCCUPE', 14, 4),
(81, 'TRAUMATO-27', 'OCCUPE', 8, 4),
(82, 'TRAUMATO-28', 'OCCUPE', 22, 4),
(83, 'TRAUMATO-29', 'OCCUPE', 22, 4),
(84, 'TRAUMATO-30', 'OCCUPE', 12, 4),
(85, 'NEUROCHI-01', 'LIBRE', 64, 5),
(86, 'NEUROCHI-02', 'OCCUPE', 50, 5),
(87, 'NEUROCHI-03', 'OCCUPE', 46, 5),
(88, 'NEUROCHI-04', 'OCCUPE', 42, 5),
(89, 'NEUROCHI-05', 'LIBRE', 57, 5),
(90, 'NEUROCHI-06', 'OCCUPE', 42, 5),
(91, 'NEUROCHI-07', 'LIBRE', 53, 5),
(92, 'NEUROCHI-08', 'OCCUPE', 50, 5),
(93, 'NEUROCHI-09', 'OCCUPE', 32, 5),
(94, 'NEUROCHI-10', 'OCCUPE', 54, 5);

-- --------------------------------------------------------

--
-- Structure de la table `reservation`
--

CREATE TABLE `reservation` (
  `id` bigint(20) NOT NULL,
  `codeIntervention` varchar(40) NOT NULL,
  `dateArrivee` datetime(6) DEFAULT NULL,
  `dateCreation` datetime(6) NOT NULL,
  `dateExpiration` datetime(6) NOT NULL,
  `gravite` int(11) NOT NULL,
  `motifAnnulation` varchar(255) DEFAULT NULL,
  `numeroReservation` varchar(40) NOT NULL,
  `statut` enum('ANNULEE','CONFIRMEE','EXPIREE','PRE_RESERVEE') NOT NULL,
  `lit_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `reservation`
--

INSERT INTO `reservation` (`id`, `codeIntervention`, `dateArrivee`, `dateCreation`, `dateExpiration`, `gravite`, `motifAnnulation`, `numeroReservation`, `statut`, `lit_id`) VALUES
(5, 'INT-20261203-B10C', NULL, '2026-12-03 12:04:48.000000', '2026-12-03 12:30:48.000000', 7, 'Patient redirige', 'RES-CHU-HB-9DB5A0', 'ANNULEE', 26),
(6, 'INT-20261203-B19B', '2026-12-03 13:12:59.000000', '2026-12-03 13:12:03.000000', '2026-12-03 13:35:03.000000', 7, NULL, 'RES-CHU-HB-2579D8', 'CONFIRMEE', 25),
(7, 'INT-20261203-77A5', NULL, '2026-12-03 13:20:12.000000', '2026-12-03 13:20:12.000000', 7, NULL, 'RES-CHU-HB-0DDF9E', 'EXPIREE', 37),
(8, 'INT-20261203-227F', '2026-12-03 14:30:56.000000', '2026-12-03 14:30:10.000000', '2026-12-03 15:01:10.000000', 9, NULL, 'RES-CHU-HB-827223', 'CONFIRMEE', 34),
(9, 'INT-20261203-DAAE', '2026-12-03 14:59:37.000000', '2026-12-03 14:58:22.000000', '2026-12-03 15:27:22.000000', 7, NULL, 'RES-CHU-HB-0E27D0', 'CONFIRMEE', 30),
(18, 'TEST-CONC-ca49879c', NULL, '2026-12-03 16:18:28.000000', '2026-12-03 16:43:28.000000', 5, 'Nettoyage test de concurrence', 'RES-CHU-HB-1C319D', 'ANNULEE', 59),
(20, 'TEST-CONC-c4309e1a', NULL, '2026-12-03 16:18:28.000000', '2026-12-03 16:43:28.000000', 5, 'Nettoyage test de concurrence', 'RES-CHU-HB-4FB03A', 'ANNULEE', 61),
(22, 'TEST-CONC-7d85dd08', NULL, '2026-12-03 16:18:28.000000', '2026-12-03 16:43:28.000000', 5, 'Nettoyage test de concurrence', 'RES-CHU-HB-FF454E', 'ANNULEE', 63),
(30, 'TEST-CONC-713e5c9b', NULL, '2026-12-03 16:18:28.000000', '2026-12-03 16:43:28.000000', 5, 'Nettoyage test de concurrence', 'RES-CHU-HB-81AB77', 'ANNULEE', 68),
(31, 'TEST-CONC-10c0da92', NULL, '2026-12-03 16:18:28.000000', '2026-12-03 16:43:28.000000', 5, 'Nettoyage test de concurrence', 'RES-CHU-HB-54B4BA', 'ANNULEE', 76);

-- --------------------------------------------------------

--
-- Structure de la table `service_hospitalier`
--

CREATE TABLE `service_hospitalier` (
  `id` bigint(20) NOT NULL,
  `sortiesPrevues2h` int(11) NOT NULL,
  `specialisteDeGarde` bit(1) NOT NULL,
  `specialite` enum('CARDIOLOGIE','CHIRURGIE_GENERALE','MATERNITE','NEUROCHIRURGIE','NEUROLOGIE','PEDIATRIE','PNEUMOLOGIE','REANIMATION','TRAUMATOLOGIE') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `service_hospitalier`
--

INSERT INTO `service_hospitalier` (`id`, `sortiesPrevues2h`, `specialisteDeGarde`, `specialite`) VALUES
(1, 1, b'1', 'CARDIOLOGIE'),
(2, 0, b'1', 'NEUROLOGIE'),
(3, 3, b'1', 'REANIMATION'),
(4, 2, b'0', 'TRAUMATOLOGIE'),
(5, 3, b'1', 'NEUROCHIRURGIE');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `equipement`
--
ALTER TABLE `equipement`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKex4xxo5sfa68xq825tmq5mle0` (`type`);

--
-- Index pour la table `etat_urgences`
--
ALTER TABLE `etat_urgences`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `lit`
--
ALTER TABLE `lit`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK67l21igu4ytksgvgaiimat2ao` (`numero`),
  ADD KEY `FKf53g3cpaq1k6er83bu7q0v3nt` (`service_id`);

--
-- Index pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK9de8hgy1x0ktjcm21vfavh2sy` (`codeIntervention`),
  ADD UNIQUE KEY `UK8pa2gevvrc6wagi3c6f7qp2ss` (`numeroReservation`),
  ADD KEY `FK6yf12foir6yhwtyj7uaeptrqx` (`lit_id`);

--
-- Index pour la table `service_hospitalier`
--
ALTER TABLE `service_hospitalier`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkfq0dy8lb45ku18lmy11wxntm` (`specialite`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `equipement`
--
ALTER TABLE `equipement`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `etat_urgences`
--
ALTER TABLE `etat_urgences`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT pour la table `lit`
--
ALTER TABLE `lit`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=95;

--
-- AUTO_INCREMENT pour la table `reservation`
--
ALTER TABLE `reservation`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=34;

--
-- AUTO_INCREMENT pour la table `service_hospitalier`
--
ALTER TABLE `service_hospitalier`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `lit`
--
ALTER TABLE `lit`
  ADD CONSTRAINT `FKf53g3cpaq1k6er83bu7q0v3nt` FOREIGN KEY (`service_id`) REFERENCES `service_hospitalier` (`id`);

--
-- Contraintes pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD CONSTRAINT `FK6yf12foir6yhwtyj7uaeptrqx` FOREIGN KEY (`lit_id`) REFERENCES `lit` (`id`);
--
-- Base de données : `pulsar_hopital_hc`
--
DROP DATABASE IF EXISTS `pulsar_hopital_hc`;
CREATE DATABASE IF NOT EXISTS `pulsar_hopital_hc` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pulsar_hopital_hc`;

-- --------------------------------------------------------

--
-- Structure de la table `equipement`
--

CREATE TABLE `equipement` (
  `id` bigint(20) NOT NULL,
  `operationnel` bit(1) NOT NULL,
  `type` enum('BLOC_OPERATOIRE','IRM','RESPIRATEUR','SALLE_CATHETERISME','SCANNER') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `equipement`
--

INSERT INTO `equipement` (`id`, `operationnel`, `type`) VALUES
(1, b'0', 'SCANNER'),
(2, b'1', 'BLOC_OPERATOIRE'),
(3, b'1', 'RESPIRATEUR');

-- --------------------------------------------------------

--
-- Structure de la table `etat_urgences`
--

CREATE TABLE `etat_urgences` (
  `id` bigint(20) NOT NULL,
  `attenteMoyenneMinutes` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `etat_urgences`
--

INSERT INTO `etat_urgences` (`id`, `attenteMoyenneMinutes`) VALUES
(1, 35);

-- --------------------------------------------------------

--
-- Structure de la table `lit`
--

CREATE TABLE `lit` (
  `id` bigint(20) NOT NULL,
  `numero` varchar(20) NOT NULL,
  `statut` enum('LIBRE','OCCUPE','RESERVE') NOT NULL,
  `version` bigint(20) DEFAULT NULL,
  `service_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `lit`
--

INSERT INTO `lit` (`id`, `numero`, `statut`, `version`, `service_id`) VALUES
(1, 'CARDIOLO-01', 'OCCUPE', 23, 1),
(2, 'CARDIOLO-02', 'LIBRE', 18, 1),
(3, 'CARDIOLO-03', 'OCCUPE', 23, 1),
(4, 'CARDIOLO-04', 'OCCUPE', 24, 1),
(5, 'CARDIOLO-05', 'OCCUPE', 22, 1),
(6, 'CARDIOLO-06', 'LIBRE', 31, 1),
(7, 'CARDIOLO-07', 'LIBRE', 17, 1),
(8, 'CARDIOLO-08', 'OCCUPE', 18, 1),
(9, 'CARDIOLO-09', 'LIBRE', 23, 1),
(10, 'CARDIOLO-10', 'OCCUPE', 24, 1),
(11, 'CARDIOLO-11', 'OCCUPE', 20, 1),
(12, 'CARDIOLO-12', 'LIBRE', 19, 1),
(13, 'CARDIOLO-13', 'OCCUPE', 16, 1),
(14, 'CARDIOLO-14', 'OCCUPE', 28, 1),
(15, 'CARDIOLO-15', 'OCCUPE', 20, 1),
(16, 'CARDIOLO-16', 'OCCUPE', 16, 1),
(17, 'CARDIOLO-17', 'OCCUPE', 22, 1),
(18, 'CARDIOLO-18', 'OCCUPE', 26, 1),
(19, 'CARDIOLO-19', 'OCCUPE', 22, 1),
(20, 'CARDIOLO-20', 'OCCUPE', 24, 1),
(21, 'NEUROLOG-01', 'OCCUPE', 21, 2),
(22, 'NEUROLOG-02', 'OCCUPE', 29, 2),
(23, 'NEUROLOG-03', 'OCCUPE', 23, 2),
(24, 'NEUROLOG-04', 'LIBRE', 25, 2),
(25, 'NEUROLOG-05', 'LIBRE', 27, 2),
(26, 'NEUROLOG-06', 'OCCUPE', 34, 2),
(27, 'NEUROLOG-07', 'OCCUPE', 30, 2),
(28, 'NEUROLOG-08', 'OCCUPE', 32, 2),
(29, 'NEUROLOG-09', 'OCCUPE', 28, 2),
(30, 'NEUROLOG-10', 'OCCUPE', 26, 2),
(31, 'NEUROLOG-11', 'OCCUPE', 16, 2),
(32, 'NEUROLOG-12', 'OCCUPE', 36, 2),
(33, 'NEUROLOG-13', 'OCCUPE', 24, 2),
(34, 'NEUROLOG-14', 'OCCUPE', 30, 2),
(35, 'NEUROLOG-15', 'OCCUPE', 26, 2),
(36, 'NEUROLOG-16', 'OCCUPE', 30, 2),
(37, 'PEDIATRI-01', 'OCCUPE', 23, 3),
(38, 'PEDIATRI-02', 'OCCUPE', 17, 3),
(39, 'PEDIATRI-03', 'OCCUPE', 15, 3),
(40, 'PEDIATRI-04', 'OCCUPE', 21, 3),
(41, 'PEDIATRI-05', 'OCCUPE', 11, 3),
(42, 'PEDIATRI-06', 'OCCUPE', 17, 3),
(43, 'PEDIATRI-07', 'OCCUPE', 16, 3),
(44, 'PEDIATRI-08', 'OCCUPE', 10, 3),
(45, 'PEDIATRI-09', 'OCCUPE', 18, 3),
(46, 'PEDIATRI-10', 'LIBRE', 23, 3),
(47, 'PEDIATRI-11', 'OCCUPE', 16, 3),
(48, 'PEDIATRI-12', 'OCCUPE', 10, 3),
(49, 'PEDIATRI-13', 'OCCUPE', 22, 3),
(50, 'PEDIATRI-14', 'OCCUPE', 22, 3),
(51, 'PEDIATRI-15', 'OCCUPE', 14, 3),
(52, 'PEDIATRI-16', 'OCCUPE', 14, 3),
(53, 'PEDIATRI-17', 'OCCUPE', 14, 3),
(54, 'PEDIATRI-18', 'OCCUPE', 14, 3),
(55, 'PEDIATRI-19', 'OCCUPE', 14, 3),
(56, 'PEDIATRI-20', 'OCCUPE', 24, 3),
(57, 'PEDIATRI-21', 'OCCUPE', 12, 3),
(58, 'PEDIATRI-22', 'OCCUPE', 14, 3),
(59, 'PEDIATRI-23', 'OCCUPE', 16, 3),
(60, 'PEDIATRI-24', 'OCCUPE', 18, 3),
(61, 'PEDIATRI-25', 'OCCUPE', 18, 3),
(62, 'MATERNIT-01', 'OCCUPE', 19, 4),
(63, 'MATERNIT-02', 'OCCUPE', 17, 4),
(64, 'MATERNIT-03', 'OCCUPE', 27, 4),
(65, 'MATERNIT-04', 'OCCUPE', 17, 4),
(66, 'MATERNIT-05', 'OCCUPE', 17, 4),
(67, 'MATERNIT-06', 'LIBRE', 23, 4),
(68, 'MATERNIT-07', 'OCCUPE', 10, 4),
(69, 'MATERNIT-08', 'LIBRE', 19, 4),
(70, 'MATERNIT-09', 'OCCUPE', 18, 4),
(71, 'MATERNIT-10', 'OCCUPE', 16, 4),
(72, 'MATERNIT-11', 'OCCUPE', 20, 4),
(73, 'MATERNIT-12', 'OCCUPE', 24, 4),
(74, 'MATERNIT-13', 'OCCUPE', 22, 4),
(75, 'MATERNIT-14', 'OCCUPE', 12, 4),
(76, 'MATERNIT-15', 'OCCUPE', 14, 4),
(77, 'MATERNIT-16', 'OCCUPE', 20, 4),
(78, 'MATERNIT-17', 'OCCUPE', 18, 4),
(79, 'MATERNIT-18', 'OCCUPE', 12, 4),
(80, 'MATERNIT-19', 'OCCUPE', 16, 4),
(81, 'MATERNIT-20', 'OCCUPE', 14, 4),
(82, 'MATERNIT-21', 'LIBRE', 13, 4),
(83, 'MATERNIT-22', 'OCCUPE', 14, 4),
(84, 'MATERNIT-23', 'OCCUPE', 16, 4),
(85, 'MATERNIT-24', 'LIBRE', 23, 4),
(86, 'MATERNIT-25', 'OCCUPE', 16, 4),
(87, 'MATERNIT-26', 'OCCUPE', 8, 4),
(88, 'MATERNIT-27', 'OCCUPE', 22, 4),
(89, 'MATERNIT-28', 'OCCUPE', 30, 4),
(90, 'REANIMAT-01', 'OCCUPE', 39, 5),
(91, 'REANIMAT-02', 'OCCUPE', 39, 5),
(92, 'REANIMAT-03', 'OCCUPE', 34, 5),
(93, 'REANIMAT-04', 'OCCUPE', 46, 5),
(94, 'REANIMAT-05', 'OCCUPE', 38, 5),
(95, 'REANIMAT-06', 'LIBRE', 45, 5),
(96, 'REANIMAT-07', 'OCCUPE', 58, 5),
(97, 'REANIMAT-08', 'OCCUPE', 44, 5),
(98, 'REANIMAT-09', 'OCCUPE', 46, 5),
(99, 'REANIMAT-10', 'OCCUPE', 54, 5);

-- --------------------------------------------------------

--
-- Structure de la table `reservation`
--

CREATE TABLE `reservation` (
  `id` bigint(20) NOT NULL,
  `codeIntervention` varchar(40) NOT NULL,
  `dateArrivee` datetime(6) DEFAULT NULL,
  `dateCreation` datetime(6) NOT NULL,
  `dateExpiration` datetime(6) NOT NULL,
  `gravite` int(11) NOT NULL,
  `motifAnnulation` varchar(255) DEFAULT NULL,
  `numeroReservation` varchar(40) NOT NULL,
  `statut` enum('ANNULEE','CONFIRMEE','EXPIREE','PRE_RESERVEE') NOT NULL,
  `lit_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Structure de la table `service_hospitalier`
--

CREATE TABLE `service_hospitalier` (
  `id` bigint(20) NOT NULL,
  `sortiesPrevues2h` int(11) NOT NULL,
  `specialisteDeGarde` bit(1) NOT NULL,
  `specialite` enum('CARDIOLOGIE','CHIRURGIE_GENERALE','MATERNITE','NEUROCHIRURGIE','NEUROLOGIE','PEDIATRIE','PNEUMOLOGIE','REANIMATION','TRAUMATOLOGIE') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `service_hospitalier`
--

INSERT INTO `service_hospitalier` (`id`, `sortiesPrevues2h`, `specialisteDeGarde`, `specialite`) VALUES
(1, 1, b'1', 'CARDIOLOGIE'),
(2, 2, b'1', 'NEUROLOGIE'),
(3, 2, b'1', 'PEDIATRIE'),
(4, 2, b'1', 'MATERNITE'),
(5, 1, b'1', 'REANIMATION');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `equipement`
--
ALTER TABLE `equipement`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKex4xxo5sfa68xq825tmq5mle0` (`type`);

--
-- Index pour la table `etat_urgences`
--
ALTER TABLE `etat_urgences`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `lit`
--
ALTER TABLE `lit`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK67l21igu4ytksgvgaiimat2ao` (`numero`),
  ADD KEY `FKf53g3cpaq1k6er83bu7q0v3nt` (`service_id`);

--
-- Index pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK9de8hgy1x0ktjcm21vfavh2sy` (`codeIntervention`),
  ADD UNIQUE KEY `UK8pa2gevvrc6wagi3c6f7qp2ss` (`numeroReservation`),
  ADD KEY `FK6yf12foir6yhwtyj7uaeptrqx` (`lit_id`);

--
-- Index pour la table `service_hospitalier`
--
ALTER TABLE `service_hospitalier`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkfq0dy8lb45ku18lmy11wxntm` (`specialite`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `equipement`
--
ALTER TABLE `equipement`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `etat_urgences`
--
ALTER TABLE `etat_urgences`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT pour la table `lit`
--
ALTER TABLE `lit`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=100;

--
-- AUTO_INCREMENT pour la table `reservation`
--
ALTER TABLE `reservation`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `service_hospitalier`
--
ALTER TABLE `service_hospitalier`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `lit`
--
ALTER TABLE `lit`
  ADD CONSTRAINT `FKf53g3cpaq1k6er83bu7q0v3nt` FOREIGN KEY (`service_id`) REFERENCES `service_hospitalier` (`id`);

--
-- Contraintes pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD CONSTRAINT `FK6yf12foir6yhwtyj7uaeptrqx` FOREIGN KEY (`lit_id`) REFERENCES `lit` (`id`);
--
-- Base de données : `pulsar_plateforme`
--
DROP DATABASE IF EXISTS `pulsar_plateforme`;
CREATE DATABASE IF NOT EXISTS `pulsar_plateforme` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pulsar_plateforme`;

-- --------------------------------------------------------

--
-- Structure de la table `ambulance`
--

CREATE TABLE `ambulance` (
  `id` bigint(20) NOT NULL,
  `immatriculation` varchar(20) NOT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `statut` enum('DISPONIBLE','EN_INTERVENTION','HORS_SERVICE') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `ambulance`
--

INSERT INTO `ambulance` (`id`, `immatriculation`, `latitude`, `longitude`, `statut`) VALUES
(1, 'SAMU-SFX-01', 34.7353, 10.7499, 'DISPONIBLE'),
(2, 'SAMU-SFX-02', 34.7353, 10.7499, 'DISPONIBLE'),
(3, 'SAMU-SFX-03', 34.67, 10.7, 'DISPONIBLE'),
(4, 'PROTCIV-SFX-04', 34.76, 10.69, 'DISPONIBLE'),
(5, 'SAMU-SFX-05', 34.73, 10.74, 'DISPONIBLE');

-- --------------------------------------------------------

--
-- Structure de la table `constantes_vitales`
--

CREATE TABLE `constantes_vitales` (
  `id` bigint(20) NOT NULL,
  `conscience` enum('ALERTE','AUCUNE_REPONSE','CONFUSION','REPONSE_DOULEUR','REPONSE_VOIX') NOT NULL,
  `dateMesure` datetime(6) NOT NULL,
  `frequenceCardiaque` int(11) NOT NULL,
  `frequenceRespiratoire` int(11) NOT NULL,
  `oxygeneSupplementaire` bit(1) NOT NULL,
  `pressionSystolique` int(11) NOT NULL,
  `saturationO2` int(11) NOT NULL,
  `scoreGlasgow` int(11) DEFAULT NULL,
  `temperature` double NOT NULL,
  `intervention_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `constantes_vitales`
--

INSERT INTO `constantes_vitales` (`id`, `conscience`, `dateMesure`, `frequenceCardiaque`, `frequenceRespiratoire`, `oxygeneSupplementaire`, `pressionSystolique`, `saturationO2`, `scoreGlasgow`, `temperature`, `intervention_id`) VALUES
(1, 'CONFUSION', '2026-12-02 22:00:04.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 1),
(2, 'REPONSE_VOIX', '2026-12-02 22:02:00.000000', 110, 26, b'1', 185, 91, 12, 37.4, 1),
(3, 'CONFUSION', '2026-12-03 08:44:02.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 2),
(4, 'CONFUSION', '2026-12-03 11:07:52.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 3),
(5, 'REPONSE_DOULEUR', '2026-12-03 11:14:00.000000', 118, 27, b'1', 190, 90, 8, 37.5, 3),
(6, 'ALERTE', '2026-12-03 11:25:14.000000', 88, 18, b'0', 120, 98, NULL, 37, 4),
(7, 'CONFUSION', '2026-12-03 11:57:26.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 5),
(8, 'CONFUSION', '2026-12-03 13:10:20.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 6),
(9, 'CONFUSION', '2026-12-03 13:16:19.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 7),
(10, 'CONFUSION', '2026-12-03 13:18:50.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 8),
(11, 'CONFUSION', '2026-12-03 14:14:55.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 9),
(12, 'REPONSE_DOULEUR', '2026-12-03 14:16:59.000000', 98, 22, b'0', 175, 89, 8, 37.2, 9),
(13, 'ALERTE', '2026-12-03 14:34:05.000000', 112, 20, b'0', 140, 95, NULL, 36.8, 10),
(14, 'CONFUSION', '2026-12-03 14:53:03.000000', 98, 22, b'0', 175, 94, NULL, 37.2, 11);

-- --------------------------------------------------------

--
-- Structure de la table `decision_orientation`
--

CREATE TABLE `decision_orientation` (
  `id` bigint(20) NOT NULL,
  `classement` text DEFAULT NULL,
  `dateDecision` datetime(6) NOT NULL,
  `justification` varchar(2000) DEFAULT NULL,
  `niveauGravite` varchar(20) NOT NULL,
  `scoreHopital` double DEFAULT NULL,
  `scoreNews2` int(11) NOT NULL,
  `valideeParRegulateur` bit(1) NOT NULL,
  `hopital_choisi_id` bigint(20) DEFAULT NULL,
  `intervention_id` bigint(20) NOT NULL,
  `dateValidation` datetime(6) DEFAULT NULL,
  `dureeTrajetMinutes` int(11) DEFAULT NULL,
  `specialiteRecommandee` varchar(30) DEFAULT NULL,
  `typeDecision` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `decision_orientation`
--

INSERT INTO `decision_orientation` (`id`, `classement`, `dateDecision`, `justification`, `niveauGravite`, `scoreHopital`, `scoreNews2`, `valideeParRegulateur`, `hopital_choisi_id`, `intervention_id`, `dateValidation`, `dureeTrajetMinutes`, `specialiteRecommandee`, `typeDecision`) VALUES
(1, '[{\"attenteUrgencesMinutes\":169,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":11,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.3,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.7,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.6,\"scoreTotal\":65.4,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":120,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":180,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"SATURATION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 11:11:08.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 65.4/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 11 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 65.4, 7, b'0', 1, 3, NULL, NULL, NULL, NULL),
(2, '[{\"attenteUrgencesMinutes\":148,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":11,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.2,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.6,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.6,\"scoreTotal\":65.1,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":137,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":157,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 11:14:16.000000', 'Suspicion : AVC. Gravite : NEWS2 = 13 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 65.1/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 11 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 65.1, 13, b'0', 1, 3, NULL, NULL, NULL, NULL),
(3, '[{\"code\":\"CHU-HB\",\"eligible\":false,\"nom\":\"CHU Habib Bourguiba\",\"raisonExclusion\":\"Indisponible (HORS_LIGNE)\"},{\"attenteUrgencesMinutes\":159,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":172,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 11:18:10.000000', 'Suspicion : AVC. Gravite : NEWS2 = 13 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Aucun etablissement ne reunit tous les besoins. Stabilisation recommandee a CHU Hedi Chaker (service REANIMATION, arrivee en 9 min), puis transfert secondaire a organiser. Ecartes : CHU Habib Bourguiba (Indisponible (HORS_LIGNE)) ; CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', NULL, 13, b'0', 2, 3, NULL, NULL, NULL, NULL),
(4, '[{\"attenteUrgencesMinutes\":86,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":11,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.0,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.6,\"scoreCharge\":0.4,\"scoreGarde\":1.0,\"scoreTemps\":0.6,\"scoreTotal\":65.8,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":150,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":180,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 11:19:49.000000', 'Suspicion : AVC. Gravite : NEWS2 = 13 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 65.8/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 11 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 65.8, 13, b'0', 1, 3, NULL, NULL, NULL, NULL),
(5, '[{\"attenteUrgencesMinutes\":158,\"code\":\"CHU-HC\",\"distanceKm\":1.6,\"dureeTrajetMinutes\":7,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.0,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"scoreCapacite\":0.6,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.8,\"scoreTotal\":57.1,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"MATERNITE\"},{\"attenteUrgencesMinutes\":158,\"code\":\"CLIN-SC\",\"distanceKm\":2.8,\"dureeTrajetMinutes\":10,\"eligible\":true,\"litsDisponibles\":1,\"litsPrevusArrivee\":1.2,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"scoreCapacite\":0.2,\"scoreCharge\":0.3,\"scoreGarde\":0.0,\"scoreTemps\":0.7,\"scoreTotal\":29.1,\"specialisteDeGarde\":false,\"specialiteRetenue\":\"MATERNITE\"},{\"attenteUrgencesMinutes\":133,\"code\":\"CHU-HB\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"raisonExclusion\":\"Pas de service MATERNITE\"}]', '2026-12-03 11:26:34.000000', 'Suspicion : ACCOUCHEMENT. Gravite : NEWS2 = 0 (FAIBLE). Besoins : Accouchement : maternite [MATERNITE ; trajet maximal 30 min]. Etablissement recommande : CHU Hedi Chaker (score 57.1/100) - service MATERNITE, 3 lit(s) libre(s), arrivee estimee en 7 min (1.6 km). Patient stable : la charge des etablissements est privilegiee pour eviter de saturer les urgences. Alternatives : Clinique Sfax Centre (score 29.1). Ecartes : CHU Habib Bourguiba (Pas de service MATERNITE).', 'FAIBLE', 57.1, 0, b'0', 2, 4, NULL, NULL, NULL, NULL),
(6, '[{\"attenteUrgencesMinutes\":148,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":11,\"eligible\":true,\"litsDisponibles\":4,\"litsPrevusArrivee\":4.0,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.8,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.6,\"scoreTotal\":68.3,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":82,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":85,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 11:57:59.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 68.3/100) - service NEUROLOGIE, 4 lit(s) libre(s), arrivee estimee en 11 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 68.3, 7, b'1', 1, 5, '2026-12-03 12:03:31.000000', 11, 'NEUROLOGIE', 'ORIENTATION'),
(7, '[{\"attenteUrgencesMinutes\":164,\"code\":\"CHU-HB\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"raisonExclusion\":\"Aucun lit libre en NEUROLOGIE\"},{\"attenteUrgencesMinutes\":26,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":85,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 12:18:59.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Aucun etablissement ne reunit tous les besoins. Stabilisation recommandee a CHU Hedi Chaker (service REANIMATION, arrivee en 9 min), puis transfert secondaire a organiser. Ecartes : CHU Habib Bourguiba (Aucun lit libre en NEUROLOGIE) ; CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', NULL, 7, b'1', 2, 5, '2026-12-03 12:22:04.000000', 9, 'REANIMATION', 'STABILISATION'),
(8, '[{\"attenteUrgencesMinutes\":150,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":11,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.2,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.6,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.6,\"scoreTotal\":65.1,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":28,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":63,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"SATURATION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 12:27:16.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 65.1/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 11 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 65.1, 7, b'1', 1, 5, '2026-12-03 12:27:50.000000', 11, 'NEUROLOGIE', 'ORIENTATION'),
(9, '[{\"attenteUrgencesMinutes\":154,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":8,\"eligible\":true,\"litsDisponibles\":2,\"litsPrevusArrivee\":2.2,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.4,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.7,\"scoreTotal\":66.6,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":80,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":62,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 13:10:54.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 66.6/100) - service NEUROLOGIE, 2 lit(s) libre(s), arrivee estimee en 8 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 66.6, 7, b'1', 1, 6, '2026-12-03 13:11:53.000000', 8, 'NEUROLOGIE', 'ORIENTATION'),
(10, '[{\"attenteUrgencesMinutes\":127,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":16,\"eligible\":true,\"litsDisponibles\":2,\"litsPrevusArrivee\":2.4,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.5,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":52.8,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":84,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":52,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"SATURATION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 13:16:30.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 52.8/100) - service NEUROLOGIE, 2 lit(s) libre(s), arrivee estimee en 16 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 52.8, 7, b'0', 1, 7, NULL, 16, 'NEUROLOGIE', 'ORIENTATION'),
(11, '[{\"attenteUrgencesMinutes\":134,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":16,\"eligible\":true,\"litsDisponibles\":4,\"litsPrevusArrivee\":4.0,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.8,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":59.2,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":94,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":63,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 13:19:01.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 59.2/100) - service NEUROLOGIE, 4 lit(s) libre(s), arrivee estimee en 16 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 59.2, 7, b'1', 1, 8, '2026-12-03 13:19:59.000000', 16, 'NEUROLOGIE', 'ORIENTATION'),
(12, '[{\"attenteUrgencesMinutes\":146,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":16,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.0,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.6,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":55.2,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":57,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":92,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 13:24:28.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 55.2/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 16 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 55.2, 7, b'0', 1, 8, NULL, 16, 'NEUROLOGIE', 'ORIENTATION'),
(13, '[{\"attenteUrgencesMinutes\":171,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":16,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.1,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.6,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":55.7,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":28,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":120,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"SATURATION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 14:14:56.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 55.7/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 16 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 55.7, 7, b'0', 1, 9, NULL, 16, 'NEUROLOGIE', 'ORIENTATION'),
(14, '[{\"attenteUrgencesMinutes\":158,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":16,\"eligible\":true,\"litsDisponibles\":2,\"litsPrevusArrivee\":2.1,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.4,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":51.7,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":5,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":123,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"SATURATION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 14:17:00.000000', 'Suspicion : AVC. Gravite : NEWS2 = 9 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 51.7/100) - service NEUROLOGIE, 2 lit(s) libre(s), arrivee estimee en 16 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 51.7, 9, b'1', 1, 9, '2026-12-03 14:29:51.000000', 16, 'NEUROLOGIE', 'ORIENTATION'),
(15, '[{\"attenteUrgencesMinutes\":158,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":14,\"eligible\":true,\"litsDisponibles\":2,\"litsPrevusArrivee\":2.4,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.5,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":48.5,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"CARDIOLOGIE\"},{\"attenteUrgencesMinutes\":177,\"code\":\"CLIN-SC\",\"distanceKm\":3.8,\"dureeTrajetMinutes\":16,\"eligible\":true,\"litsDisponibles\":1,\"litsPrevusArrivee\":1.0,\"niveauAlerte\":\"NORMAL\",\"nom\":\"Clinique Sfax Centre\",\"scoreCapacite\":0.2,\"scoreCharge\":0.5,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":47.8,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"CARDIOLOGIE\"},{\"attenteUrgencesMinutes\":30,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"Pas de SALLE_CATHETERISME\"}]', '2026-12-03 14:34:05.000000', 'Suspicion : INFARCTUS. Gravite : NEWS2 = 3 (FAIBLE). Besoins : Infarctus : cardiologie interventionnelle (salle de catheterisme) [CARDIOLOGIE ; equipements : SALLE_CATHETERISME ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 48.5/100) - service CARDIOLOGIE, 2 lit(s) libre(s), arrivee estimee en 14 min (3.2 km). Patient stable : la charge des etablissements est privilegiee pour eviter de saturer les urgences. Alternatives : Clinique Sfax Centre (score 47.8). Ecartes : CHU Hedi Chaker (Pas de SALLE_CATHETERISME).', 'FAIBLE', 48.5, 3, b'0', 1, 10, NULL, 14, 'CARDIOLOGIE', 'ORIENTATION'),
(16, '[{\"attenteUrgencesMinutes\":121,\"code\":\"CHU-HB\",\"distanceKm\":3.2,\"dureeTrajetMinutes\":14,\"eligible\":true,\"litsDisponibles\":3,\"litsPrevusArrivee\":3.4,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Habib Bourguiba\",\"scoreCapacite\":0.7,\"scoreCharge\":0.3,\"scoreGarde\":1.0,\"scoreTemps\":0.5,\"scoreTotal\":60.2,\"specialisteDeGarde\":true,\"specialiteRetenue\":\"NEUROLOGIE\"},{\"attenteUrgencesMinutes\":29,\"code\":\"CHU-HC\",\"eligible\":false,\"niveauAlerte\":\"TENSION\",\"nom\":\"CHU Hedi Chaker\",\"raisonExclusion\":\"SCANNER hors service\"},{\"attenteUrgencesMinutes\":140,\"code\":\"CLIN-SC\",\"eligible\":false,\"niveauAlerte\":\"SATURATION\",\"nom\":\"Clinique Sfax Centre\",\"raisonExclusion\":\"Pas de service NEUROLOGIE\"}]', '2026-12-03 14:53:04.000000', 'Suspicion : AVC. Gravite : NEWS2 = 7 (CRITIQUE). Besoins : AVC : neurologie et imagerie cerebrale en urgence [NEUROLOGIE ; equipements : SCANNER ; specialiste de garde obligatoire ; trajet maximal 30 min]. Etablissement recommande : CHU Habib Bourguiba (score 60.2/100) - service NEUROLOGIE, 3 lit(s) libre(s), arrivee estimee en 14 min (3.2 km). Patient grave : le delai de trajet est le critere prioritaire. Ecartes : CHU Hedi Chaker (SCANNER hors service) ; Clinique Sfax Centre (Pas de service NEUROLOGIE).', 'CRITIQUE', 60.2, 7, b'1', 1, 11, '2026-12-03 14:58:21.000000', 14, 'NEUROLOGIE', 'ORIENTATION');

-- --------------------------------------------------------

--
-- Structure de la table `hopital`
--

CREATE TABLE `hopital` (
  `id` bigint(20) NOT NULL,
  `actif` bit(1) NOT NULL,
  `code` varchar(20) NOT NULL,
  `derniereSynchronisation` datetime(6) DEFAULT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `nom` varchar(100) NOT NULL,
  `statutConnexion` enum('EN_LIGNE','HORS_LIGNE','INCONNU') NOT NULL,
  `type` varchar(30) NOT NULL,
  `urlService` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `hopital`
--

INSERT INTO `hopital` (`id`, `actif`, `code`, `derniereSynchronisation`, `latitude`, `longitude`, `nom`, `statutConnexion`, `type`, `urlService`) VALUES
(1, b'1', 'CHU-HB', '2026-12-03 16:21:50.000000', 34.7353, 10.7499, 'CHU Habib Bourguiba', 'EN_LIGNE', 'CHU', 'http://localhost:8081/pulsar/hopital'),
(2, b'1', 'CHU-HC', '2026-12-03 16:21:50.000000', 34.7432, 10.7445, 'CHU Hedi Chaker', 'EN_LIGNE', 'CHU', 'http://localhost:8082/pulsar/hopital'),
(3, b'1', 'CLIN-SC', '2026-12-03 16:21:50.000000', 34.74, 10.76, 'Clinique Sfax Centre', 'EN_LIGNE', 'CLINIQUE_PRIVEE', 'http://localhost:8083/pulsar/hopital');

-- --------------------------------------------------------

--
-- Structure de la table `intervention`
--

CREATE TABLE `intervention` (
  `id` bigint(20) NOT NULL,
  `agePatient` int(11) NOT NULL,
  `codeIntervention` varchar(30) NOT NULL,
  `dateCreation` datetime(6) NOT NULL,
  `latitudePatient` double NOT NULL,
  `longitudePatient` double NOT NULL,
  `sexe` varchar(1) DEFAULT NULL,
  `statut` enum('ANNULEE','CREEE','LIT_RESERVE','ORIENTEE','PATIENT_ARRIVE') NOT NULL,
  `suspicion` enum('ACCOUCHEMENT','AUTRE','AVC','DETRESSE_RESPIRATOIRE','INFARCTUS','POLYTRAUMATISME','URGENCE_PEDIATRIQUE') NOT NULL,
  `ambulance_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `intervention`
--

INSERT INTO `intervention` (`id`, `agePatient`, `codeIntervention`, `dateCreation`, `latitudePatient`, `longitudePatient`, `sexe`, `statut`, `suspicion`, `ambulance_id`) VALUES
(1, 68, 'INT-20261202-6480', '2026-12-02 22:00:04.000000', 34.748, 10.725, 'M', 'ANNULEE', 'AVC', 1),
(2, 71, 'INT-20261203-4772', '2026-12-03 08:44:02.000000', 34.75, 10.72, 'F', 'ANNULEE', 'AVC', 2),
(3, 71, 'INT-20261203-738A', '2026-12-03 11:07:52.000000', 34.75, 10.72, 'F', 'ANNULEE', 'AVC', 2),
(4, 29, 'INT-20261203-3679', '2026-12-03 11:25:14.000000', 34.735, 10.73, 'F', 'ANNULEE', 'ACCOUCHEMENT', 3),
(5, 71, 'INT-20261203-B10C', '2026-12-03 11:57:26.000000', 34.75, 10.72, 'F', 'ANNULEE', 'AVC', 2),
(6, 71, 'INT-20261203-B19B', '2026-12-03 13:10:20.000000', 34.75, 10.72, 'F', 'PATIENT_ARRIVE', 'AVC', 2),
(7, 71, 'INT-20261203-5823', '2026-12-03 13:16:19.000000', 34.75, 10.72, 'F', 'ANNULEE', 'AVC', 2),
(8, 71, 'INT-20261203-77A5', '2026-12-03 13:18:50.000000', 34.75, 10.72, 'F', 'ANNULEE', 'AVC', 2),
(9, 67, 'INT-20261203-227F', '2026-12-03 14:14:55.000000', 34.75, 10.72, 'M', 'PATIENT_ARRIVE', 'AVC', 1),
(10, 58, 'INT-20261203-69AF', '2026-12-03 14:34:05.000000', 34.75, 10.72, 'M', 'ANNULEE', 'INFARCTUS', 1),
(11, 67, 'INT-20261203-DAAE', '2026-12-03 14:53:03.000000', 34.75, 10.72, 'M', 'PATIENT_ARRIVE', 'AVC', 1);

-- --------------------------------------------------------

--
-- Structure de la table `journal_audit`
--

CREATE TABLE `journal_audit` (
  `id` bigint(20) NOT NULL,
  `chemin` varchar(255) NOT NULL,
  `dateAction` datetime(6) NOT NULL,
  `dureeMs` bigint(20) NOT NULL,
  `identifiant` varchar(40) NOT NULL,
  `methode` varchar(10) NOT NULL,
  `role` varchar(15) DEFAULT NULL,
  `statutHttp` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `journal_audit`
--

INSERT INTO `journal_audit` (`id`, `chemin`, `dateAction`, `dureeMs`, `identifiant`, `methode`, `role`, `statutHttp`) VALUES
(1, '/auth/connexion', '2026-12-03 15:57:36.000000', 1820, 'anonyme', 'POST', NULL, 200),
(2, '/auth/connexion', '2026-12-03 16:10:43.000000', 1036, 'anonyme', 'POST', NULL, 200),
(3, '/auth/connexion', '2026-12-03 16:21:35.000000', 1545, 'anonyme', 'POST', NULL, 200);

-- --------------------------------------------------------

--
-- Structure de la table `mesure_trajet`
--

CREATE TABLE `mesure_trajet` (
  `id` bigint(20) NOT NULL,
  `codeHopital` varchar(20) NOT NULL,
  `codeIntervention` varchar(30) NOT NULL,
  `dateMesure` datetime(6) NOT NULL,
  `distanceKm` double NOT NULL,
  `dureeReelleMinutes` int(11) NOT NULL,
  `dureeTheoriqueMinutes` int(11) NOT NULL,
  `ratio` double NOT NULL,
  `trancheHoraire` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `mesure_trajet`
--

INSERT INTO `mesure_trajet` (`id`, `codeHopital`, `codeIntervention`, `dateMesure`, `distanceKm`, `dureeReelleMinutes`, `dureeTheoriqueMinutes`, `ratio`, `trancheHoraire`) VALUES
(1, 'CHU-HB', 'INT-20261203-B19B', '2026-12-03 13:12:59.000000', 3.2, 20, 8, 2.5, 'JOURNEE'),
(2, 'CHU-HB', 'INT-20261203-227F', '2026-12-03 14:30:56.000000', 3.2, 12, 8, 1.5, 'JOURNEE'),
(3, 'CHU-HB', 'INT-20261203-DAAE', '2026-12-03 14:59:37.000000', 3.2, 1, 8, 0.125, 'JOURNEE');

-- --------------------------------------------------------

--
-- Structure de la table `reservation_lit`
--

CREATE TABLE `reservation_lit` (
  `id` bigint(20) NOT NULL,
  `dateCreation` datetime(6) NOT NULL,
  `dateExpiration` datetime(6) DEFAULT NULL,
  `numeroLit` varchar(20) DEFAULT NULL,
  `numeroReservation` varchar(40) NOT NULL,
  `specialite` varchar(30) DEFAULT NULL,
  `statut` varchar(15) NOT NULL,
  `hopital_id` bigint(20) NOT NULL,
  `intervention_id` bigint(20) NOT NULL,
  `dateArrivee` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `reservation_lit`
--

INSERT INTO `reservation_lit` (`id`, `dateCreation`, `dateExpiration`, `numeroLit`, `numeroReservation`, `specialite`, `statut`, `hopital_id`, `intervention_id`, `dateArrivee`) VALUES
(1, '2026-12-03 12:04:49.000000', '2026-12-03 12:30:48.000000', 'NEUROLOG-02', 'RES-CHU-HB-9DB5A0', 'NEUROLOGIE', 'ANNULEE', 1, 5, NULL),
(2, '2026-12-03 13:12:03.000000', '2026-12-03 13:35:03.000000', 'NEUROLOG-01', 'RES-CHU-HB-2579D8', 'NEUROLOGIE', 'CONFIRMEE', 1, 6, '2026-12-03 13:12:59.000000'),
(3, '2026-12-03 13:20:12.000000', '2026-12-03 13:51:12.000000', 'NEUROLOG-13', 'RES-CHU-HB-0DDF9E', 'NEUROLOGIE', 'EXPIREE', 1, 8, NULL),
(4, '2026-12-03 14:30:10.000000', '2026-12-03 15:01:10.000000', 'NEUROLOG-10', 'RES-CHU-HB-827223', 'NEUROLOGIE', 'CONFIRMEE', 1, 9, '2026-12-03 14:30:56.000000'),
(5, '2026-12-03 14:58:22.000000', '2026-12-03 15:27:22.000000', 'NEUROLOG-06', 'RES-CHU-HB-0E27D0', 'NEUROLOGIE', 'CONFIRMEE', 1, 11, '2026-12-03 14:59:37.000000');

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

CREATE TABLE `utilisateur` (
  `id` bigint(20) NOT NULL,
  `actif` bit(1) NOT NULL,
  `codeHopital` varchar(20) DEFAULT NULL,
  `identifiant` varchar(40) NOT NULL,
  `motDePasseHache` varchar(200) NOT NULL,
  `nomComplet` varchar(100) NOT NULL,
  `role` enum('ADMIN','AMBULANCIER','HOPITAL','REGULATEUR') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `utilisateur`
--

INSERT INTO `utilisateur` (`id`, `actif`, `codeHopital`, `identifiant`, `motDePasseHache`, `nomComplet`, `role`) VALUES
(1, b'1', NULL, 'regulateur', '120000:71AGZrnrRKZapAjjnPTWNg==:XCVfL9/0EPtAoVE59OuxsdIIIOKn6Cry9dlneelNA60=', 'Dr Medecin regulateur', 'REGULATEUR'),
(2, b'1', NULL, 'ambulance', '120000:FN1e1KfSpyNjKJhyYYzsWg==:mWvE1q4M12m87o71bE6DvZWI+wUoOc6Lo22ajBDRG5U=', 'Equipe SAMU Sfax', 'AMBULANCIER'),
(3, b'1', 'CHU-HB', 'hb', '120000:EIOTn+6L5uQxMmU8eZxS2A==:5BMKjMTwODl1rPjaz6MWyDnWFCziWs8i2+/r/82q1IE=', 'Urgences CHU Habib Bourguiba', 'HOPITAL'),
(4, b'1', 'CHU-HC', 'hc', '120000:zDiUcgOKP+0FNEabw1ToFA==:ImcSKxlcA+3kmpcf4S3qdaoWIq4bbZwzzJpMeGZSkbc=', 'Urgences CHU Hedi Chaker', 'HOPITAL'),
(5, b'1', 'CLIN-SC', 'clinique', '120000:J4hFMkmYTBWMoeCwlLQvxQ==:OTB+ho7pgb2oF+4Wh0YYwIgmhUxftEFxepDt9kYIdNE=', 'Urgences Clinique Sfax Centre', 'HOPITAL'),
(6, b'1', NULL, 'admin', '120000:ohEMqSwHyYDSBg0o1ph5zg==:JqyyrIZHe8H2ypZYo91+Z5oVSocG+g8JkLLlQAYK9Oc=', 'Administrateur PULSAR', 'ADMIN');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `ambulance`
--
ALTER TABLE `ambulance`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKlncscxjjrh0e3qutgbpjaiqf7` (`immatriculation`);

--
-- Index pour la table `constantes_vitales`
--
ALTER TABLE `constantes_vitales`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK64pdw0t4mrxtcfgyle29ffa7k` (`intervention_id`);

--
-- Index pour la table `decision_orientation`
--
ALTER TABLE `decision_orientation`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKqcjouxg69g0ienyceigaeim3n` (`hopital_choisi_id`),
  ADD KEY `FKmhwiwg33gbsispowswsb2dphy` (`intervention_id`);

--
-- Index pour la table `hopital`
--
ALTER TABLE `hopital`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKr1kiyib3v8y1xfcqxewfowhxk` (`code`);

--
-- Index pour la table `intervention`
--
ALTER TABLE `intervention`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkwhscuajw48bjhx80c7vdo74h` (`codeIntervention`),
  ADD KEY `FKhogks1pmth1ubxa37pn3kv9di` (`ambulance_id`);

--
-- Index pour la table `journal_audit`
--
ALTER TABLE `journal_audit`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `mesure_trajet`
--
ALTER TABLE `mesure_trajet`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `reservation_lit`
--
ALTER TABLE `reservation_lit`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK7uix0htbg0ewcbwfq2islx3j2` (`numeroReservation`),
  ADD KEY `FKn4gmk5d8gfv4tjnu67su5yttw` (`hopital_id`),
  ADD KEY `FK7p95waioddj6o77cutljj24e3` (`intervention_id`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKo3vqges7u1b1bcp7k9fh5mp8o` (`identifiant`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `ambulance`
--
ALTER TABLE `ambulance`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `constantes_vitales`
--
ALTER TABLE `constantes_vitales`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT pour la table `decision_orientation`
--
ALTER TABLE `decision_orientation`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT pour la table `hopital`
--
ALTER TABLE `hopital`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `intervention`
--
ALTER TABLE `intervention`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT pour la table `journal_audit`
--
ALTER TABLE `journal_audit`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `mesure_trajet`
--
ALTER TABLE `mesure_trajet`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `reservation_lit`
--
ALTER TABLE `reservation_lit`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `constantes_vitales`
--
ALTER TABLE `constantes_vitales`
  ADD CONSTRAINT `FK64pdw0t4mrxtcfgyle29ffa7k` FOREIGN KEY (`intervention_id`) REFERENCES `intervention` (`id`);

--
-- Contraintes pour la table `decision_orientation`
--
ALTER TABLE `decision_orientation`
  ADD CONSTRAINT `FKmhwiwg33gbsispowswsb2dphy` FOREIGN KEY (`intervention_id`) REFERENCES `intervention` (`id`),
  ADD CONSTRAINT `FKqcjouxg69g0ienyceigaeim3n` FOREIGN KEY (`hopital_choisi_id`) REFERENCES `hopital` (`id`);

--
-- Contraintes pour la table `intervention`
--
ALTER TABLE `intervention`
  ADD CONSTRAINT `FKhogks1pmth1ubxa37pn3kv9di` FOREIGN KEY (`ambulance_id`) REFERENCES `ambulance` (`id`);

--
-- Contraintes pour la table `reservation_lit`
--
ALTER TABLE `reservation_lit`
  ADD CONSTRAINT `FK7p95waioddj6o77cutljj24e3` FOREIGN KEY (`intervention_id`) REFERENCES `intervention` (`id`),
  ADD CONSTRAINT `FKn4gmk5d8gfv4tjnu67su5yttw` FOREIGN KEY (`hopital_id`) REFERENCES `hopital` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
