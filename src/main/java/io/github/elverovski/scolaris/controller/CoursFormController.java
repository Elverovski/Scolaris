package io.github.elverovski.scolaris.controller;

import io.github.elverovski.scolaris.model.Cours;
import io.github.elverovski.scolaris.model.Professeur;
import io.github.elverovski.scolaris.service.GestionScolaire;
import io.github.elverovski.scolaris.service.Validation;
import io.github.elverovski.scolaris.service.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Formulaire « Nouveau cours » : le professeur responsable est choisi
 * parmi les professeurs existants.
 */
public class CoursFormController extends FormulaireController {

    @FXML private TextField champCode;
    @FXML private TextField champNom;
    @FXML private TextArea champDescription;
    @FXML private ComboBox<Professeur> choixProfesseur;

    public CoursFormController(GestionScolaire gestion) {
        super(gestion);
    }

    @FXML
    private void initialize() {
        choixProfesseur.setItems(gestion.professeurs());
    }

    @Override
    protected void sauvegarder() {
        Professeur professeur = choixProfesseur.getValue();
        if (professeur == null) {
            throw new ValidationException("Veuillez choisir le professeur responsable du cours.");
        }
        gestion.ajouterCours(new Cours(
                Validation.obligatoire(champCode.getText(), "Code"),
                Validation.obligatoire(champNom.getText(), "Nom"),
                champDescription.getText() == null ? "" : champDescription.getText().strip(),
                professeur.identifiant()));
    }
}
