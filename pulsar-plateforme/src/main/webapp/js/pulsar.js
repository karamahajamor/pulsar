/* ==================== PULSAR : outils communs à toutes les pages ==================== */

/** Adresse de l'API REST, relative à la page (/pulsar/api) */
const API = "api";

/**
 * Appelle l'API REST et renvoie le JSON.
 * En cas d'erreur HTTP, lève une erreur portant le message renvoyé par le serveur.
 */
async function appelApi(chemin, options = {}) {
    const entetes = { "Accept": "application/json" };
    if (options.body) {
        entetes["Content-Type"] = "application/json";
    }
    const reponse = await fetch(API + chemin, { ...options, headers: entetes });
    const texte = await reponse.text();
    let donnees = null;
    try {
        donnees = texte ? JSON.parse(texte) : null;
    } catch (e) {
        donnees = null;
    }
    if (!reponse.ok) {
        const message = donnees && donnees.message ? donnees.message : "Erreur " + reponse.status;
        throw new Error(message);
    }
    return donnees;
}

/**
 * Sécurité : neutralise les caractères spéciaux HTML avant tout affichage
 * d'un texte venant du serveur (protection contre l'injection de code, XSS).
 */
function echapper(texte) {
    if (texte === null || texte === undefined) {
        return "";
    }
    return String(texte)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

/** Affiche une notification temporaire en bas à droite. */
function notifier(message, type = "info") {
    let zone = document.getElementById("notifications");
    if (!zone) {
        zone = document.createElement("div");
        zone.id = "notifications";
        document.body.appendChild(zone);
    }
    const notification = document.createElement("div");
    notification.className = "notification " + type;
    notification.textContent = message;
    zone.appendChild(notification);
    setTimeout(() => notification.remove(), 5000);
}

/** Transforme un code technique en libellé lisible : SALLE_CATHETERISME -> Salle catheterisme */
function libelle(code) {
    if (!code) {
        return "";
    }
    const texte = String(code).toLowerCase().replace(/_/g, " ");
    return texte.charAt(0).toUpperCase() + texte.slice(1);
}

/** Couleur associée au niveau d'alerte d'un hôpital. */
function classeAlerte(niveau) {
    switch (niveau) {
        case "NORMAL": return "vert";
        case "TENSION": return "orange";
        case "SATURATION": return "rouge";
        default: return "gris";
    }
}

/** Couleur d'une jauge selon le taux d'occupation (en %). */
function classeOccupation(pourcentage) {
    if (pourcentage >= 90) return "rouge";
    if (pourcentage >= 75) return "orange";
    return "vert";
}

/** Couleur associée au niveau de gravité NEWS2. */
function classeGravite(niveau) {
    switch (niveau) {
        case "FAIBLE": return "vert";
        case "MODERE": return "orange";
        case "ELEVE": return "rouge";
        case "CRITIQUE": return "rouge";
        default: return "gris";
    }
}

/** Heure lisible à partir d'une date ISO : 2026-12-03T14:25:10 -> 14:25:10 */
function formatHeure(dateIso) {
    if (!dateIso) {
        return "";
    }
    const date = new Date(dateIso);
    return isNaN(date) ? dateIso : date.toLocaleTimeString("fr-FR");
}