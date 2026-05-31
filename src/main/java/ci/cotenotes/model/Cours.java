package ci.cotenotes.model;

/**
 * Cours = une matière (ex: Mathématiques)
 * Créée une seule fois, assignée ensuite à plusieurs classes.
 */
public class Cours {

    private int    id;
    private String nom;
    private int    volumeHoraire;
    private String formuleNotes;

    public Cours() { this.formuleNotes = "moyenne_ponderee"; }

    public Cours(String nom, int volumeHoraire) {
        this.nom           = nom;
        this.volumeHoraire = volumeHoraire;
        this.formuleNotes  = "moyenne_ponderee";
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public String getNom()                   { return nom; }
    public void   setNom(String nom)         { this.nom = nom; }

    public int    getVolumeHoraire()         { return volumeHoraire; }
    public void   setVolumeHoraire(int vh)   { this.volumeHoraire = vh; }

    public String getFormuleNotes()          { return formuleNotes; }
    public void   setFormuleNotes(String f)  { this.formuleNotes = f; }

    @Override
    public String toString() { return nom; }
}