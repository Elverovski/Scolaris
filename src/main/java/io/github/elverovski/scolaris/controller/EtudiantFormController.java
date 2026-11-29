package io.github.elverovski.scolaris.controller;

import io.github.elverovski.scolaris.model.Etudiant;
import io.github.elverovski.scolaris.service.GestionScolaire;
import io.github.elverovski.scolaris.service.Validation;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

/**
 * Formulaire « Nouvel étudiant ».
 */
public class EtudiantFormController extends FormulaireController {

    @FXML private TextField champIdentifiant;
    @FXML private TextField champNom;
    @FXML private TextField champPrenom;
    @FXML private TextField champCoteR;

    public EtudiantFormController(GestionScolaire gestion) {
        super(gestion);
    }

    @Override
    protected void sauvegarder() {
        gestion.ajouterEtudiant(new Etudiant(
                Validation.obligatoire(champIdentifiant.getText(), "Identifiant"),
                Validation.obligatoire(champNom.getText(), "Nom"),
                Validation.obligatoire(champPrenom.getText(), "Prénom"),
                Validation.nombre(champCoteR.getText(), "Cote R")));
    }
}
