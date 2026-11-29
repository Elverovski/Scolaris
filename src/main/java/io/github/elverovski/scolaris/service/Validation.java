package io.github.elverovski.scolaris.service;

/**
 * Lecture et vérification des valeurs saisies dans les formulaires.
 */
public final class Validation {

    private Validation() {
    }

    /** Retourne le texte sans espaces superflus, ou lève une erreur s'il est vide. */
    public static String obligatoire(String texte, String champ) {
        if (texte == null || texte.isBlank()) {
            throw new ValidationException("Le champ « " + champ + " » est obligatoire.");
        }
        return texte.strip();
    }

    /** Convertit un nombre saisi ; accepte la virgule comme séparateur décimal (ex. « 28,5 »). */
    public static double nombre(String texte, String champ) {
        String valeur = obligatoire(texte, champ).replace(" ", "").replace(',', '.');
        try {
            return Double.parseDouble(valeur);
        } catch (NumberFormatException e) {
            throw new ValidationException("Le champ « " + champ + " » doit être un nombre.");
        }
    }

    /** Vérifie que la valeur est comprise dans l'intervalle [min, max]. */
    public static double entre(double valeur, double min, double max, String champ) {
        if (valeur < min || valeur > max) {
            throw new ValidationException(String.format(
                    "Le champ « %s » doit être compris entre %s et %s.", champ, format(min), format(max)));
        }
        return valeur;
    }

    private static String format(double valeur) {
        return valeur == Math.rint(valeur) ? String.valueOf((long) valeur) : String.valueOf(valeur);
    }
}
