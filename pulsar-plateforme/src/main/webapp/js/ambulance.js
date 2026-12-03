/* ==================== PULSAR : écran ambulance ==================== */
const session = exigerConnexion(["AMBULANCIER", "REGULATEUR", "ADMIN"]);
const SUSPICIONS = [
    { code: "AVC", libelle: "AVC", icone: "🧠" },
    { code: "INFARCTUS", libelle: "Infarctus", icone: "❤️" },
    { code: "POLYTRAUMATISME", libelle: "Polytraumatisme", icone: "🩹" },
    { code: "DETRESSE_RESPIRATOIRE", libelle: "Détresse respiratoire", icone: "🫁" },
    { code: "ACCOUCHEMENT", libelle: "Accouchement", icone: "🤰" },
    { code: "URGENCE_PEDIATRIQUE", libelle: "Urgence pédiatrique", icone: "🧒" },
    { code: "AUTRE", libelle: "Autre", icone: "➕" }
];

/** Scénarios de démonstration : remplissent le formulaire en un clic */
const SCENARIOS = {
    avc:          { suspicion: "AVC", age: 67, sexe: "M", fr: 22, spo2: 94, o2: false, pas: 175, fc: 98, conscience: "CONFUSION", temperature: 37.2, glasgow: "" },
    infarctus:    { suspicion: "INFARCTUS", age: 58, sexe: "M", fr: 20, spo2: 95, o2: false, pas: 140, fc: 112, conscience: "ALERTE", temperature: 36.8, glasgow: "" },
    accouchement: { suspicion: "ACCOUCHEMENT", age: 29, sexe: "F", fr: 18, spo2: 98, o2: false, pas: 120, fc: 88, conscience: "ALERTE", temperature: 37.0, glasgow: "" },
    enfant:       { suspicion: "URGENCE_PEDIATRIQUE", age: 6, sexe: "M", fr: 24, spo2: 96, o2: false, pas: 105, fc: 125, conscience: "ALERTE", temperature: 39.4, glasgow: "" },
    trauma:       { suspicion: "POLYTRAUMATISME", age: 34, sexe: "M", fr: 28, spo2: 90, o2: true, pas: 85, fc: 135, conscience: "REPONSE_DOULEUR", temperature: 35.5, glasgow: 7 }
};

const CLE_MEMOIRE = "pulsar.interventionCourante";
const INTERVALLE_SUIVI_MS = 8000;

let suspicionChoisie = "AVC";
let interventionId = null;
let minuteurSuivi = null;
let derniereSignature = null;

const $ = id => document.getElementById(id);

// ==================== Tuiles de suspicion ====================
function afficherTuiles() {
    $("tuiles-suspicion").innerHTML = SUSPICIONS.map(s =>
        '<button type="button" class="tuile' + (s.code === suspicionChoisie ? ' choisie' : '')
        + '" data-code="' + s.code + '"><span class="icone">' + s.icone + '</span>'
        + echapper(s.libelle) + '</button>').join("");
    document.querySelectorAll(".tuile").forEach(tuile =>
        tuile.addEventListener("click", () => {
            suspicionChoisie = tuile.dataset.code;
            afficherTuiles();
        }));
}

// ==================== Carte : position du patient ====================
const cartePatient = L.map("carte-patient").setView([34.745, 10.745], 13);
L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: "&copy; contributeurs OpenStreetMap"
}).addTo(cartePatient);

const marqueurPatient = L.marker([34.75, 10.72], { draggable: true })
    .addTo(cartePatient)
    .bindTooltip("Patient");

function placerPatient(latitude, longitude) {
    marqueurPatient.setLatLng([latitude, longitude]);
    $("latitude").value = latitude.toFixed(4);
    $("longitude").value = longitude.toFixed(4);
}

cartePatient.on("click", e => placerPatient(e.latlng.lat, e.latlng.lng));
marqueurPatient.on("dragend", () => {
    const position = marqueurPatient.getLatLng();
    placerPatient(position.lat, position.lng);
});
["latitude", "longitude"].forEach(id =>
    $(id).addEventListener("change", () =>
        marqueurPatient.setLatLng([Number($("latitude").value), Number($("longitude").value)])));

// ==================== Ambulances disponibles ====================
async function chargerAmbulances() {
    try {
        const ambulances = await appelApi("/ambulances");
        $("ambulance").innerHTML = ambulances.map(a =>
            '<option value="' + echapper(a.immatriculation) + '"'
            + (a.statut !== "DISPONIBLE" ? " disabled" : "") + '>'
            + echapper(a.immatriculation) + ' (' + echapper(libelle(a.statut)) + ')</option>').join("");
        const libre = ambulances.find(a => a.statut === "DISPONIBLE");
        if (libre) {
            $("ambulance").value = libre.immatriculation;
        }
    } catch (erreur) {
        notifier("Liste des ambulances indisponible : " + erreur.message, "erreur");
    }
}

// ==================== Scénarios de démonstration ====================
function appliquerScenario(nom) {
    const s = SCENARIOS[nom];
    suspicionChoisie = s.suspicion;
    afficherTuiles();
    $("age").value = s.age;
    document.querySelector('input[name="sexe"][value="' + s.sexe + '"]').checked = true;
    $("fr").value = s.fr;
    $("spo2").value = s.spo2;
    $("o2").checked = s.o2;
    $("pas").value = s.pas;
    $("fc").value = s.fc;
    $("conscience").value = s.conscience;
    $("temperature").value = s.temperature;
    $("glasgow").value = s.glasgow;
    notifier("Scénario « " + nom + " » chargé");
}
document.querySelectorAll("[data-scenario]").forEach(bouton =>
    bouton.addEventListener("click", () => appliquerScenario(bouton.dataset.scenario)));

function lireConstantes() {
    const glasgow = $("glasgow").value;
    return {
        frequenceRespiratoire: Number($("fr").value),
        saturationO2: Number($("spo2").value),
        oxygeneSupplementaire: $("o2").checked,
        pressionSystolique: Number($("pas").value),
        frequenceCardiaque: Number($("fc").value),
        conscience: $("conscience").value,
        temperature: Number($("temperature").value),
        scoreGlasgow: glasgow === "" ? null : Number(glasgow)
    };
}

// ==================== Demande d'orientation ====================
$("formulaire").addEventListener("submit", async evenement => {
    evenement.preventDefault();
    const bouton = $("bouton-orienter");
    bouton.disabled = true;
    bouton.textContent = "Interrogation du réseau en cours…";
    try {
        const demande = {
            immatriculationAmbulance: $("ambulance").value,
            suspicion: suspicionChoisie,
            agePatient: Number($("age").value),
            sexe: document.querySelector('input[name="sexe"]:checked').value,
            latitudePatient: Number($("latitude").value),
            longitudePatient: Number($("longitude").value),
            constantes: lireConstantes()
        };
        // 1) Creation de l'intervention (REST)
        const intervention = await appelApi("/interventions", { method: "POST", body: JSON.stringify(demande) });
        interventionId = intervention.id;
        memoriser(interventionId);

        // 2) Orientation : la plateforme interroge les hopitaux (SOAP) puis lance le moteur
        const resultat = await appelApi("/interventions/" + interventionId + "/orientation", { method: "POST" });
        afficherDecision(resultat);
        notifier("Orientation calculée : " + (resultat.nomHopitalRecommande || "aucun établissement"), "succes");

        demarrerSuivi();
        chargerAmbulances();
    } catch (erreur) {
        notifier(erreur.message, "erreur");
    } finally {
        bouton.disabled = false;
        bouton.textContent = "Demander l'orientation";
    }
});

// ==================== Affichage de la décision ====================
function afficherDecision(r) {
    const classeType = r.typeDecision === "ORIENTATION" ? ""
        : (r.typeDecision === "STABILISATION" ? " stabilisation" : " aucune");
    const titres = {
        ORIENTATION: "Direction recommandée",
        STABILISATION: "Stabilisation recommandée (transfert ensuite)",
        AUCUNE_SOLUTION: "Aucun établissement disponible"
    };

    const classement = (r.classement || []).map(c => c.eligible
        ? '<li><span>' + echapper(c.nom) + ' · ' + echapper(libelle(c.specialiteRetenue)) + '</span>'
        + '<span><strong>' + echapper(c.scoreTotal) + '</strong>/100 · ' + echapper(c.dureeTrajetMinutes) + ' min</span></li>'
        : '<li class="ecarte"><span>' + echapper(c.nom) + '</span><span>' + echapper(c.raisonExclusion) + '</span></li>'
    ).join("");

    const details = (r.detailsGravite || []).map(d => '<li>' + echapper(d) + '</li>').join("");

    let chiffres = "";
    if (r.specialiteRecommandee) {
        chiffres += '<span>Service : <strong>' + echapper(libelle(r.specialiteRecommandee)) + '</strong></span>';
    }
    if (r.dureeTrajetMinutes !== null && r.dureeTrajetMinutes !== undefined) {
        chiffres += '<span>Arrivée estimée : <strong>' + echapper(r.dureeTrajetMinutes) + ' min</strong></span>';
    }
    if (r.scoreHopital !== null && r.scoreHopital !== undefined) {
        chiffres += '<span>Score : <strong>' + echapper(r.scoreHopital) + '/100</strong></span>';
    }

    $("zone-decision").innerHTML =
        '<article class="carte decision' + classeType + '">'
        + '<div class="entete-decision">'
        + '<span class="pastille ' + classeGravite(r.niveauGravite) + '">NEWS2 ' + echapper(r.scoreNews2)
        + ' · ' + echapper(r.niveauGravite) + '</span>'
        + '<span class="pastille gris">' + echapper(r.codeIntervention) + '</span>'
        + '</div>'
        + '<p class="aide">' + echapper(titres[r.typeDecision] || r.typeDecision) + '</p>'
        + '<p class="destination">' + echapper(r.nomHopitalRecommande || "—") + '</p>'
        + '<div class="chiffres">' + chiffres + '</div>'
        + '<p class="justification">' + echapper(r.justification) + '</p>'
        + '<h3 style="margin-top:16px">Établissements évalués</h3>'
        + '<ul class="classement">' + classement + '</ul>'
        + (details ? '<details><summary>Détail du score NEWS2</summary><ul>' + details + '</ul></details>' : "")
        + '</article>';
}

/** Reconstruit l'affichage à partir d'une décision enregistrée (après rechargement de la page). */
function depuisDecision(decision, intervention) {
    let classement = [];
    try {
        classement = JSON.parse(decision.classement || "[]");
    } catch (e) {
        classement = [];
    }
    return {
        typeDecision: decision.typeDecision || (decision.hopitalChoisi ? "ORIENTATION" : "AUCUNE_SOLUTION"),
        codeIntervention: intervention.codeIntervention,
        scoreNews2: decision.scoreNews2,
        niveauGravite: decision.niveauGravite,
        nomHopitalRecommande: decision.hopitalChoisi ? decision.hopitalChoisi.nom : null,
        specialiteRecommandee: decision.specialiteRecommandee,
        dureeTrajetMinutes: decision.dureeTrajetMinutes,
        scoreHopital: decision.scoreHopital,
        justification: decision.justification,
        classement: classement,
        detailsGravite: []
    };
}

// ==================== Suivi de l'intervention ====================
function demarrerSuivi() {
    arreterSuivi();
    derniereSignature = null;
    actualiserSuivi();
    minuteurSuivi = setInterval(actualiserSuivi, INTERVALLE_SUIVI_MS);
}

function arreterSuivi() {
    if (minuteurSuivi) {
        clearInterval(minuteurSuivi);
        minuteurSuivi = null;
    }
}

async function actualiserSuivi() {
    if (!interventionId) {
        return;
    }
    try {
        const [intervention, reservations] = await Promise.all([
            appelApi("/interventions/" + interventionId),
            appelApi("/interventions/" + interventionId + "/reservations")
        ]);
        afficherSuivi(intervention, reservations);
        if (intervention.statut === "PATIENT_ARRIVE" || intervention.statut === "ANNULEE") {
            arreterSuivi();
        }
    } catch (erreur) {
        notifier("Suivi indisponible : " + erreur.message, "erreur");
    }
}

function afficherSuivi(intervention, reservations) {
    const reservation = reservations.length ? reservations[0] : null;
    const statut = intervention.statut;

    // On ne redessine que si quelque chose a change (pour ne pas effacer une saisie en cours)
    const signature = statut + "|" + (reservation ? reservation.numeroReservation + reservation.statut : "");
    if (signature === derniereSignature) {
        return;
    }
    derniereSignature = signature;

    const etats = {
        CREEE: ["gris", "Intervention créée"],
        ORIENTEE: ["orange", "En attente de validation et de réservation par le régulateur"],
        LIT_RESERVE: ["vert", "Lit réservé : rejoindre l'établissement"],
        PATIENT_ARRIVE: ["bleu", "Patient arrivé et pris en charge"],
        ANNULEE: ["gris", "Intervention annulée"]
    };
    const [couleur, texte] = etats[statut] || ["gris", statut];

    let detail = "";
    if (reservation && statut === "LIT_RESERVE") {
        detail = '<p class="justification"><strong>' + echapper(reservation.hopital.nom) + '</strong> · lit <strong>'
            + echapper(reservation.numeroLit) + '</strong> (' + echapper(libelle(reservation.specialite)) + ')<br>'
            + 'Réservation ' + echapper(reservation.numeroReservation) + ', valable jusqu\'à '
            + echapper(formatHeure(reservation.dateExpiration)) + '</p>';
    }

    const enCours = statut === "CREEE" || statut === "ORIENTEE" || statut === "LIT_RESERVE";
    let actions = "";
    if (statut === "LIT_RESERVE") {
        actions += '<label>Durée réelle (min)<input type="number" id="duree-reelle" min="1" max="240" placeholder="auto"></label>'
            + '<button class="bouton succes" id="bouton-arrivee">Patient arrivé</button>';
    }
    if (statut === "CREEE" || statut === "ORIENTEE") {
        actions += '<button class="bouton secondaire" id="bouton-mesures">Nouvelles constantes et réorientation</button>';
    }
    actions += enCours
        ? '<button class="bouton danger" id="bouton-annuler">Annuler l\'intervention</button>'
        : '<button class="bouton" id="bouton-nouvelle">Nouvelle intervention</button>';

    $("zone-suivi").innerHTML =
        '<article class="carte">'
        + '<h2>Suivi de l\'intervention</h2>'
        + '<span class="pastille ' + couleur + '">' + echapper(texte) + '</span>'
        + detail
        + '<div class="actions">' + actions + '</div>'
        + '</article>';
    lierActions();
}

function lier(id, action) {
    const bouton = $(id);
    if (bouton) {
        bouton.addEventListener("click", action);
    }
}

function lierActions() {
    lier("bouton-arrivee", async () => {
        const duree = $("duree-reelle").value;
        try {
            await appelApi("/interventions/" + interventionId + "/arrivee"
                + (duree ? "?dureeReelleMinutes=" + encodeURIComponent(duree) : ""), { method: "POST" });
            notifier("Arrivée confirmée auprès de l'hôpital", "succes");
            derniereSignature = null;
            actualiserSuivi();
            chargerAmbulances();
        } catch (erreur) {
            notifier(erreur.message, "erreur");
        }
    });

    lier("bouton-mesures", async () => {
        try {
            await appelApi("/interventions/" + interventionId + "/constantes",
                { method: "POST", body: JSON.stringify(lireConstantes()) });
            const resultat = await appelApi("/interventions/" + interventionId + "/orientation", { method: "POST" });
            afficherDecision(resultat);
            notifier("Nouvelles constantes prises en compte, orientation recalculée", "succes");
        } catch (erreur) {
            notifier(erreur.message, "erreur");
        }
    });

    lier("bouton-annuler", async () => {
        if (!confirm("Annuler cette intervention ?")) {
            return;
        }
        try {
            await appelApi("/interventions/" + interventionId, { method: "DELETE" });
            notifier("Intervention annulée", "succes");
            derniereSignature = null;
            actualiserSuivi();
            chargerAmbulances();
        } catch (erreur) {
            notifier(erreur.message, "erreur");
        }
    });

    lier("bouton-nouvelle", () => {
        oublier();
        interventionId = null;
        $("zone-suivi").innerHTML = "";
        $("zone-decision").innerHTML = '<div class="carte vide">Nouvelle intervention : remplissez le formulaire.</div>';
        chargerAmbulances();
    });
}

// ==================== Mémoire de l'intervention en cours ====================
function memoriser(id) {
    try { localStorage.setItem(CLE_MEMOIRE, String(id)); } catch (e) { /* stockage indisponible */ }
}

function oublier() {
    try { localStorage.removeItem(CLE_MEMOIRE); } catch (e) { /* stockage indisponible */ }
}

function lireMemoire() {
    try { return localStorage.getItem(CLE_MEMOIRE); } catch (e) { return null; }
}

async function restaurer() {
    const id = lireMemoire();
    if (!id) {
        return;
    }
    try {
        const intervention = await appelApi("/interventions/" + id);
        interventionId = intervention.id;
        try {
            const decision = await appelApi("/interventions/" + id + "/orientation");
            afficherDecision(depuisDecision(decision, intervention));
        } catch (e) {
            /* pas encore d'orientation */
        }
        demarrerSuivi();
    } catch (e) {
        oublier();
    }
}

// ==================== Démarrage ====================
afficherTuiles();
chargerAmbulances();
restaurer();