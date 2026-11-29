package io.github.elverovski.scolaris.controller;

import io.github.elverovski.scolaris.service.GestionScolaire;
import io.github.elverovski.scolaris.service.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Comportement commun aux formulaires d'ajout : « Enregistrer » valide et
 * sauvegarde puis ferme la fenêtre ; en cas d'erreur, le message est affiché
 * dans le formulaire sans le fermer.
 */
public abstract class FormulaireController {

    protected final GestionScolaire gestion;

    @FXML private Label messageErreur;

    protected FormulaireController(GestionScolaire gestion) {
        this.gestion = gestion;
    }

    /** Lit les champs, construit l'objet et l'ajoute ; lève {@link ValidationException} si invalide. */
    protected abstract void sauvegarder();

    @FXML
    private void enregistrer() {
        try {
            sauvegarder();
            fermer();
        } catch (ValidationException e) {
            messageErreur.setText(e.getMessage());
            messageErreur.setVisible(true);
            messageErreur.setManaged(true);
            messageErreur.getScene().getWindow().sizeToScene();
        }
    }

    @FXML
    private void annuler() {
        fermer();
    }

    private void fermer() {
        ((Stage) messageErreur.getScene().getWindow()).close();
    }
}
