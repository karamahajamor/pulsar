package tn.fss.pulsar.plateforme.dao;

import tn.fss.pulsar.plateforme.model.Utilisateur;

public class UtilisateurDAO extends GenericDAO<Utilisateur> {

    public UtilisateurDAO() {
        super(Utilisateur.class);
    }

    public Utilisateur findByIdentifiant(String identifiant) {
        return executerEnLecture(em -> em.createQuery(
                        "SELECT u FROM Utilisateur u WHERE u.identifiant = :identifiant", Utilisateur.class)
                .setParameter("identifiant", identifiant)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }
}