package tn.fss.pulsar.hopital.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.pulsar.commun.modele.Specialite;

/**
 * Contrat SOAP commun à tous les établissements du réseau PULSAR.
 */
@WebService(name = "ServiceCapaciteHopital", targetNamespace = "http://pulsar.fss.tn/hopital")
public interface ServiceCapaciteHopital {

    @WebMethod(operationName = "getBulletinCapacite")
    @WebResult(name = "bulletinXml")
    String getBulletinCapacite();

    @WebMethod(operationName = "preReserverLit")
    @WebResult(name = "resultat")
    ResultatReservation preReserverLit(
            @WebParam(name = "codeIntervention") String codeIntervention,
            @WebParam(name = "specialite") Specialite specialite,
            @WebParam(name = "gravite") int gravite,
            @WebParam(name = "delaiArriveeMinutes") int delaiArriveeMinutes)
            throws DemandeInvalideException;

    @WebMethod(operationName = "confirmerArrivee")
    @WebResult(name = "resultat")
    ResultatReservation confirmerArrivee(
            @WebParam(name = "numeroReservation") String numeroReservation)
            throws DemandeInvalideException;

    @WebMethod(operationName = "annulerReservation")
    @WebResult(name = "resultat")
    ResultatReservation annulerReservation(
            @WebParam(name = "numeroReservation") String numeroReservation,
            @WebParam(name = "motif") String motif)
            throws DemandeInvalideException;

    @WebMethod(operationName = "consulterReservation")
    @WebResult(name = "resultat")
    ResultatReservation consulterReservation(
            @WebParam(name = "numeroReservation") String numeroReservation)
            throws DemandeInvalideException;
}