package ci.cotenotes.export;

import ci.cotenotes.model.*;
import ci.cotenotes.service.MoyenneService;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExportPdfService {

    private static final DeviceRgb BLEU       = new DeviceRgb(31, 78, 121);
    private static final DeviceRgb BLEU_CLAIR = new DeviceRgb(46, 117, 182);
    private static final DeviceRgb BLEU_BG    = new DeviceRgb(238, 243, 250);
    private static final DeviceRgb GRIS       = new DeviceRgb(242, 242, 242);
    private static final DeviceRgb BLANC      = new DeviceRgb(255, 255, 255);
    private static final MoyenneService moyenneService = new MoyenneService();

    public static void exporterBulletin(
            File fichier,
            CoursClasse coursClasse,
            List<Etudiant> etudiants,
            List<Evaluation> evaluations,
            Map<String, Note> notesMap) throws Exception {

        PdfWriter   writer   = new PdfWriter(fichier.getAbsolutePath());
        PdfDocument pdf      = new PdfDocument(writer);
        Document    document = new Document(pdf);

        String date = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        // ── Titre ────────────────────────────────────────────────────
        document.add(new Paragraph("BULLETIN DE NOTES")
            .setFontSize(20).setBold()
            .setFontColor(BLEU)
            .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph(
            coursClasse.getCoursNom() + " — " + coursClasse.getClasseNom())
            .setFontSize(14).setFontColor(BLEU_CLAIR)
            .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph("Date : " + date)
            .setFontSize(10)
            .setFontColor(ColorConstants.GRAY)
            .setTextAlignment(TextAlignment.RIGHT));

        document.add(new Paragraph(" "));

        // ── Tableau ───────────────────────────────────────────────────
        int nbCols = evaluations.size() + 2;
        float[] colWidths = new float[nbCols];
        colWidths[0] = 3f;
        for (int i = 1; i <= evaluations.size(); i++) colWidths[i] = 1.5f;
        colWidths[nbCols - 1] = 2f;

        Table table = new Table(UnitValue.createPercentArray(colWidths))
            .useAllAvailableWidth();

        // En-têtes
        table.addHeaderCell(cellEntete("Étudiant"));
        for (Evaluation ev : evaluations) {
            table.addHeaderCell(cellEntete(ev.getNom() + " ×" + ev.getCoefficient()));
        }
        table.addHeaderCell(cellEntete("Moyenne / 20"));

        // Lignes
        boolean pair = false;
        for (Etudiant e : etudiants) {
            DeviceRgb bg = pair ? GRIS : BLANC;
            pair = !pair;

            table.addCell(cellDonnee(e.getNomComplet(), bg, false));

            List<Note> notesEtudiant = new ArrayList<>();
            for (Evaluation ev : evaluations) {
                String key  = e.getId() + "_" + ev.getId();
                Note   note = notesMap.get(key);
                String val  = (note == null || note.getValeur() == null)
                    ? "—" : String.format("%.2f", note.getValeurEffective());
                table.addCell(cellDonnee(val, bg, false));
                if (note != null && note.getValeur() != null)
                    notesEtudiant.add(note);
            }

            double moy     = moyenneService.calculerMoyenne(evaluations, notesEtudiant);
            String mention = moyenneService.getMention(moy);
            table.addCell(cellDonnee(
                String.format("%.2f", moy) + " — " + mention, BLEU_BG, true));
        }

        document.add(table);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Document généré par CôteNotes")
            .setFontSize(8)
            .setFontColor(ColorConstants.GRAY)
            .setTextAlignment(TextAlignment.CENTER));

        document.close();
    }

    private static Cell cellEntete(String texte) {
        return new Cell()
            .add(new Paragraph(texte)
                .setBold().setFontSize(9)
                .setFontColor(ColorConstants.WHITE))
            .setBackgroundColor(BLEU)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(6);
    }

    private static Cell cellDonnee(String texte, DeviceRgb bg, boolean gras) {
        Paragraph p = new Paragraph(texte).setFontSize(9);
        if (gras) p.setBold().setFontColor(BLEU);
        return new Cell().add(p)
            .setBackgroundColor(bg)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(5);
    }
}