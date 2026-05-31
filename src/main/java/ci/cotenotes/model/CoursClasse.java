package ci.cotenotes.model;

/**
 * CoursClasse = espace matière/classe indépendant.
 * Ex : Mathématiques + Terminale S1 → un espace dédié avec
 * ses propres étudiants, évaluations et notes.
 */
public class CoursClasse {

    private int    id;
    private int    coursId;
    private int    classeId;

    // Champs de jointure pour l'affichage
    private String coursNom;
    private String classeNom;
    private String classeNiveau;
    private int    nbEtudiants;
    private int    nbEvaluations;

    public CoursClasse() {}

    public CoursClasse(int coursId, int classeId) {
        this.coursId  = coursId;
        this.classeId = classeId;
    }

    public int    getId()                      { return id; }
    public void   setId(int id)                { this.id = id; }

    public int    getCoursId()                 { return coursId; }
    public void   setCoursId(int id)           { this.coursId = id; }

    public int    getClasseId()                { return classeId; }
    public void   setClasseId(int id)          { this.classeId = id; }

    public String getCoursNom()                { return coursNom; }
    public void   setCoursNom(String n)        { this.coursNom = n; }

    public String getClasseNom()               { return classeNom; }
    public void   setClasseNom(String n)       { this.classeNom = n; }

    public String getClasseNiveau()            { return classeNiveau; }
    public void   setClasseNiveau(String n)    { this.classeNiveau = n; }

    public int    getNbEtudiants()             { return nbEtudiants; }
    public void   setNbEtudiants(int n)        { this.nbEtudiants = n; }

    public int    getNbEvaluations()           { return nbEvaluations; }
    public void   setNbEvaluations(int n)      { this.nbEvaluations = n; }

    /** Libellé complet pour l'affichage : "Mathématiques — Terminale S1" */
    public String getLibelle() {
        return coursNom + " — " + classeNom;
    }

    @Override
    public String toString() { return getLibelle(); }
}