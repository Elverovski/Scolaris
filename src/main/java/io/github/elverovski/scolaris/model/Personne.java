package io.github.elverovski.scolaris.model;

/**
 * Personne inscrite dans l'établissement (professeur ou étudiant).
 */
public sealed interface Personne permits Professeur, Etudiant {

    String identifiant();

    String nom();

    String prenom();

    /** Nom d'affichage « Prénom Nom ». */
    default String nomComplet() {
        return prenom() + " " + nom();
    }
}
