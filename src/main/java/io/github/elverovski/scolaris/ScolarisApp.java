package io.github.elverovski.scolaris;

import io.github.elverovski.scolaris.service.GestionScolaire;
import io.github.elverovski.scolaris.ui.Navigateur;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Point d'entrée de Scolaris.
 *
 * <p>Les données sont enregistrées dans {@code ~/.scolaris/} (modifiable avec
 * {@code -Dscolaris.donnees=<dossier>}). Au premier lancement, des données
 * d'exemple sont chargées.</p>
 */
public class ScolarisApp extends Application {

    private static final String PROPRIETE_DONNEES = "scolaris.donnees";

    @Override
    public void start(Stage fenetre) {
        GestionScolaire gestion = new GestionScolaire(dossierDonnees());
        Navigateur navigateur = new Navigateur(gestion);

        fenetre.setTitle("Scolaris — Gestion scolaire");
        fenetre.setScene(new Scene(navigateur.charger(Navigateur.VUE_PRINCIPALE), 1100, 700));
        fenetre.setMinWidth(960);
        fenetre.setMinHeight(620);
        fenetre.getIcons().setAll(icones());
        fenetre.show();
    }

    /** URL de la feuille de style commune, pour les fenêtres créées en code (ex. alertes). */
    public static String feuilleDeStyle() {
        return ScolarisApp.class.getResource("css/theme.css").toExternalForm();
    }

    /** Icône de l'application en plusieurs tailles ; le système choisit la mieux adaptée. */
    public static List<Image> icones() {
        return Stream.of(16, 32, 64, 256)
                .map(taille -> new Image(ScolarisApp.class.getResource("images/icone-" + taille + ".png").toExternalForm()))
                .toList();
    }

    private static Path dossierDonnees() {
        String personnalise = System.getProperty(PROPRIETE_DONNEES);
        return personnalise != null
                ? Path.of(personnalise)
                : Path.of(System.getProperty("user.home"), ".scolaris");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
