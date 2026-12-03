package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.fss.pulsar.plateforme.moteur.ApprentissageTrafic;

import java.util.List;
import java.util.Map;

/**
 * Ce que le moteur a appris des trajets réels.
 */
@Path("/apprentissage")
@Produces(MediaType.APPLICATION_JSON)
public class ApprentissageRest {

    @GET
    @Path("/trafic")
    public List<Map<String, Object>> trafic() {
        return ApprentissageTrafic.etat();
    }
}