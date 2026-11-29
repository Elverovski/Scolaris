package io.github.elverovski.scolaris.ui;

import io.github.elverovski.scolaris.ScolarisApp;
import io.github.elverovski.scolaris.service.GestionScolaire;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.Map;

/**
 * Charge les vues FXML et fournit à leurs contrôleurs les dépendances dont ils ont besoin
 * (injection par constructeur), puis ouvre les fenêtres de l'application.
 */
public class Navigateur {

    public static final String VUE_PRINCIPALE = "main-view.fxml";
    public static final String FORMULAIRE_COURS = "cours-form.fxml";
    public static final String FORMULAIRE_PROFESSEUR = "professeur-form.fxml";
    public static final String FORMULAIRE_ETUDIANT = "etudiant-form.fxml";

    private final Map<Class<?>, Object> dependances;

    public Navigateur(GestionScolaire gestion) {
        this.dependances = Map.of(GestionScolaire.class, gestion, Navigateur.class, this);
    }

    /** Charge une vue du dossier {@code view/} en construisant son contrôleur. */
    public Parent charger(String vue) {
        URL url = ScolarisApp.class.getResource("view/" + vue);
        if (url == null) {
            throw new IllegalArgumentException("Vue introuvable : " + vue);
        }
        FXMLLoader loader = new FXMLLoader(url);
        loader.setControllerFactory(this::creerControleur);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de charger la vue " + vue, e);
        }
    }

    /** Ouvre un formulaire dans une fenêtre modale et attend sa fermeture. */
    public void ouvrirFormulaire(Window parent, String vue, String titre) {
        Stage fenetre = new Stage();
        fenetre.initOwner(parent);
        fenetre.initModality(Modality.WINDOW_MODAL);
        fenetre.setTitle(titre);
        fenetre.setResizable(false);
        fenetre.setScene(new Scene(charger(vue)));
        fenetre.getIcons().setAll(ScolarisApp.icones());
        fenetre.showAndWait();
    }

    private Object creerControleur(Class<?> type) {
        Constructor<?> constructeur = type.getConstructors()[0];
        Object[] arguments = new Object[constructeur.getParameterCount()];
        Class<?>[] parametres = constructeur.getParameterTypes();
        for (int i = 0; i < parametres.length; i++) {
            arguments[i] = dependances.get(parametres[i]);
            if (arguments[i] == null) {
                throw new IllegalStateException("Dépendance inconnue " + parametres[i] + " pour " + type);
            }
        }
        try {
            return constructeur.newInstance(arguments);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Impossible de créer le contrôleur " + type, e);
        }
    }
}
