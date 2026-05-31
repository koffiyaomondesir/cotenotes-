package ci.cotenotes.export;

import ci.cotenotes.model.*;
import ci.cotenotes.service.MoyenneService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import java.io.File;
import java.io.FileOutputStream;
import java.util.*;

public class ExportExcelService {

    private static final MoyenneService moyenneService = new MoyenneService();

    public static void exporterNotes(
            File fichier,
            CoursClasse coursClasse,
            List<Etudiant> etudiants,
            List<Evaluation> evaluations,
            Map<String, Note> notesMap) throws Exception {

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet    sheet    = workbook.createSheet("Notes");

        // ── Styles ──────────────────────────────────────────────────
        XSSFCellStyle styleEntete = workbook.createCellStyle();
        styleEntete.setFillForegroundColor(new XSSFColor(
            new byte[]{(byte)31,(byte)78,(byte)121}, null));
        styleEntete.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleEntete.setAlignment(HorizontalAlignment.CENTER);
        styleEntete.setBorderBottom(BorderStyle.THIN);
        XSSFFont fontBlanc = workbook.createFont();
        fontBlanc.setColor(IndexedColors.WHITE.getIndex());
        fontBlanc.setBold(true);
        styleEntete.setFont(fontBlanc);

        XSSFCellStyle styleMoyenne = workbook.createCellStyle();
        styleMoyenne.setFillForegroundColor(new XSSFColor(
            new byte[]{(byte)238,(byte)243,(byte)250}, null));
        styleMoyenne.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleMoyenne.setAlignment(HorizontalAlignment.CENTER);
        XSSFFont fontBleu = workbook.createFont();
        fontBleu.setColor(new XSSFColor(
            new byte[]{(byte)31,(byte)78,(byte)121}, null));
        fontBleu.setBold(true);
        styleMoyenne.setFont(fontBleu);

        XSSFCellStyle styleNormal = workbook.createCellStyle();
        styleNormal.setAlignment(HorizontalAlignment.CENTER);

        XSSFCellStyle styleGris = workbook.createCellStyle();
        styleGris.setFillForegroundColor(new XSSFColor(
            new byte[]{(byte)242,(byte)242,(byte)242}, null));
        styleGris.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleGris.setAlignment(HorizontalAlignment.CENTER);

        // ── Titre ────────────────────────────────────────────────────
        Row rowTitre = sheet.createRow(0);
        org.apache.poi.ss.usermodel.Cell cellTitre = rowTitre.createCell(0);
        cellTitre.setCellValue(
            "Notes — " + coursClasse.getCoursNom() +
            " — " + coursClasse.getClasseNom());
        cellTitre.setCellStyle(styleEntete);
        sheet.addMergedRegion(new CellRangeAddress(
            0, 0, 0, evaluations.size() + 1));

        // ── En-tête colonnes ─────────────────────────────────────────
        Row rowHeader = sheet.createRow(1);
        org.apache.poi.ss.usermodel.Cell h0 = rowHeader.createCell(0);
        h0.setCellValue("Étudiant");
        h0.setCellStyle(styleEntete);

        for (int i = 0; i < evaluations.size(); i++) {
            Evaluation ev = evaluations.get(i);
            org.apache.poi.ss.usermodel.Cell hEv = rowHeader.createCell(i + 1);
            hEv.setCellValue(ev.getNom() + " ×" + ev.getCoefficient());
            hEv.setCellStyle(styleEntete);
        }

        org.apache.poi.ss.usermodel.Cell hMoy =
            rowHeader.createCell(evaluations.size() + 1);
        hMoy.setCellValue("Moyenne / 20");
        hMoy.setCellStyle(styleEntete);

        // ── Données ──────────────────────────────────────────────────
        for (int rowIdx = 0; rowIdx < etudiants.size(); rowIdx++) {
            Etudiant e   = etudiants.get(rowIdx);
            Row row      = sheet.createRow(rowIdx + 2);
            boolean pair = rowIdx % 2 == 0;

            org.apache.poi.ss.usermodel.Cell cNom = row.createCell(0);
            cNom.setCellValue(e.getNomComplet());
            cNom.setCellStyle(pair ? styleNormal : styleGris);

            List<Note> notes = new ArrayList<>();
            for (int i = 0; i < evaluations.size(); i++) {
                Evaluation ev  = evaluations.get(i);
                String     key = e.getId() + "_" + ev.getId();
                Note       note = notesMap.get(key);

                org.apache.poi.ss.usermodel.Cell cNote = row.createCell(i + 1);
                if (note != null && note.getValeur() != null) {
                    cNote.setCellValue(note.getValeurEffective());
                    notes.add(note);
                } else {
                    cNote.setCellValue("—");
                }
                cNote.setCellStyle(pair ? styleNormal : styleGris);
            }

            double moy = moyenneService.calculerMoyenne(evaluations, notes);
            org.apache.poi.ss.usermodel.Cell cMoy =
                row.createCell(evaluations.size() + 1);
            cMoy.setCellValue(Math.round(moy * 100.0) / 100.0);
            cMoy.setCellStyle(styleMoyenne);
        }

        // ── Largeurs colonnes ────────────────────────────────────────
        sheet.setColumnWidth(0, 6000);
        for (int i = 1; i <= evaluations.size() + 1; i++) {
            sheet.setColumnWidth(i, 4000);
        }

        // ── Sauvegarder ──────────────────────────────────────────────
        try (FileOutputStream fos = new FileOutputStream(fichier)) {
            workbook.write(fos);
        }
        workbook.close();
    }
}