<div align="center">

<img src="docs/branding/scolaris-logo.svg" alt="Logo Scolaris" width="96">

# Scolaris

**Application de bureau pour gérer les cours, les professeurs et les étudiants d'un cégep.**

![Java](https://img.shields.io/badge/Java-21-1B5E20?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-2E7D32)
![Maven](https://img.shields.io/badge/Maven-3.8-43A047?logo=apachemaven&logoColor=white)
![Tests](https://img.shields.io/badge/tests-JUnit%205-66BB6A?logo=junit5&logoColor=white)

<img src="docs/screenshots/accueil.png" alt="Tableau de bord de Scolaris" width="820">

</div>

---

## À propos

Scolaris est né comme projet final du cours de programmation orientée objet au
**Cégep Marie-Victorin**. Cette version est une refonte complète du projet d'origine
(*System-Scolaire*) : architecture en couches, code nettoyé, validation des données,
tests unitaires et une nouvelle interface aux couleurs vertes du cégep.

## Fonctionnalités

- 📊 **Tableau de bord** avec le nombre de cours, de professeurs et d'étudiants, mis à jour en direct.
- 📚 **Cours** : code, nom, description et professeur responsable (choisi dans la liste des professeurs).
- 👩‍🏫 **Professeurs** : identifiant, nom, prénom et salaire (affiché au format québécois, ex. `78 500,00 $`).
- 🎓 **Étudiants** : identifiant, nom, prénom et cote R.
- 🔎 **Recherche instantanée** et **tri** par colonne dans chaque tableau.
- ➕ **Ajout** via des formulaires modaux avec messages d'erreur clairs
  (champs obligatoires, nombres avec virgule acceptés, cote R entre 0 et 50, identifiants uniques).
- 🗑️ **Suppression** avec confirmation ; un professeur qui enseigne encore un cours ne peut pas être supprimé.
- 💾 **Sauvegarde automatique** en JSON à chaque modification.

## Captures d'écran

| Cours | Étudiants |
|:---:|:---:|
| <img src="docs/screenshots/cours.png" alt="Liste des cours" width="400"> | <img src="docs/screenshots/etudiants.png" alt="Liste des étudiants" width="400"> |
| **Professeurs** | **Formulaire d'ajout** |
| <img src="docs/screenshots/professeurs.png" alt="Liste des professeurs" width="400"> | <img src="docs/screenshots/formulaire.png" alt="Formulaire nouveau cours" width="300"> |

## Démarrage rapide

**Prérequis :** JDK 21 ou plus récent. Maven n'a pas besoin d'être installé : le projet inclut le *Maven Wrapper*.

```bash
git clone https://github.com/Elverovski/System-Scolaire.git
cd System-Scolaire

./mvnw javafx:run        # macOS / Linux
mvnw.cmd javafx:run      # Windows
```

Lancer les tests :

```bash
./mvnw test
```

### Où sont les données ?

Au premier lancement, Scolaris charge des **données d'exemple** fictives. Chaque ajout ou
suppression est ensuite enregistré dans le dossier `~/.scolaris/`
(`cours.json`, `professeurs.json`, `etudiants.json`).

- Pour repartir des données d'exemple, supprimez ce dossier.
- Pour utiliser un autre dossier : `-Dscolaris.donnees=<chemin>`.

## Architecture

Le code suit une architecture en couches de type **MVC** : chaque couche ne dépend que de celle du dessous.

```mermaid
flowchart LR
    V["Vues FXML + CSS<br/><i>view/, css/</i>"] --> C["Contrôleurs<br/><i>controller/</i>"]
    C --> S["Service métier<br/><i>GestionScolaire</i>"]
    S --> R["Dépôt JSON<br/><i>JsonRepository</i>"]
    R --> F[("~/.scolaris/*.json")]
    S -. utilise .-> M["Modèle<br/><i>records</i>"]
```

```
src/
├── main/java/io/github/elverovski/scolaris/
│   ├── ScolarisApp.java            # Point d'entrée JavaFX
│   ├── model/                      # Données du domaine (records Java)
│   │   ├── Personne.java           #   interface scellée commune
│   │   ├── Professeur.java
│   │   ├── Etudiant.java
│   │   └── Cours.java
│   ├── repository/
│   │   └── JsonRepository.java     # Lecture / écriture JSON générique (Jackson)
│   ├── service/
│   │   ├── GestionScolaire.java    # Règles métier + listes observables
│   │   ├── Validation.java         # Lecture des saisies (obligatoire, nombre, intervalle)
│   │   └── ValidationException.java
│   ├── controller/
│   │   ├── MainController.java     # Navigation, tableaux, recherche, suppression
│   │   ├── FormulaireController.java   # Base commune des formulaires
│   │   ├── CoursFormController.java
│   │   ├── ProfesseurFormController.java
│   │   └── EtudiantFormController.java
│   └── ui/
│       ├── Navigateur.java         # Chargement FXML + injection des dépendances
│       ├── Dialogues.java          # Alertes et confirmations
│       └── Formats.java            # Formats québécois (argent, cote R)
├── main/resources/io/github/elverovski/scolaris/
│   ├── view/                       # main-view.fxml, formulaires, logo.fxml
│   ├── css/theme.css               # Thème vert
│   ├── images/                     # logo du cégep, icônes de la fenêtre
│   └── data/                       # Données d'exemple du premier lancement
└── test/java/…/service/            # Tests JUnit 5
```

**Choix techniques**

- **Records et interface scellée** (`Personne`) pour un modèle immuable et concis.
- **Une seule source de vérité** : `GestionScolaire` expose des `ObservableList` liées
  directement aux tableaux. Ajouter un élément met à jour l'interface et le fichier JSON.
- **Injection par constructeur** des contrôleurs (via `FXMLLoader#setControllerFactory`),
  sans variables statiques globales.
- **Validation centralisée** dans le service ; les formulaires affichent simplement le message d'erreur.
- **Thème CSS** unique avec une palette de verts définie en variables (`-sc-*`).
- **Logo vectoriel** (un livre ouvert d'où sort une pousse) dessiné une seule fois dans
  `logo.fxml` et réutilisé dans l'interface ; sa version SVG est dans `docs/branding/`.

## Refonte par rapport à la version d'origine

| Avant | Après |
|---|---|
| Toutes les classes dans un seul paquet `com.example` | Paquets `model`, `repository`, `service`, `controller`, `ui` |
| Lecture/écriture JSON copiée dans chaque contrôleur | Un `JsonRepository<T>` générique |
| Données écrites dans `src/main/resources` | Données utilisateur dans `~/.scolaris/` |
| L'ajout de cours n'enregistrait rien | Ajout de cours fonctionnel, lié à un professeur |
| Les tableaux ne se mettaient pas à jour après un ajout | Listes observables partagées, mise à jour immédiate |
| Doublons à chaque clic sur « Enregistrer » | Formulaire fermé après l'enregistrement, identifiants uniques |
| Plantage si un nombre était mal saisi | Messages d'erreur dans le formulaire |
| Interface 500 × 500 px par défaut | Interface verte avec barre latérale, recherche et suppression |

## Auteur

Réalisé par **[Elverovski](https://github.com/Elverovski)** — Cégep Marie-Victorin.

> Les noms des personnes dans les données d'exemple sont fictifs.
