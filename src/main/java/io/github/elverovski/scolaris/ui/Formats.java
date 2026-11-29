package io.github.elverovski.scolaris.ui;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Mise en forme des nombres pour l'affichage (conventions du Québec).
 */
public final class Formats {

    private static final Locale QUEBEC = Locale.CANADA_FRENCH;

    private Formats() {
    }

    /** ex. 72000 → « 72 000,00 $ » */
    public static String argent(double montant) {
        return NumberFormat.getCurrencyInstance(QUEBEC).format(montant);
    }

    /** ex. 28.5 → « 28,500 » */
    public static String coteR(double cote) {
        NumberFormat format = NumberFormat.getNumberInstance(QUEBEC);
        format.setMinimumFractionDigits(3);
        format.setMaximumFractionDigits(3);
        return format.format(cote);
    }
}
