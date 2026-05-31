package ci.cotenotes.model;

public class Enseignant {

    private int    id;
    private String nom;
    private String prenom;
    private String email;
    private String etablissement;
    private String matiere;

    public Enseignant() {}

    public int    getId()                      { return id; }
    public void   setId(int id)                { this.id = id; }

    public String getNom()                     { return nom; }
    public void   setNom(String nom)           { this.nom = nom; }

    public String getPrenom()                  { return prenom; }
    public void   setPrenom(String p)          { this.prenom = p; }

    public String getEmail()                   { return email; }
    public void   setEmail(String e)           { this.email = e; }

    public String getEtablissement()           { return etablissement; }
    public void   setEtablissement(String e)   { this.etablissement = e; }

    public String getMatiere()                 { return matiere; }
    public void   setMatiere(String m)         { this.matiere = m; }

    public String getNomComplet() {
        return (prenom != null ? prenom + " " : "") +
               (nom    != null ? nom.toUpperCase() : "");
    }
}