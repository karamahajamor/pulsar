/* ==================== PULSAR : écran d'accueil des urgences ==================== */
const session = exigerConnexion(["HOPITAL", "REGULATEUR", "ADMIN"]);
const CLE_HOPITAL = "pulsar.hopitalChoisi";
const INTERVALLE_MS = 10000;
let arrivees = [];

const $ = id => document.getElementById(id);

// ---------- Choix de l'établissement ----------
async function chargerHopitaux() {
    const hopitaux = await appelApi("/hopitaux");
    $("hopital").innerHTML = hopitaux
        .filter(h => h.actif)
        .map(h => '<option value="' + echapper(h.code) + '">' + echapper(h.nom) + '</option>')
        .join("");

    // Un compte hôpital ne voit que son établissement : la liste est verrouillée
    if (session.role === "HOPITAL") {
        $("hopital").value = session.codeHopital;
        $("hopital").disabled = true;
        return;
    }

    let memorise = null;
    try { memorise = localStorage.getItem(CLE_HOPITAL); } catch (e) { /* stockage indisponible */ }
    if (memorise && hopitaux.some(h => h.code === memorise)) {
        $("hopital").value = memorise;
    }
}

$("hopital").addEventListener("change", () => {
    try { localStorage.setItem(CLE_HOPITAL, $("hopital").value); } catch (e) { /* stockage indisponible */ }
    actualiser();
});

// ---------- Patients attendus ----------
async function actualiser() {
    const code = $("hopital").value;
    if (!code) {
        return;
    }
    try {
        const donnees = await appelApi("/regulation/hopitaux/" + encodeURIComponent(code) + "/arrivees");
        arrivees = donnees.arrivees;
        $("nombre-attendus").textContent = donnees.nombrePatientsAttendus + " patient(s) attendu(s)";
        afficher();
    } catch (erreur) {
        notifier("Actualisation impossible : " + erreur.message, "erreur");
    }
}

function afficher() {
    if (!arrivees.length) {
        $("liste-arrivees").innerHTML = '<div class="carte vide">Aucun patient en route vers cet établissement.</div>';
        return;
    }
    $("liste-arrivees").innerHTML = arrivees.map(carteArrivee).join("");
    mettreAJourComptes();
}

function carteArrivee(a, index) {
    const c = a.dernieresConstantes || {};
    const constantes = [
        ["Saturation", c.saturationO2 !== undefined ? c.saturationO2 + " %" : "—"],
        ["Tension", c.pressionSystolique !== undefined ? c.pressionSystolique + " mmHg" : "—"],
        ["Pouls", c.frequenceCardiaque !== undefined ? c.frequenceCardiaque + " /min" : "—"],
        ["Respiration", c.frequenceRespiratoire !== undefined ? c.frequenceRespiratoire + " /min" : "—"],
        ["Conscience", c.conscience ? libelle(c.conscience) : "—"],
        ["Glasgow", c.scoreGlasgow ? c.scoreGlasgow : "—"]
    ].map(([nom, valeur]) => '<div><span>' + nom + '</span>' + echapper(valeur) + '</div>').join("");

    return '<article class="carte arrivee">'
        + '<div class="compte-a-rebours" id="compte-' + index + '">'
        + '<div class="temps">--:--</div><div class="libelle">avant l\'arrivée</div></div>'
        + '<div>'
        + '<div class="entete-decision">'
        + '<h2 style="margin:0">' + echapper(libelle(a.suspicion)) + ' · ' + echapper(a.agePatient) + ' ans '
        + echapper(a.sexe || "") + '</h2>'
        + '<span class="pastille ' + classeGravite(a.niveauGravite) + '">NEWS2 ' + echapper(a.scoreNews2)
        + ' · ' + echapper(a.niveauGravite) + '</span>'
        + '</div>'
        + '<p class="aide">Lit <strong>' + echapper(a.numeroLit) + '</strong> (' + echapper(libelle(a.specialite))
        + ') · ' + echapper(a.ambulance) + ' · arrivée prévue à ' + echapper(formatHeure(a.arriveePrevue))
        + ' · réservation ' + echapper(a.numeroReservation) + ' valable jusqu\'à '
        + echapper(formatHeure(a.dateExpiration)) + '</p>'
        + '<div class="constantes-mini">' + constantes + '</div>'
        + '</div>'
        + '</article>';
}

// ---------- Comptes à rebours (chaque seconde) ----------
function mettreAJourComptes() {
    arrivees.forEach((a, index) => {
        const zone = document.getElementById("compte-" + index);
        if (!zone) {
            return;
        }
        const restant = Math.round((new Date(a.arriveePrevue) - new Date()) / 1000);
        const temps = zone.querySelector(".temps");
        const libelleZone = zone.querySelector(".libelle");
        if (restant > 0) {
            const minutes = String(Math.floor(restant / 60)).padStart(2, "0");
            const secondes = String(restant % 60).padStart(2, "0");
            temps.textContent = minutes + ":" + secondes;
            libelleZone.textContent = "avant l'arrivée";
            zone.classList.toggle("imminent", restant <= 120);
        } else {
            temps.textContent = "Imminent";
            libelleZone.textContent = "l'ambulance devrait arriver";
            zone.classList.add("imminent");
        }
    });
}

// ---------- Démarrage ----------
(async () => {
    try {
        await chargerHopitaux();
        actualiser();
        setInterval(actualiser, INTERVALLE_MS);
        setInterval(mettreAJourComptes, 1000);
    } catch (erreur) {
        notifier("Chargement impossible : " + erreur.message, "erreur");
    }
})();