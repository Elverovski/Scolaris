package io.github.elverovski.scolaris.model;

/**
 * Cours offert par l'établissement.
 *
 * @param professeurId identifiant du professeur responsable
 */
public record Cours(String code, String nom, String description, String professeurId) {
}
