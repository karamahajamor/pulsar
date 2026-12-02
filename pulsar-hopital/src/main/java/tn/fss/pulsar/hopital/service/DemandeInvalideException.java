package tn.fss.pulsar.hopital.service;

/**
 * Levée quand une demande SOAP est mal formée.
 * JAX-WS la transforme automatiquement en SOAP Fault.
 */
public class DemandeInvalideException extends Exception {

    public DemandeInvalideException(String message) {
        super(message);
    }
}