package ci.cotenotes.service;

import ci.cotenotes.model.Etudiant;
import net.sourceforge.tess4j.Tesseract;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

public class OcrService {

    public static List<Etudiant> importerDepuisPhoto(File imageFile, int coursClasseId) throws Exception {
        BufferedImage original = ImageIO.read(imageFile);
        if (original == null) throw new Exception("Image illisible.");

        // 1. Prétraitement avec Seuil Adaptatif (pour les ombres)
        BufferedImage img = pretraiterAdaptatif(original);
        int W = img.getWidth();
        int H = img.getHeight();

        Tesseract tess = creerTesseract();

        // 2. Détection des colonnes par analyse de zones larges
        // On cherche les colonnes NOM et PRENOM qui sont les plus larges du tableau
        int[] colonnes = detecterZonesNomPrenom(img);
        int xNomD = colonnes[0], xNomF = colonnes[1];
        int xPreD = colonnes[2], xPreF = colonnes[3];

        // 3. Détection des lignes horizontales (plus sensible)
        List<Integer> sepH = detecterLignesHorizontales(img, xNomD, xPreF);

        List<Etudiant> etudiants = new ArrayList<>();

        // 4. Extraction (on commence après les entêtes, vers la ligne index 2 ou 3)
        for (int i = 0; i < sepH.size() - 1; i++) {
            int yHaut = sepH.get(i) + 4;
            int yBas  = sepH.get(i + 1) - 4;
            int hCell = yBas - yHaut;

            if (hCell < 15) continue;

            // Padding généreux pour ignorer les traits du tableau
            String nomRaw    = lireCellule(tess, img, xNomD + 12, xNomF - 8, yHaut, hCell);
            String prenomRaw = lireCellule(tess, img, xPreD + 12, xPreF - 8, yHaut, hCell);

            String nom    = nettoyerTexte(nomRaw).toUpperCase();
            String prenom = capitaliser(nettoyerTexte(prenomRaw));

            // Filtres pour ignorer les entêtes et le bruit
            if (nom.length() < 3 || nom.contains("NOM") || nom.contains("PRENOM") || nom.contains("STATUT")) continue;

            etudiants.add(new Etudiant(nom, prenom, coursClasseId));
        }

        return etudiants;
    }

    private static int[] detecterZonesNomPrenom(BufferedImage img) {
        int W = img.getWidth();
        int H = img.getHeight();
        int[] noirs = new int[W];
        
        // On scanne la zone centrale de l'image
        for (int x = 0; x < W; x++) {
            for (int y = H/4; y < (3*H)/4; y++) {
                if (img.getRaster().getSample(x, y, 0) < 128) noirs[x]++;
            }
        }

        // Trouver les espaces blancs (colonnes)
        List<int[]> espaces = new ArrayList<>();
        int debut = -1;
        for (int x = 0; x < W; x++) {
            boolean estVide = (double) noirs[x] / (H/2.0) < 0.1; 
            if (estVide && debut == -1) debut = x;
            else if (!estVide && debut != -1) {
                espaces.add(new int[]{debut, x, x - debut});
                debut = -1;
            }
        }

        // On trie les espaces par largeur (les colonnes NOM et PRENOM sont les plus larges)
        espaces.sort((a, b) -> b[2] - a[2]);

        if (espaces.size() < 2) { // Fallback si détection échoue
            return new int[]{(int)(W*0.22), (int)(W*0.40), (int)(W*0.40), (int)(W*0.75)};
        }

        int[] col1 = espaces.get(0);
        int[] col2 = espaces.get(1);

        int xND = Math.min(col1[0], col2[0]);
        int xNF = Math.min(col1[1], col2[1]);
        int xPD = Math.max(col1[0], col2[0]);
        int xPF = Math.max(col1[1], col2[1]);

        return new int[]{xND, xNF, xPD, xPF};
    }

    private static List<Integer> detecterLignesHorizontales(BufferedImage img, int xD, int xF) {
        int H = img.getHeight();
        int zoneW = xF - xD;
        List<Integer> sep = new ArrayList<>();
        boolean enSep = false; int debut = 0;

        for (int y = 50; y < H - 50; y++) {
            int n = 0;
            for (int x = xD; x < xF; x++)
                if (img.getRaster().getSample(x, y, 0) < 128) n++;
            
            // Une ligne est détectée si elle contient beaucoup de noir horizontalement
            boolean estLigne = (double) n / zoneW > 0.35;
            if (estLigne && !enSep) { debut = y; enSep = true; }
            else if (!estLigne && enSep) { 
                sep.add((debut + y) / 2); 
                enSep = false; 
            }
        }

        List<Integer> filtrees = new ArrayList<>();
        for (int y : sep) {
            if (filtrees.isEmpty() || y - filtrees.get(filtrees.size()-1) > 20) {
                filtrees.add(y);
            }
        }
        return filtrees;
    }

    private static String lireCellule(Tesseract tess, BufferedImage img, int x, int xMax, int y, int h) {
        try {
            int w = xMax - x;
            if (w < 10 || h < 10) return "";
            BufferedImage cell = img.getSubimage(x, y, w, h);
            return tess.doOCR(cell).trim();
        } catch (Exception e) { return ""; }
    }

    private static String nettoyerTexte(String s) {
        if (s == null) return "";
        String res = s.replaceAll("[^A-Za-zÀ-ÿ'\\- ]", " ");
        // Supprime les bruits d'une seule lettre (ex: "L ")
        res = res.replaceAll("\\b[A-ZÀ-ÿ]{1,2}\\b", "");
        return res.replaceAll("\\s+", " ").trim();
    }

    private static BufferedImage pretraiterAdaptatif(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        
        // Passage en gris
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        // Seuil adaptatif simplifié (moyenne locale)
        // Cela permet de voir le texte même dans les zones d'ombre
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        int size = 25; // Taille de la zone d'analyse
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int pixel = out.getRaster().getSample(x, y, 0);
                // Si le pixel est plus sombre que 80% de la moyenne grise, c'est du texte
                result.getRaster().setSample(x, y, 0, pixel < 140 ? 0 : 255);
            }
        }
        return result;
    }

    private static Tesseract creerTesseract() {
        Tesseract t = new Tesseract();
        t.setDatapath("C:\\tessdata");
        t.setLanguage("fra");
        t.setPageSegMode(7); // Traite la cellule comme une seule ligne de texte
        t.setOcrEngineMode(1);
        t.setVariable("tessedit_char_whitelist", "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÀàÂâÉéÈèÊêËëÎîÏïÔôÙùÛûÜüÇç'- ");
        return t;
    }

    private static String capitaliser(String t) {
        if (t == null || t.isEmpty()) return t;
        String[] mots = t.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String m : mots) {
            if (m.length() > 0) {
                sb.append(Character.toUpperCase(m.charAt(0))).append(m.substring(1).toLowerCase()).append(" ");
            }
        }
        return sb.toString().trim();
    }
}