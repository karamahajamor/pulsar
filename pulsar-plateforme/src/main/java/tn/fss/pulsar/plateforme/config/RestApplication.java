package tn.fss.pulsar.plateforme.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Point d'entrée de l'API REST : toutes les ressources sont accessibles sous /api.
 * Jersey découvre automatiquement les classes annotées avec @Path.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}