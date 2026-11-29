package io.github.elverovski.scolaris.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationTest {

    @Test
    void champObligatoireEstNettoye() {
        assertEquals("Tremblay", Validation.obligatoire("  Tremblay ", "Nom"));
    }

    @Test
    void champVideEstRefuse() {
        ValidationException erreur = assertThrows(ValidationException.class,
                () -> Validation.obligatoire("   ", "Nom"));
        assertEquals("Le champ « Nom » est obligatoire.", erreur.getMessage());
    }

    @Test
    void nombreAccepteLaVirguleEtLesEspaces() {
        assertEquals(28.5, Validation.nombre("28,5", "Cote R"));
        assertEquals(72000, Validation.nombre("72 000", "Salaire"));
    }

    @Test
    void texteNonNumeriqueEstRefuse() {
        assertThrows(ValidationException.class, () -> Validation.nombre("abc", "Salaire"));
    }

    @Test
    void intervalleEstVerifie() {
        assertEquals(50, Validation.entre(50, 0, 50, "Cote R"));
        assertThrows(ValidationException.class, () -> Validation.entre(50.1, 0, 50, "Cote R"));
    }
}
