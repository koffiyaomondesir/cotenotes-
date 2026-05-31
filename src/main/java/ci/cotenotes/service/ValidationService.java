package ci.cotenotes.service;

public class ValidationService {

    /**
     * Vérifie qu'une note est valide (entre 0 et 20).
     * null est accepté (= note non saisie).
     */
    public static boolean noteValide(Double valeur) {
        if (valeur == null) return true;
        return valeur >= 0.0 && valeur <= 20.0;
    }

    /**
     * Vérifie qu'un coefficient est valide (strictement positif).
     */
    public static boolean coefficientValide(double coef) {
        return coef > 0;
    }

    /**
     * Vérifie qu'un champ texte n'est pas vide.
     */
    public static boolean champValide(String texte) {
        return texte != null && !texte.trim().isEmpty();
    }

    /**
     * Parse une note saisie par l'utilisateur.
     * Retourne null si la saisie est vide.
     * Lève une exception si la valeur est invalide.
     */
    public static Double parserNote(String texte) {
        if (texte == null || texte.trim().isEmpty()) return null;
        try {
            double val = Double.parseDouble(texte.trim().replace(",", "."));
            if (!noteValide(val)) {
                throw new IllegalArgumentException(
                    "La note doit être entre 0 et 20. Valeur saisie : " + val);
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Valeur invalide : \"" + texte + "\". Saisissez un nombre entre 0 et 20.");
        }
    }
}