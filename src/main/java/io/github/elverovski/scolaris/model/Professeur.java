package io.github.elverovski.scolaris.model;

/**
 * Professeur de l'établissement.
 *
 * @param salaire salaire annuel, en dollars canadiens
 */
public record Professeur(String identifiant, String nom, String prenom, double salaire) implements Personne {

    @Override
    public String toString() {
        return nomComplet();
    }
}
