package io.github.elverovski.scolaris.service;

import io.github.elverovski.scolaris.model.Cours;
import io.github.elverovski.scolaris.model.Etudiant;
import io.github.elverovski.scolaris.model.Professeur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestionScolaireTest {

    @TempDir
    Path dossier;

    private GestionScolaire gestion;

    @BeforeEach
    void setUp() {
        gestion = new GestionScolaire(dossier);
    }

    @Test
    void premierLancementChargeLesDonneesExemple() {
        assertFalse(gestion.professeurs().isEmpty());
        assertFalse(gestion.cours().isEmpty());
        assertFalse(gestion.etudiants().isEmpty());
    }

    @Test
    void chaqueCoursExempleAUnProfesseurExistant() {
        gestion.cours().forEach(c ->
                assertTrue(gestion.trouverProfesseur(c.professeurId()).isPresent(), c.code()));
    }

    @Test
    void ajoutEstEnregistreSurLeDisque() {
        gestion.ajouterEtudiant(new Etudiant("T-1", "Test", "Alice", 30));

        assertTrue(Files.exists(dossier.resolve("etudiants.json")));
        GestionScolaire rechargee = new GestionScolaire(dossier);
        assertTrue(rechargee.etudiants().stream().anyMatch(e -> e.identifiant().equals("T-1")));
    }

    @Test
    void identifiantEnDoubleEstRefuse() {
        Professeur existant = gestion.professeurs().getFirst();
        int avant = gestion.professeurs().size();

        assertThrows(ValidationException.class, () ->
                gestion.ajouterProfesseur(new Professeur(existant.identifiant(), "X", "Y", 50000)));
        assertEquals(avant, gestion.professeurs().size());
    }

    @Test
    void coteRHorsLimitesEstRefusee() {
        assertThrows(ValidationException.class, () ->
                gestion.ajouterEtudiant(new Etudiant("T-2", "Test", "Bob", 900)));
    }

    @Test
    void coursAvecProfesseurInconnuEstRefuse() {
        assertThrows(ValidationException.class, () ->
                gestion.ajouterCours(new Cours("999-XXX", "Inconnu", "", "P-INEXISTANT")));
    }

    @Test
    void professeurQuiEnseigneNePeutPasEtreSupprime() {
        Cours cours = gestion.cours().getFirst();
        Professeur responsable = gestion.trouverProfesseur(cours.professeurId()).orElseThrow();

        assertThrows(ValidationException.class, () -> gestion.supprimerProfesseur(responsable));
        assertTrue(gestion.professeurs().contains(responsable));
    }

    @Test
    void professeurSansCoursPeutEtreSupprime() {
        Professeur nouveau = new Professeur("P-9999", "Libre", "Paul", 60000);
        gestion.ajouterProfesseur(nouveau);

        gestion.supprimerProfesseur(nouveau);

        assertFalse(gestion.professeurs().contains(nouveau));
    }
}
