package ci.cotenotes.model;

/**
 * Evaluation — liée à un espace CoursClasse.
 * Types : Devoir, Interrogation, Khôlle, Exposé, Examen
 */
public class Evaluation {

    public enum Type {
        DEVOIR("Devoir"),
        INTERROGATION("Interrogation"),
        KHOLLE("Khôlle"),
        EXPOSE("Exposé"),
        EXAMEN("Examen");

        private final String libelle;
        Type(String libelle) { this.libelle = libelle; }
        public String getLibelle() { return libelle; }

        @Override
        public String toString() { return libelle; }

        public static Type fromLibelle(String libelle) {
            for (Type t : values()) {
                if (t.libelle.equals(libelle)) return t;
            }
            return DEVOIR;
        }
    }

    private int    id;
    private String nom;
    private Type   type;
    private double coefficient;
    private int    coursClasseId;

    public Evaluation() {
        this.type        = Type.DEVOIR;
        this.coefficient = 1.0;
    }

    public Evaluation(String nom, Type type, double coefficient, int coursClasseId) {
        this.nom          = nom;
        this.type         = type;
        this.coefficient  = coefficient;
        this.coursClasseId = coursClasseId;
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public String getNom()                   { return nom; }
    public void   setNom(String nom)         { this.nom = nom; }

    public Type   getType()                  { return type; }
    public void   setType(Type type)         { this.type = type; }

    public double getCoefficient()           { return coefficient; }
    public void   setCoefficient(double c)   {
        if (c <= 0) throw new IllegalArgumentException("Coefficient doit être > 0");
        this.coefficient = c;
    }

    public int    getCoursClasseId()         { return coursClasseId; }
    public void   setCoursClasseId(int id)   { this.coursClasseId = id; }

    @Override
    public String toString() { return nom; }
}