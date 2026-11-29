package io.github.elverovski.scolaris.service;

/**
 * Donnée saisie invalide. Le message est affiché tel quel à l'utilisateur.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
