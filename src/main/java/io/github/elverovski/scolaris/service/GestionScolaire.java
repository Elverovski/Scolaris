package io.github.elverovski.scolaris.service;

import io.github.elverovski.scolaris.model.Cours;
import io.github.elverovski.scolaris.model.Etudiant;
import io.github.elverovski.scolaris.model.Professeur;
import io.github.elverovski.scolaris.repository.JsonRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Function;

/**
 * Point d'entrée unique de la logique métier : garde les données en mémoire
 * (listes observables liées aux tableaux de l'interface), applique les règles
 * de validation et enregistre chaque modification sur le disque.
 */
public class GestionScolaire {

    private final JsonRepository<Cours> depotCours;
    private final JsonRepository<Professeur> depotProfesseurs;
    private final JsonRepository<Etudiant> depotEtudiants;

    private final ObservableList<Cours> cours = FXCollections.observableArrayList();
    private final ObservableList<Professeur> professeurs = FXCollections.observableArrayList();
    private final ObservableList<Etudiant> etudiants = FXCollections.observableArrayList();

    public GestionScolaire(Path dossierDonnees) {
        this.depotCours = new JsonRepository<>(dossierDonnees, "cours.json", Cours.class);
        this.depotProfesseurs = new JsonRepository<>(dossierDonnees, "professeurs.json", Professeur.class);
        this.depotEtudiants = new JsonRepository<>(dossierDonnees, "etudiants.json", Etudiant.class);

        cours.setAll(depotCours.chargerTout());
        professeurs.setAll(depotProfesseurs.chargerTout());
        etudiants.setAll(depotEtudiants.chargerTout());
    }

    // ---------------------------------------------------------------- lecture

    public ObservableList<Cours> cours() {
        return FXCollections.unmodifiableObservableList(cours);
    }

    public ObservableList<Professeur> professeurs() {
        return FXCollections.unmodifiableObservableList(professeurs);
    }

    public ObservableList<Etudiant> etudiants() {
        return FXCollections.unmodifiableObservableList(etudiants);
    }

    public Optional<Professeur> trouverProfesseur(String identifiant) {
        return professeurs.stream()
                .filter(p -> p.identifiant().equals(identifiant))
                .findFirst();
    }

    // ---------------------------------------------------------------- cours

    public void ajouterCours(Cours nouveau) {
        verifierUnique(cours, Cours::code, nouveau.code(), "Un cours avec le code « %s » existe déjà.");
        if (trouverProfesseur(nouveau.professeurId()).isEmpty()) {
            throw new ValidationException("Veuillez choisir un professeur existant.");
        }
        cours.add(nouveau);
        depotCours.sauvegarder(cours);
    }

    public void supprimerCours(Cours cible) {
        if (cours.remove(cible)) {
            depotCours.sauvegarder(cours);
        }
    }

    // ---------------------------------------------------------------- professeurs

    public void ajouterProfesseur(Professeur nouveau) {
        verifierUnique(professeurs, Professeur::identifiant, nouveau.identifiant(),
                "Un professeur avec l'identifiant « %s » existe déjà.");
        if (nouveau.salaire() < 0) {
            throw new ValidationException("Le salaire ne peut pas être négatif.");
        }
        professeurs.add(nouveau);
        depotProfesseurs.sauvegarder(professeurs);
    }

    /**
     * Supprime un professeur. Refusé tant qu'il est responsable d'au moins un cours,
     * pour ne pas laisser de cours orphelin.
     */
    public void supprimerProfesseur(Professeur cible) {
        long nbCours = cours.stream().filter(c -> c.professeurId().equals(cible.identifiant())).count();
        if (nbCours > 0) {
            throw new ValidationException(String.format(
                    "%s enseigne encore %d cours. Supprimez ou réassignez ces cours d'abord.",
                    cible.nomComplet(), nbCours));
        }
        if (professeurs.remove(cible)) {
            depotProfesseurs.sauvegarder(professeurs);
        }
    }

    // ---------------------------------------------------------------- étudiants

    public void ajouterEtudiant(Etudiant nouveau) {
        verifierUnique(etudiants, Etudiant::identifiant, nouveau.identifiant(),
                "Un étudiant avec l'identifiant « %s » existe déjà.");
        Validation.entre(nouveau.coteR(), Etudiant.COTE_R_MIN, Etudiant.COTE_R_MAX, "Cote R");
        etudiants.add(nouveau);
        depotEtudiants.sauvegarder(etudiants);
    }

    public void supprimerEtudiant(Etudiant cible) {
        if (etudiants.remove(cible)) {
            depotEtudiants.sauvegarder(etudiants);
        }
    }

    // ---------------------------------------------------------------- utilitaires

    private static <T> void verifierUnique(ObservableList<T> liste, Function<T, String> cle,
                                           String valeur, String message) {
        boolean existe = liste.stream().anyMatch(e -> cle.apply(e).equalsIgnoreCase(valeur));
        if (existe) {
            throw new ValidationException(String.format(message, valeur));
        }
    }
}
