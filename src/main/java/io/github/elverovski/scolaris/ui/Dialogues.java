package io.github.elverovski.scolaris.ui;

import io.github.elverovski.scolaris.ScolarisApp;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Boîtes de dialogue standard, aux couleurs de l'application.
 */
public final class Dialogues {

    private Dialogues() {
    }

    public static void erreur(Window parent, String message) {
        Alert alerte = creer(Alert.AlertType.ERROR, parent, "Action impossible", message);
        alerte.showAndWait();
    }

    /** Demande une confirmation avant une action destructive ; retourne {@code true} si acceptée. */
    public static boolean confirmerSuppression(Window parent, String element) {
        ButtonType supprimer = new ButtonType("Supprimer", ButtonBar.ButtonData.OK_DONE);
        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerte = creer(Alert.AlertType.CONFIRMATION, parent, "Confirmer la suppression",
                "Voulez-vous vraiment supprimer " + element + " ?");
        alerte.getButtonTypes().setAll(annuler, supprimer);
        return alerte.showAndWait().filter(supprimer::equals).isPresent();
    }

    private static Alert creer(Alert.AlertType type, Window parent, String titre, String message) {
        Alert alerte = new Alert(type, message);
        alerte.initOwner(parent);
        alerte.setTitle(titre);
        alerte.setHeaderText(titre);
        alerte.getDialogPane().getStylesheets().add(ScolarisApp.feuilleDeStyle());
        ((Stage) alerte.getDialogPane().getScene().getWindow()).getIcons().setAll(ScolarisApp.icones());
        return alerte;
    }
}
