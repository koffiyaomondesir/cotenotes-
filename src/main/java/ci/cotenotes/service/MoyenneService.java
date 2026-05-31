package ci.cotenotes.service;

import ci.cotenotes.model.Evaluation;
import ci.cotenotes.model.Note;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class MoyenneService {

    /**
     * Calcule la moyenne pondérée d'un étudiant.
     *
     * Formule : Σ(note × coef) / Σ(coef)
     * Note NULL = 0 dans le calcul.
     *
     * @param evaluations  liste des évaluations du cours
     * @param notes        liste des notes de l'étudiant
     * @return moyenne entre 0 et 20, ou 0 si aucune évaluation
     */
    public double calculerMoyenne(List<Evaluation> evaluations, List<Note> notes) {

        if (evaluations == null || evaluations.isEmpty()) return 0.0;

        // Indexer les notes par evaluationId pour accès rapide
        Map<Integer, Note> notesParEval = new HashMap<>();
        if (notes != null) {
            for (Note n : notes) {
                notesParEval.put(n.getEvaluationId(), n);
            }
        }

        double sommeNoteCoef = 0.0;
        double sommeCoef     = 0.0;

        for (Evaluation eval : evaluations) {
            double coef = eval.getCoefficient();
            Note note   = notesParEval.get(eval.getId());

            // Note absente ou NULL → traitée comme 0
            double valeur = (note != null) ? note.getValeurEffective() : 0.0;

            sommeNoteCoef += valeur * coef;
            sommeCoef     += coef;
        }

        if (sommeCoef == 0) return 0.0;

        double moyenne = sommeNoteCoef / sommeCoef;

        // Arrondir à 2 décimales
        return Math.round(moyenne * 100.0) / 100.0;
    }

    /**
     * Retourne la mention correspondant à une moyenne.
     */
    public String getMention(double moyenne) {
        if (moyenne >= 16) return "Très bien";
        if (moyenne >= 14) return "Bien";
        if (moyenne >= 12) return "Assez bien";
        if (moyenne >= 10) return "Passable";
        return "Insuffisant";
    }

    /**
     * Formate la moyenne pour l'affichage dans le tableau.
     */
    public String formaterMoyenne(double moyenne) {
        return String.format("%.2f / 20", moyenne);
    }
}