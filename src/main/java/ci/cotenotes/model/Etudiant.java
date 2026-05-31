package ci.cotenotes.model;

/**
 * Etudiant — lié à un espace CoursClasse (matière/classe).
 */
public class Etudiant {

    private int    id;
    private String nom;
    private String prenom;
    private int    coursClasseId;
    private double moyenne;

    public Etudiant() {}

    public Etudiant(String nom, String prenom, int coursClasseId) {
        this.nom          = nom;
        this.prenom       = prenom;
        this.coursClasseId = coursClasseId;
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public String getNom()                   { return nom; }
    public void   setNom(String nom)         { this.nom = nom; }

    public String getPrenom()                { return prenom; }
    public void   setPrenom(String p)        { this.prenom = p; }

    public int    getCoursClasseId()         { return coursClasseId; }
    public void   setCoursClasseId(int id)   { this.coursClasseId = id; }

    public double getMoyenne()               { return moyenne; }
    public void   setMoyenne(double m)       { this.moyenne = m; }

    public String getNomComplet() {
        return nom.toUpperCase() + " " + prenom;
    }

    @Override
    public String toString() { return getNomComplet(); }
}