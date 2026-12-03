/* ==================== PULSAR : tableau de bord de régulation ==================== */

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

// ---------- Actualisation ----------
async function actualiser() {
    secondesRestantes = INTERVALLE_SECONDES;
    try {
        // Les deux appels REST partent en même temps
        const [reseau, ambulances] = await Promise.all([
            appelApi("/reseau/capacites"),
            appelApi("/ambulances")
        ]);
        afficherIndicateurs(reseau, ambulances);
        afficherHopitaux(reseau.hopitaux);
        afficherAmbulances(ambulances);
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