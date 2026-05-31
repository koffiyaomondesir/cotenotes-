package ci.cotenotes.model;

public class Note {

    private int    id;
    private Double valeur;
    private double bonusMalus;
    private int    etudiantId;
    private int    evaluationId;

    public Note() { this.bonusMalus = 0.0; }

    public Note(Double valeur, int etudiantId, int evaluationId) {
        this.valeur       = valeur;
        this.etudiantId   = etudiantId;
        this.evaluationId = evaluationId;
        this.bonusMalus   = 0.0;
    }

    public int    getId()                  { return id; }
    public void   setId(int id)            { this.id = id; }

    public Double getValeur()              { return valeur; }
    public void   setValeur(Double v) {
        if (v != null && (v < 0 || v > 20))
            throw new IllegalArgumentException("Note doit être entre 0 et 20.");
        this.valeur = v;
    }

    public double getBonusMalus()          { return bonusMalus; }
    public void   setBonusMalus(double bm) { this.bonusMalus = bm; }

    public int    getEtudiantId()          { return etudiantId; }
    public void   setEtudiantId(int id)    { this.etudiantId = id; }

    public int    getEvaluationId()        { return evaluationId; }
    public void   setEvaluationId(int id)  { this.evaluationId = id; }

    public double getValeurEffective() {
        return (valeur == null ? 0.0 : valeur) + bonusMalus;
    }

    public String getAffichage() {
        if (valeur == null) return "—";
        return String.format("%.2f", getValeurEffective());
    }
}