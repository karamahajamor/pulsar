/* ==================== PULSAR : tableau de bord de régulation ==================== */
exigerConnexion(["REGULATEUR", "ADMIN"]);
const INTERVALLE_SECONDES = 15;
const COULEURS_ALERTE = { NORMAL: "#1f9d63", TENSION: "#d97a0f", SATURATION: "#e23d4b" };

// ---------- Carte de Sfax (Leaflet + OpenStreetMap) ----------
const carte = L.map("carte").setView([34.745, 10.745], 14);
L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: "&copy; contributeurs OpenStreetMap"
}).addTo(carte);

const coucheHopitaux = L.layerGroup().addTo(carte);
const coucheAmbulances = L.layerGroup().addTo(carte);

let secondesRestantes = INTERVALLE_SECONDES;

async function actualiser() {
    secondesRestantes = INTERVALLE_SECONDES;
    try {
        // Les trois appels REST partent en même temps
        const [reseau, ambulances, interventions] = await Promise.all([
            appelApi("/reseau/capacites"),
            appelApi("/ambulances"),
            appelApi("/regulation/interventions")
        ]);
        afficherIndicateurs(reseau, ambulances);
        afficherHopitaux(reseau.hopitaux);
        afficherAmbulances(ambulances);
        afficherInterventions(interventions);
    } catch (erreur) {
        notifier("Actualisation impossible : " + erreur.message, "erreur");
    }
}

// ---------- Indicateurs ----------
function afficherIndicateurs(reseau, ambulances) {
    document.getElementById("kpi-hopitaux").textContent =
        reseau.nombreUtilisables + " / " + reseau.nombreHopitaux;

    const lits = reseau.hopitaux
        .filter(h => h.utilisable)
        .reduce((total, h) => total + (h.totalLitsDisponibles || 0), 0);
    document.getElementById("kpi-lits").textContent = lits;

    const disponibles = ambulances.filter(a => a.statut === "DISPONIBLE").length;
    document.getElementById("kpi-ambulances").textContent = disponibles + " / " + ambulances.length;

    document.getElementById("kpi-maj").textContent = formatHeure(reseau.horodatage);
    document.getElementById("kpi-duree").textContent =
        "Réseau interrogé en " + reseau.dureeTotaleMs + " ms (au lieu de "
        + reseau.sommeDureesAppelsMs + " ms en séquentiel)";
}

// ---------- Hôpitaux : carte + liste ----------
function couleurHopital(hopital) {
    return hopital.utilisable ? (COULEURS_ALERTE[hopital.niveauAlerte] || "#6b7684") : "#6b7684";
}

function afficherHopitaux(hopitaux) {
    coucheHopitaux.clearLayers();
    hopitaux.forEach(hopital => {
        const marqueur = L.circleMarker([hopital.latitude, hopital.longitude], {
            radius: 14,
            color: "#ffffff",
            weight: 3,
            fillColor: couleurHopital(hopital),
            fillOpacity: 0.95
        });
        const contenu = hopital.utilisable
            ? "<strong>" + echapper(hopital.nom) + "</strong><br>"
            + echapper(hopital.totalLitsDisponibles) + " lits libres<br>"
            + "Urgences : " + echapper(hopital.attenteUrgencesMinutes) + " min d'attente"
            : "<strong>" + echapper(hopital.nom) + "</strong><br>" + echapper(hopital.statut);
        marqueur.bindPopup(contenu);
        marqueur.bindTooltip(echapper(hopital.code), {
            permanent: true, direction: "top", offset: [0, -14], className: "etiquette-hopital"
        });
        coucheHopitaux.addLayer(marqueur);
    });

    document.getElementById("liste-hopitaux").innerHTML = hopitaux.map(carteHopital).join("");
}

function carteHopital(hopital) {
    if (!hopital.utilisable) {
        return '<article class="carte hopital hors-ligne">'
            + '<div class="entete"><h3>' + echapper(hopital.nom) + '</h3>'
            + '<span class="pastille gris">' + echapper(hopital.statut) + '</span></div>'
            + '<p class="message">' + echapper(hopital.message) + '</p>'
            + '</article>';
    }

    const services = hopital.services.map(service => {
        const occupation = service.litsTotal
            ? Math.round((service.litsTotal - service.litsDisponibles) / service.litsTotal * 100)
            : 0;
        const reserves = service.litsReserves
            ? ' · <span class="reserve">' + echapper(service.litsReserves) + ' réservé(s)</span>'
            : "";
        return '<div class="service">'
            + '<div class="service-ligne"><span>' + echapper(libelle(service.specialite)) + '</span>'
            + '<span><strong>' + echapper(service.litsDisponibles) + '</strong> / '
            + echapper(service.litsTotal) + ' libres' + reserves + '</span></div>'
            + '<div class="jauge"><div class="jauge-remplie ' + classeOccupation(occupation)
            + '" style="width:' + occupation + '%"></div></div>'
            + '</div>';
    }).join("");

    const pannes = hopital.equipementsEnPanne.length
        ? '<p class="panne">En panne : '
        + hopital.equipementsEnPanne.map(e => echapper(libelle(e))).join(", ") + '</p>'
        : "";

    return '<article class="carte hopital">'
        + '<div class="entete"><h3>' + echapper(hopital.nom) + '</h3>'
        + '<span class="pastille ' + classeAlerte(hopital.niveauAlerte) + '">'
        + echapper(hopital.niveauAlerte) + '</span></div>'
        + '<div class="resume">'
        + '<span>' + echapper(hopital.totalLitsDisponibles) + ' lits libres</span>'
        + '<span>Urgences : ' + echapper(hopital.attenteUrgencesMinutes) + ' min</span>'
        + '<span>Réponse SOAP : ' + echapper(hopital.dureeAppelMs) + ' ms</span>'
        + '</div>'
        + services + pannes
        + '</article>';
}

// ---------- Ambulances ----------
function afficherAmbulances(ambulances) {
    coucheAmbulances.clearLayers();
    ambulances.forEach(ambulance => {
        const icone = L.divIcon({
            className: "icone-ambulance " + (ambulance.statut === "DISPONIBLE" ? "libre" : "occupee"),
            html: "🚑",
            iconSize: [26, 26]
        });
        L.marker([ambulance.latitude, ambulance.longitude], { icon: icone })
            .bindPopup("<strong>" + echapper(ambulance.immatriculation) + "</strong><br>"
                + echapper(libelle(ambulance.statut)))
            .addTo(coucheAmbulances);
    });
}
// ---------- Interventions en cours et actions du régulateur ----------
const ETATS_INTERVENTION = {
    CREEE: ["gris", "Créée"],
    ORIENTEE: ["orange", "À valider"],
    LIT_RESERVE: ["vert", "Lit réservé"]
};

function afficherInterventions(interventions) {
    const zone = document.getElementById("liste-interventions");
    if (!interventions.length) {
        zone.innerHTML = '<p class="liste-vide">Aucune intervention en cours.</p>';
        return;
    }
    zone.innerHTML = interventions.map(carteIntervention).join("");
}

function carteIntervention(i) {
    const [couleur, texte] = ETATS_INTERVENTION[i.statut] || ["gris", i.statut];
    const d = i.decision;
    const r = i.reservation;

    let recommandation = "";
    if (r) {
        recommandation = '<div class="recommandation lit">'
            + '<div class="hopital-recommande">' + echapper(r.hopital) + '</div>'
            + 'Lit <strong>' + echapper(r.numeroLit) + '</strong> (' + echapper(libelle(r.specialite)) + ')'
            + ' · réservé jusqu\'à ' + echapper(formatHeure(r.dateExpiration))
            + '</div>';
    } else if (d) {
        recommandation = '<div class="recommandation">'
            + '<div class="hopital-recommande">' + echapper(d.hopital || "Aucun établissement") + '</div>'
            + (d.specialite ? echapper(libelle(d.specialite)) + ' · ' : "")
            + (d.dureeTrajetMinutes !== null ? echapper(d.dureeTrajetMinutes) + ' min · ' : "")
            + (d.scoreHopital !== null ? 'score ' + echapper(d.scoreHopital) + '/100' : echapper(libelle(d.typeDecision)))
            + (d.validee ? ' · <strong>validée</strong>' : '')
            + '</div>'
            + '<details><summary>Justification du moteur</summary><p class="justification">'
            + echapper(d.justification) + '</p></details>';
    } else {
        recommandation = '<div class="recommandation">Pas encore d\'orientation calculée.</div>';
    }

    // Boutons selon l'état de l'intervention
    let actions = "";
    if (i.statut === "ORIENTEE" && d && d.hopital && !d.validee) {
        actions += bouton("valider-reserver", i, "Valider et réserver", "succes")
            + bouton("valider", i, "Valider", "secondaire");
    }
    if (i.statut === "ORIENTEE" && d && d.validee) {
        actions += bouton("reserver", i, "Réserver le lit", "succes");
    }
    if (i.statut === "CREEE" || i.statut === "ORIENTEE") {
        actions += bouton("reorienter", i, "Réorienter", "secondaire");
    }
    if (i.statut === "LIT_RESERVE") {
        actions += bouton("annuler-reservation", i, "Annuler la réservation", "secondaire");
    }
    actions += bouton("annuler", i, "Annuler l'intervention", "danger");

    const gravite = d
        ? '<span class="pastille ' + classeGravite(d.niveauGravite) + '">NEWS2 ' + echapper(d.scoreNews2)
        + ' · ' + echapper(d.niveauGravite) + '</span>'
        : "";

    return '<article class="carte intervention">'
        + '<div class="entete"><h3>' + echapper(libelle(i.suspicion)) + '</h3>'
        + '<span class="pastille ' + couleur + '">' + echapper(texte) + '</span></div>'
        + '<p class="patient"><strong>' + echapper(i.agePatient) + ' ans</strong> · ' + echapper(i.sexe || "")
        + ' · ' + echapper(i.ambulance) + ' · ' + echapper(i.codeIntervention) + '</p>'
        + gravite
        + recommandation
        + '<div class="actions">' + actions + '</div>'
        + '</article>';
}

function bouton(action, intervention, texte, style) {
    const decisionId = intervention.decision ? intervention.decision.id : "";
    return '<button class="bouton ' + style + '" data-action="' + action + '" data-id="' + intervention.id
        + '" data-decision="' + decisionId + '">' + echapper(texte) + '</button>';
}

// Un seul écouteur pour tous les boutons (même ceux redessinés à chaque actualisation)
document.getElementById("liste-interventions").addEventListener("click", async evenement => {
    const cible = evenement.target.closest("button[data-action]");
    if (!cible) {
        return;
    }
    const id = cible.dataset.id;
    const decisionId = cible.dataset.decision;
    cible.disabled = true;
    try {
        switch (cible.dataset.action) {
            case "valider":
                await appelApi("/decisions/" + decisionId + "/validation", { method: "PUT" });
                notifier("Décision validée", "succes");
                break;
            case "valider-reserver":
                await appelApi("/decisions/" + decisionId + "/validation", { method: "PUT" });
                const reservation = await appelApi("/interventions/" + id + "/reservation", { method: "POST" });
                notifier("Lit " + reservation.numeroLit + " réservé à " + reservation.hopital.nom, "succes");
                break;
            case "reserver":
                const resa = await appelApi("/interventions/" + id + "/reservation", { method: "POST" });
                notifier("Lit " + resa.numeroLit + " réservé à " + resa.hopital.nom, "succes");
                break;
            case "reorienter":
                const resultat = await appelApi("/interventions/" + id + "/orientation", { method: "POST" });
                notifier("Nouvelle orientation : " + (resultat.nomHopitalRecommande || "aucun établissement"), "succes");
                break;
            case "annuler-reservation":
                await appelApi("/interventions/" + id + "/reservation?motif="
                    + encodeURIComponent("Annulation par le regulateur"), { method: "DELETE" });
                notifier("Réservation annulée, lit libéré", "succes");
                break;
            case "annuler":
                if (!confirm("Annuler cette intervention ?")) {
                    cible.disabled = false;
                    return;
                }
                await appelApi("/interventions/" + id, { method: "DELETE" });
                notifier("Intervention annulée", "succes");
                break;
        }
        actualiser();
    } catch (erreur) {
        notifier(erreur.message, "erreur");
        cible.disabled = false;
    }
});
// ---------- Compte à rebours et démarrage ----------
setInterval(() => {
    secondesRestantes--;
    document.getElementById("prochaine").textContent = Math.max(0, secondesRestantes);
    if (secondesRestantes <= 0) {
        actualiser();
    }
}, 1000);

document.getElementById("bouton-actualiser").addEventListener("click", actualiser);
actualiser();