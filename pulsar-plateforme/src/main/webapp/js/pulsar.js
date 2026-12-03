/* ==================== PULSAR : outils communs à toutes les pages ==================== */

/** Adresse de l'API REST, relative à la page (/pulsar/api) */
const API = "api";

/** Clé de la session dans le sessionStorage (propre à chaque onglet) */
const CLE_SESSION = "pulsar.session";

// ==================== Session de l'utilisateur ====================

function lireSession() {
    try {
        const texte = sessionStorage.getItem(CLE_SESSION);
        return texte ? JSON.parse(texte) : null;
    } catch (e) {
        return null;
    }
}

function enregistrerSession(session) {
    try { sessionStorage.setItem(CLE_SESSION, JSON.stringify(session)); } catch (e) { /* stockage indisponible */ }
}

function effacerSession() {
    try { sessionStorage.removeItem(CLE_SESSION); } catch (e) { /* stockage indisponible */ }
}

/** Page d'accueil naturelle de chaque rôle. */
function pageAccueilRole(role) {
    switch (role) {
        case "AMBULANCIER": return "ambulance.html";
        case "HOPITAL": return "hopital.html";
        default: return "regulateur.html";
    }
}

function libelleRole(role) {
    const libelles = { REGULATEUR: "Régulateur", AMBULANCIER: "Ambulancier", HOPITAL: "Hôpital", ADMIN: "Administrateur" };
    return libelles[role] || role;
}

/** Renvoie vers la page de connexion, en mémorisant la page actuelle pour y revenir ensuite. */
function allerALaConnexion() {
    const page = window.location.pathname.split("/").pop() || "index.html";
    window.location.replace("connexion.html?retour=" + encodeURIComponent(page));
}

/**
 * À appeler en tout début de script de chaque écran protégé.
 * Arrête le script si l'utilisateur n'est pas connecté ou n'a pas le bon rôle.
 */
function exigerConnexion(rolesAutorises) {
    const session = lireSession();
    if (!session) {
        allerALaConnexion();
        throw new Error("Connexion requise");
    }
    if (rolesAutorises && !rolesAutorises.includes(session.role)) {
        alert("Votre rôle (" + libelleRole(session.role) + ") ne donne pas accès à cette page.");
        window.location.replace(pageAccueilRole(session.role));
        throw new Error("Rôle non autorisé");
    }
    afficherUtilisateur(session);
    return session;
}

/** Ajoute le nom de l'utilisateur, son rôle et le bouton Déconnexion dans le bandeau. */
function afficherUtilisateur(session) {
    const nav = document.querySelector(".bandeau nav");
    if (!nav || document.getElementById("zone-utilisateur")) {
        return;
    }
    const zone = document.createElement("span");
    zone.id = "zone-utilisateur";
    zone.className = "utilisateur";
    zone.innerHTML = '<span>' + echapper(session.nomComplet) + '</span>'
        + '<span class="pastille bleu">' + echapper(libelleRole(session.role)) + '</span>'
        + '<button type="button" class="deconnexion" id="bouton-deconnexion">Déconnexion</button>';
    nav.appendChild(zone);
    document.getElementById("bouton-deconnexion").addEventListener("click", seDeconnecter);
}

async function seDeconnecter() {
    try {
        await appelApi("/auth/deconnexion", { method: "POST" });
    } catch (e) {
        /* la session était peut-être déjà expirée */
    }
    effacerSession();
    window.location.replace("connexion.html");
}

// ==================== Appels à l'API ====================

/**
 * Appelle l'API REST avec le jeton de la session et renvoie le JSON.
 * 401 : session expirée -> retour à la page de connexion.
 * Autres erreurs : levées avec le message renvoyé par le serveur.
 */
async function appelApi(chemin, options = {}) {
    const entetes = { "Accept": "application/json" };
    if (options.body) {
        entetes["Content-Type"] = "application/json";
    }
    const session = lireSession();
    if (session && session.jeton) {
        entetes["Authorization"] = "Bearer " + session.jeton;
    }

    const reponse = await fetch(API + chemin, { ...options, headers: entetes });
    const texte = await reponse.text();
    let donnees = null;
    try {
        donnees = texte ? JSON.parse(texte) : null;
    } catch (e) {
        donnees = null;
    }

    if (reponse.status === 401 && !chemin.startsWith("/auth/connexion")) {
        effacerSession();
        allerALaConnexion();
        throw new Error("Session expirée : reconnexion nécessaire.");
    }
    if (!reponse.ok) {
        const message = donnees && donnees.message ? donnees.message : "Erreur " + reponse.status;
        throw new Error(message);
    }
    return donnees;
}

// ==================== Outils d'affichage ====================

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