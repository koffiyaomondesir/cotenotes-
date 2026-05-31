package ci.cotenotes.model;

public class Classe {

    private int    id;
    private String nom;
    private String niveau;

    public Classe() {}

    public Classe(String nom, String niveau) {
        this.nom    = nom;
        this.niveau = niveau;
    }

    public int    getId()             { return id; }
    public void   setId(int id)       { this.id = id; }

    public String getNom()            { return nom; }
    public void   setNom(String nom)  { this.nom = nom; }

    public String getNiveau()         { return niveau; }
    public void   setNiveau(String n) { this.niveau = n; }

    @Override
    public String toString() {
        return niveau != null ? niveau + " — " + nom : nom;
    }
}