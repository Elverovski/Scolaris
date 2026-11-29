package io.github.elverovski.scolaris.controller;

import io.github.elverovski.scolaris.model.Professeur;
import io.github.elverovski.scolaris.service.GestionScolaire;
import io.github.elverovski.scolaris.service.Validation;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

/**
 * Formulaire « Nouveau professeur ».
 */
public class ProfesseurFormController extends FormulaireController {

    @FXML private TextField champIdentifiant;
    @FXML private TextField champNom;
    @FXML private TextField champPrenom;
    @FXML private TextField champSalaire;

    public ProfesseurFormController(GestionScolaire gestion) {
        super(gestion);
    }

    @Override
    protected void sauvegarder() {
        gestion.ajouterProfesseur(new Professeur(
                Validation.obligatoire(champIdentifiant.getText(), "Identifiant"),
                Validation.obligatoire(champNom.getText(), "Nom"),
                Validation.obligatoire(champPrenom.getText(), "Prénom"),
                Validation.nombre(champSalaire.getText(), "Salaire")));
    }
}
