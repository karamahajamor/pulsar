package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.fss.pulsar.plateforme.model.Role;                    // <-- SECURITE
import tn.fss.pulsar.plateforme.moteur.ApprentissageTrafic;
import tn.fss.pulsar.plateforme.securite.Autorise;             // <-- SECURITE

import java.util.List;
import java.util.Map;

/**
 * Ce que le moteur a appris des trajets réels.
 */
@Path("/apprentissage")
@Produces(MediaType.APPLICATION_JSON)
@Autorise({Role.REGULATEUR, Role.ADMIN})                       // <-- SECURITE
public class ApprentissageRest {

    @GET
    @Path("/trafic")
    public List<Map<String, Object>> trafic() {
        return ApprentissageTrafic.etat();
    }
}