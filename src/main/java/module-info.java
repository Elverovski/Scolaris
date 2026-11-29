module io.github.elverovski.scolaris {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;

    // FXMLLoader instancie les contrôleurs et injecte les champs @FXML par réflexion.
    opens io.github.elverovski.scolaris.controller to javafx.fxml;
    // Jackson lit et écrit les records du modèle.
    opens io.github.elverovski.scolaris.model to com.fasterxml.jackson.databind;

    exports io.github.elverovski.scolaris;
}
