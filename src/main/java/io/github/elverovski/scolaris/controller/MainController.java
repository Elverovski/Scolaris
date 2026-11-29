package io.github.elverovski.scolaris.controller;

import io.github.elverovski.scolaris.model.Cours;
import io.github.elverovski.scolaris.model.Etudiant;
import io.github.elverovski.scolaris.model.Professeur;
import io.github.elverovski.scolaris.service.GestionScolaire;
import io.github.elverovski.scolaris.service.ValidationException;
import io.github.elverovski.scolaris.ui.Dialogues;
import io.github.elverovski.scolaris.ui.Formats;
import io.github.elverovski.scolaris.ui.Navigateur;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Window;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

/**
 * Fenêtre principale : navigation latérale, tableau de bord et tableaux des
 * cours, professeurs et étudiants.
 */
public class MainController {

    private final GestionScolaire gestion;
    private final Navigateur navigateur;

    // Navigation
    @FXML private ToggleButton navAccueil;
    @FXML private ToggleButton navCours;
    @FXML private ToggleButton navProfesseurs;
    @FXML private ToggleButton navEtudiants;
    @FXML private ToggleButton navCredits;
    @FXML private Node pageAccueil;
    @FXML private Node pageCours;
    @FXML private Node pageProfesseurs;
    @FXML private Node pageEtudiants;
    @FXML private Node pageCredits;

    // Accueil
    @FXML private Label statCours;
    @FXML private Label statProfesseurs;
    @FXML private Label statEtudiants;

    // Cours
    @FXML private TextField rechercheCours;
    @FXML private TableView<Cours> tableCours;
    @FXML private TableColumn<Cours, String> colCoursCode;
    @FXML private TableColumn<Cours, String> colCoursNom;
    @FXML private TableColumn<Cours, String> colCoursDescription;
    @FXML private TableColumn<Cours, String> colCoursProfesseur;

    // Professeurs
    @FXML private TextField rechercheProfesseurs;
    @FXML private TableView<Professeur> tableProfesseurs;
    @FXML private TableColumn<Professeur, String> colProfIdentifiant;
    @FXML private TableColumn<Professeur, String> colProfNom;
    @FXML private TableColumn<Professeur, String> colProfPrenom;
    @FXML private TableColumn<Professeur, Number> colProfSalaire;

    // Étudiants
    @FXML private TextField rechercheEtudiants;
    @FXML private TableView<Etudiant> tableEtudiants;
    @FXML private TableColumn<Etudiant, String> colEtuIdentifiant;
    @FXML private TableColumn<Etudiant, String> colEtuNom;
    @FXML private TableColumn<Etudiant, String> colEtuPrenom;
    @FXML private TableColumn<Etudiant, Number> colEtuCoteR;

    public MainController(GestionScolaire gestion, Navigateur navigateur) {
        this.gestion = gestion;
        this.navigateur = navigateur;
    }

    @FXML
    private void initialize() {
        statCours.textProperty().bind(Bindings.size(gestion.cours()).asString());
        statProfesseurs.textProperty().bind(Bindings.size(gestion.professeurs()).asString());
        statEtudiants.textProperty().bind(Bindings.size(gestion.etudiants()).asString());

        colonne(colCoursCode, Cours::code);
        colonne(colCoursNom, Cours::nom);
        colonne(colCoursDescription, Cours::description);
        colonne(colCoursProfesseur, this::nomProfesseur);
        lierAvecRecherche(tableCours, gestion.cours(), rechercheCours,
                c -> Stream.of(c.code(), c.nom(), c.description(), nomProfesseur(c)));

        colonne(colProfIdentifiant, Professeur::identifiant);
        colonne(colProfNom, Professeur::nom);
        colonne(colProfPrenom, Professeur::prenom);
        colonneNombre(colProfSalaire, Professeur::salaire, Formats::argent);
        lierAvecRecherche(tableProfesseurs, gestion.professeurs(), rechercheProfesseurs,
                p -> Stream.of(p.identifiant(), p.nom(), p.prenom()));

        colonne(colEtuIdentifiant, Etudiant::identifiant);
        colonne(colEtuNom, Etudiant::nom);
        colonne(colEtuPrenom, Etudiant::prenom);
        colonneNombre(colEtuCoteR, Etudiant::coteR, Formats::coteR);
        lierAvecRecherche(tableEtudiants, gestion.etudiants(), rechercheEtudiants,
                e -> Stream.of(e.identifiant(), e.nom(), e.prenom()));
    }

    // ---------------------------------------------------------------- navigation

    @FXML private void afficherAccueil() { afficher(pageAccueil, navAccueil); }

    @FXML private void afficherCours() { afficher(pageCours, navCours); }

    @FXML private void afficherProfesseurs() { afficher(pageProfesseurs, navProfesseurs); }

    @FXML private void afficherEtudiants() { afficher(pageEtudiants, navEtudiants); }

    @FXML private void afficherCredits() { afficher(pageCredits, navCredits); }

    private void afficher(Node page, ToggleButton bouton) {
        for (Node p : List.of(pageAccueil, pageCours, pageProfesseurs, pageEtudiants, pageCredits)) {
            p.setVisible(p == page);
            p.setManaged(p == page);
        }
        // Un clic sur le bouton déjà actif ne doit pas le désélectionner.
        bouton.setSelected(true);
    }

    // ---------------------------------------------------------------- actions

    @FXML
    private void ajouterCours() {
        if (gestion.professeurs().isEmpty()) {
            Dialogues.erreur(fenetre(), "Ajoutez d'abord un professeur : chaque cours doit avoir un responsable.");
            return;
        }
        navigateur.ouvrirFormulaire(fenetre(), Navigateur.FORMULAIRE_COURS, "Nouveau cours");
    }

    @FXML
    private void ajouterProfesseur() {
        navigateur.ouvrirFormulaire(fenetre(), Navigateur.FORMULAIRE_PROFESSEUR, "Nouveau professeur");
    }

    @FXML
    private void ajouterEtudiant() {
        navigateur.ouvrirFormulaire(fenetre(), Navigateur.FORMULAIRE_ETUDIANT, "Nouvel étudiant");
    }

    @FXML
    private void supprimerCours() {
        supprimerSelection(tableCours, c -> "le cours « " + c.nom() + " »", gestion::supprimerCours);
    }

    @FXML
    private void supprimerProfesseur() {
        supprimerSelection(tableProfesseurs, Professeur::nomComplet, gestion::supprimerProfesseur);
    }

    @FXML
    private void supprimerEtudiant() {
        supprimerSelection(tableEtudiants, Etudiant::nomComplet, gestion::supprimerEtudiant);
    }

    private <T> void supprimerSelection(TableView<T> table, Function<T, String> description, Consumer<T> suppression) {
        T selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            Dialogues.erreur(fenetre(), "Sélectionnez d'abord une ligne dans le tableau.");
            return;
        }
        if (!Dialogues.confirmerSuppression(fenetre(), description.apply(selection))) {
            return;
        }
        try {
            suppression.accept(selection);
        } catch (ValidationException e) {
            Dialogues.erreur(fenetre(), e.getMessage());
        }
    }

    // ---------------------------------------------------------------- utilitaires

    private String nomProfesseur(Cours cours) {
        return gestion.trouverProfesseur(cours.professeurId())
                .map(Professeur::nomComplet)
                .orElse("—");
    }

    private Window fenetre() {
        return tableCours.getScene().getWindow();
    }

    private static <T> void colonne(TableColumn<T, String> colonne, Function<T, String> valeur) {
        colonne.setCellValueFactory(cellule -> texte(valeur.apply(cellule.getValue())));
    }

    private static ObservableValue<String> texte(String valeur) {
        return new ReadOnlyStringWrapper(valeur).getReadOnlyProperty();
    }

    /** Colonne numérique : triée selon la valeur, affichée selon le format donné. */
    private static <T> void colonneNombre(TableColumn<T, Number> colonne, ToDoubleFunction<T> valeur,
                                          DoubleFunction<String> format) {
        colonne.setCellValueFactory(cellule ->
                new ReadOnlyObjectWrapper<Number>(valeur.applyAsDouble(cellule.getValue())).getReadOnlyProperty());
        colonne.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Number nombre, boolean vide) {
                super.updateItem(nombre, vide);
                setText(vide || nombre == null ? null : format.apply(nombre.doubleValue()));
            }
        });
    }

    /**
     * Branche un tableau sur une liste filtrée par le champ de recherche
     * (insensible à la casse) et triable par clic sur les en-têtes.
     */
    private static <T> void lierAvecRecherche(TableView<T> table, ObservableList<T> source, TextField recherche,
                                              Function<T, Stream<String>> champsCherchables) {
        FilteredList<T> filtres = new FilteredList<>(source);
        recherche.textProperty().addListener((obs, ancien, saisie) -> {
            String terme = saisie == null ? "" : saisie.strip().toLowerCase(Locale.ROOT);
            filtres.setPredicate(terme.isEmpty() ? null : element -> champsCherchables.apply(element)
                    .anyMatch(champ -> champ != null && champ.toLowerCase(Locale.ROOT).contains(terme)));
        });
        SortedList<T> tries = new SortedList<>(filtres);
        tries.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(tries);
    }
}
