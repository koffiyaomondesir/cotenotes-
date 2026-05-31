package ci.cotenotes.cotenotes;

import ci.cotenotes.dao.EtudiantDao;
import ci.cotenotes.dao.EvaluationDao;
import ci.cotenotes.dao.NoteDao;
import ci.cotenotes.model.*;
import ci.cotenotes.service.MoyenneService;
import ci.cotenotes.service.ValidationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import java.net.URL;
import java.util.*;

import ci.cotenotes.export.ExportPdfService;
import ci.cotenotes.export.ExportExcelService;
import java.io.File;

public class NotesController implements Initializable {

    @FXML private Label              lblTitreNotes;
    @FXML private Label              lblSousTitreNotes;
    @FXML private TableView<Etudiant> tableNotes;

    private final EtudiantDao    etudiantDao    = new EtudiantDao();
    private final EvaluationDao  evaluationDao  = new EvaluationDao();
    private final NoteDao        noteDao        = new NoteDao();
    private final MoyenneService moyenneService = new MoyenneService();

    private CoursClasse          coursClasse;
    private List<Evaluation>     evaluations    = new ArrayList<>();
    // Map pour accéder rapidement aux notes : etudiantId_evaluationId → Note
    private Map<String, Note>    notesMap       = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    // ── Initialiser avec l'espace matière/classe ──────────────────────
    public void setCoursClasse(CoursClasse cc) {
        this.coursClasse = cc;
        lblTitreNotes.setText("Notes — " + cc.getLibelle());
        lblSousTitreNotes.setText(cc.getCoursNom() + " · " + cc.getClasseNom());
        chargerDonnees();
    }

    // ── Charger toutes les données ────────────────────────────────────
    private void chargerDonnees() {
        evaluations = evaluationDao.lireParCoursClasse(coursClasse.getId());
        List<Etudiant> etudiants =
            etudiantDao.lireParCoursClasse(coursClasse.getId());

        // Indexer les notes
        notesMap.clear();
        List<Note> toutesNotes = noteDao.lireParCours(coursClasse.getId());
        for (Note n : toutesNotes) {
            notesMap.put(n.getEtudiantId() + "_" + n.getEvaluationId(), n);
        }

        construireTableau(etudiants);
    }

    // ── Construire le tableau dynamique ───────────────────────────────
    private void construireTableau(List<Etudiant> etudiants) {
        tableNotes.getColumns().clear();
        tableNotes.setEditable(true);

        // Colonne Nom étudiant
        TableColumn<Etudiant, String> colNom = new TableColumn<>("Étudiant");
        colNom.setPrefWidth(180);
        colNom.setEditable(false);
        colNom.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getNomComplet()));
        tableNotes.getColumns().add(colNom);

        // Une colonne par évaluation
        for (Evaluation eval : evaluations) {
            final Evaluation evalFinal = eval;

            TableColumn<Etudiant, String> colEval =
                new TableColumn<>(eval.getNom() + " ×" + eval.getCoefficient());
            colEval.setPrefWidth(120);
            colEval.setEditable(true);

            // Affichage
            colEval.setCellValueFactory(data -> {
                String key = data.getValue().getId() + "_" + evalFinal.getId();
                Note note  = notesMap.get(key);
                if (note == null || note.getValeur() == null)
                    return new SimpleStringProperty("");
                return new SimpleStringProperty(
                    String.format("%.2f", note.getValeurEffective()));
            });

            // Cellule éditable — double-clic pour saisir
            colEval.setCellFactory(col -> new TableCell<Etudiant, String>() {
                private final TextField textField = new TextField();

                {
                    // Valider avec Entrée
                    textField.setOnAction(e -> commitEdit(textField.getText()));
                    // Annuler avec Echap
                    textField.setOnKeyPressed(e -> {
                        if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE)
                            cancelEdit();
                    });
                }

                @Override
                public void startEdit() {
                    super.startEdit();
                    String val = getItem();
                    textField.setText(val == null ? "" : val);
                    setGraphic(textField);
                    setText(null);
                    textField.requestFocus();
                    textField.selectAll();
                }

                @Override
                public void cancelEdit() {
                    super.cancelEdit();
                    setText(getItem());
                    setGraphic(null);
                }

                @Override
                public void commitEdit(String newVal) {
                    super.commitEdit(newVal);
                    setText(newVal);
                    setGraphic(null);
                }

                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setText(null); setGraphic(null); setStyle("");
                    } else if (isEditing()) {
                        textField.setText(item == null ? "" : item);
                        setText(null); setGraphic(textField);
                    } else {
                        setText(item == null || item.isEmpty() ? "—" : item);
                        setGraphic(null);
                        setStyle(item != null && !item.isEmpty()
                            ? "-fx-background-color: #E8F5E9;"
                            : "");
                    }
                }
            });

            // Sauvegarder la note après validation
            colEval.setOnEditCommit(event -> {
                Etudiant etudiant = event.getRowValue();
                String saisie     = event.getNewValue().trim();
                String key        = etudiant.getId() + "_" + evalFinal.getId();
                try {
                    Double valeur = ValidationService.parserNote(
                        saisie.isEmpty() ? null : saisie);
                    Note note = notesMap.getOrDefault(key,
                        new Note(null, etudiant.getId(), evalFinal.getId()));
                    note.setValeur(valeur);
                    note.setEtudiantId(etudiant.getId());
                    note.setEvaluationId(evalFinal.getId());
                    noteDao.sauvegarder(note);
                    notesMap.put(key, note);
                    tableNotes.refresh();
                } catch (IllegalArgumentException ex) {
                    new Alert(Alert.AlertType.WARNING,
                        ex.getMessage()).showAndWait();
                    tableNotes.refresh();
                }
            });

            tableNotes.getColumns().add(colEval);
        }

        // Colonne Moyenne (non éditable)
        TableColumn<Etudiant, String> colMoyenne = new TableColumn<>("Moyenne");
        colMoyenne.setPrefWidth(120);
        colMoyenne.setEditable(false);
        colMoyenne.setCellValueFactory(data -> {
            Etudiant e = data.getValue();
            List<Note> notes = notesMap.values().stream()
                .filter(n -> n.getEtudiantId() == e.getId())
                .collect(java.util.stream.Collectors.toList());
            if (evaluations.isEmpty())
                return new SimpleStringProperty("—");
            double moy = moyenneService.calculerMoyenne(evaluations, notes);
            return new SimpleStringProperty(
                String.format("%.2f / 20", moy) + "\n" +
                moyenneService.getMention(moy));
        });

        colMoyenne.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #EEF3FA;" +
                             "-fx-font-weight: bold;" +
                             "-fx-text-fill: #1F4E79;" +
                             "-fx-alignment: center;");
                }
            }
        });

        tableNotes.getColumns().add(colMoyenne);
        tableNotes.setItems(FXCollections.observableArrayList(etudiants));
    }

    // ── Ajouter une évaluation ────────────────────────────────────────
    @FXML
    private void ajouterEvaluation() {
        Dialog<Evaluation> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle évaluation");
        dialog.setHeaderText("Ajouter une évaluation");

        ButtonType btnOk =
            new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes()
            .addAll(btnOk, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid =
            new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField txtNom = new TextField();
        txtNom.setPromptText("Ex: Devoir 1, Interro Chap.3…");

        ComboBox<Evaluation.Type> cmbType =
            new ComboBox<>(FXCollections.observableArrayList(
                Evaluation.Type.values()));
        cmbType.setValue(Evaluation.Type.DEVOIR);

        TextField txtCoef = new TextField("1");
        txtCoef.setPromptText("Ex: 1, 2, 3…");

        grid.add(new Label("Nom *"),        0, 0);
        grid.add(txtNom,                    1, 0);
        grid.add(new Label("Type *"),       0, 1);
        grid.add(cmbType,                   1, 1);
        grid.add(new Label("Coefficient *"),0, 2);
        grid.add(txtCoef,                   1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnOk) {
                try {
                    String nom  = txtNom.getText().trim();
                    double coef = Double.parseDouble(
                        txtCoef.getText().trim().replace(",", "."));
                    if (nom.isEmpty() || coef <= 0) return null;
                    return new Evaluation(nom, cmbType.getValue(),
                        coef, coursClasse.getId());
                } catch (NumberFormatException e) { return null; }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(eval -> {
            evaluationDao.creer(eval);
            chargerDonnees();
        });
    }

    // ── Export PDF (placeholder) ──────────────────────────────────────
    @FXML
    private void exporterPdf() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Enregistrer le bulletin PDF");
        fc.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        fc.setInitialFileName(
            coursClasse.getCoursNom() + "_" + coursClasse.getClasseNom() + ".pdf");
        File fichier = fc.showSaveDialog(tableNotes.getScene().getWindow());
        if (fichier != null) {
            try {
                List<Etudiant> etudiants =
                    etudiantDao.lireParCoursClasse(coursClasse.getId());
                ExportPdfService.exporterBulletin(
                    fichier, coursClasse, etudiants, evaluations, notesMap);
                new Alert(Alert.AlertType.INFORMATION,
                    "PDF exporté avec succès !\n" + fichier.getAbsolutePath())
                    .showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                    "Erreur export PDF : " + e.getMessage()).showAndWait();
            }
        }
    }

    // ── Export Excel (placeholder) ────────────────────────────────────
    @FXML
    private void exporterExcel() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Enregistrer le relevé Excel");
        fc.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("Excel", "*.xlsx"));
        fc.setInitialFileName(
            coursClasse.getCoursNom() + "_" + coursClasse.getClasseNom() + ".xlsx");
        File fichier = fc.showSaveDialog(tableNotes.getScene().getWindow());
        if (fichier != null) {
            try {
                List<Etudiant> etudiants =
                    etudiantDao.lireParCoursClasse(coursClasse.getId());
                ExportExcelService.exporterNotes(
                    fichier, coursClasse, etudiants, evaluations, notesMap);
                new Alert(Alert.AlertType.INFORMATION,
                    "Excel exporté avec succès !\n" + fichier.getAbsolutePath())
                    .showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                    "Erreur export Excel : " + e.getMessage()).showAndWait();
            }
        }
    }

    // ── Fermer ────────────────────────────────────────────────────────
    @FXML
    private void fermer() {
        Stage stage = (Stage) tableNotes.getScene().getWindow();
        stage.close();
    }
}