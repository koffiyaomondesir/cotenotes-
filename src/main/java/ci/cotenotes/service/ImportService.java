package ci.cotenotes.service;

import ci.cotenotes.model.Etudiant;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class ImportService {

    public static List<Etudiant> importerDepuisExcel(
            File fichier, int coursClasseId) throws Exception {

        List<Etudiant> etudiants = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(fichier);
             Workbook workbook   = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // ── Étape 1 : Trouver la ligne d'en-tête ──────────────
            int ligneEntete = -1;
            int colNom      = -1;
            int colPrenom   = -1;

            for (Row row : sheet) {
                if (row == null) continue;
                for (int c = 0; c < row.getLastCellNum(); c++) {
                    Cell cell = row.getCell(c);
                    if (cell == null || cell.getCellType() != CellType.STRING) continue;
                    String val = normaliser(cell.getStringCellValue());
                    if (val.equals("nom") && colNom < 0) {
                        colNom = c;
                        ligneEntete = row.getRowNum();
                    }
                    if ((val.equals("prenom") || val.equals("prenoms"))
                            && colPrenom < 0) {
                        colPrenom = c;
                    }
                }
                if (colNom >= 0) break;
            }

            // ── Étape 2 : Détecter si c'est un export CôteNotes ───
            // Un export CôteNotes a "Notes —" dans la première cellule
            Row row0 = sheet.getRow(0);
            if (row0 != null) {
                Cell cell0 = row0.getCell(0);
                if (cell0 != null && cell0.getCellType() == CellType.STRING) {
                    String titre = cell0.getStringCellValue().trim();
                    if (titre.startsWith("Notes —") || titre.startsWith("Notes -")) {
                        throw new Exception(
                            "❌ Ce fichier est un export de notes CôteNotes.\n\n" +
                            "Pour importer une liste d'étudiants, utilisez\n" +
                            "un fichier Excel avec les colonnes :\n" +
                            "  Colonne A : Nom\n" +
                            "  Colonne B : Prénom");
                    }
                }
            }

            // ── Étape 3 : Si pas d'en-tête trouvé ─────────────────
            // On suppose col 0 = Nom, col 1 = Prénom
            // Et on saute les lignes dont la col 0 est un numéro
            if (colNom < 0) {
                colNom    = 0;
                colPrenom = 1;
                ligneEntete = -1;
            }

            // ── Étape 4 : Lire uniquement Nom + Prénom ─────────────
            for (int i = ligneEntete + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Ignorer les lignes dont la première cellule est un numéro
                Cell cellPremiere = row.getCell(0);
                if (cellPremiere != null
                        && cellPremiere.getCellType() == CellType.NUMERIC) {
                    // C'est un numéro de ligne → décaler la lecture
                    // Nom = col suivante (colNom ou 1)
                }

                // Lire nom — uniquement si c'est du texte
                String nom = "";
                Cell cellNom = row.getCell(colNom);
                if (cellNom != null && cellNom.getCellType() == CellType.STRING) {
                    nom = cellNom.getStringCellValue().trim();
                } else if (cellNom != null
                        && cellNom.getCellType() == CellType.NUMERIC) {
                    // Numéro en col A → nom est en col suivante
                    Cell cellNom2 = row.getCell(colNom + 1);
                    if (cellNom2 != null
                            && cellNom2.getCellType() == CellType.STRING) {
                        nom = cellNom2.getStringCellValue().trim();
                        // Prénom en col suivante
                        Cell cellPrenom2 = row.getCell(colNom + 2);
                        if (cellPrenom2 != null
                                && cellPrenom2.getCellType() == CellType.STRING) {
                            String prenom2 = cellPrenom2.getStringCellValue().trim();
                            if (!nom.isEmpty()) {
                                etudiants.add(new Etudiant(
                                    nom.toUpperCase(), prenom2, coursClasseId));
                            }
                        } else {
                            if (!nom.isEmpty()) {
                                etudiants.add(new Etudiant(
                                    nom.toUpperCase(), "", coursClasseId));
                            }
                        }
                        continue;
                    }
                    continue; // ligne numérique sans nom → ignorer
                }

                if (nom.isEmpty()) continue;

                // Lire prénom — uniquement si c'est du texte
                String prenom = "";
                if (colPrenom >= 0) {
                    Cell cellPrenom = row.getCell(colPrenom);
                    if (cellPrenom != null
                            && cellPrenom.getCellType() == CellType.STRING) {
                        prenom = cellPrenom.getStringCellValue().trim();
                    }
                    // Si la cellule prénom est numérique → c'est une note, on ignore
                }

                etudiants.add(new Etudiant(
                    nom.toUpperCase(), prenom, coursClasseId));
            }
        }
        return etudiants;
    }

    /** Normalise une chaîne : minuscules, sans accents ni espaces */
    private static String normaliser(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase()
            .replaceAll("[éèêë]", "e")
            .replaceAll("[àâä]", "a")
            .replaceAll("[ùûü]", "u")
            .replaceAll("[îï]", "i")
            .replaceAll("[ôö]", "o")
            .replaceAll("[^a-z]", "");
    }
}