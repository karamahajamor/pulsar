package tn.fss.pulsar.plateforme.rest;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import tn.fss.pulsar.plateforme.dao.JournalAuditDAO;
import tn.fss.pulsar.plateforme.model.JournalAudit;
import tn.fss.pulsar.plateforme.model.Role;
import tn.fss.pulsar.plateforme.securite.Autorise;

import java.util.List;

@Path("/audit")
@Produces(MediaType.APPLICATION_JSON)
@Autorise({Role.ADMIN, Role.REGULATEUR})
public class AuditRest {

    private final JournalAuditDAO dao = new JournalAuditDAO();

    @GET
    public List<JournalAudit> dernieres(@QueryParam("limite") @DefaultValue("50") int limite) {
        return dao.findDernieres(Math.max(1, Math.min(500, limite)));
    }
}