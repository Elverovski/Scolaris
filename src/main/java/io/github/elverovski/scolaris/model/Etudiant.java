package io.github.elverovski.scolaris.model;

/**
 * Étudiant de l'établissement.
 *
 * @param coteR cote de rendement au collégial (entre 0 et 50)
 */
public record Etudiant(String identifiant, String nom, String prenom, double coteR) implements Personne {

    public static final double COTE_R_MIN = 0;
    public static final double COTE_R_MAX = 50;
}
