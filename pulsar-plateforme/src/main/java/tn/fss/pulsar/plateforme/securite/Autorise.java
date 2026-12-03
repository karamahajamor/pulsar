package tn.fss.pulsar.plateforme.securite;

import tn.fss.pulsar.plateforme.model.Role;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rôles autorisés à appeler une ressource REST.
 * Sur une classe : s'applique à toutes ses méthodes. Sur une méthode : remplace celle de la classe.
 * Sans cette annotation, la ressource est publique.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Autorise {
    Role[] value();
}