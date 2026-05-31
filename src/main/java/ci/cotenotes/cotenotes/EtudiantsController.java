package ci.cotenotes.cotenotes;

import ci.cotenotes.service.ImportService;
import ci.cotenotes.service.OcrService;
import ci.cotenotes.dao.EtudiantDao;
import ci.cotenotes.dao.EvaluationDao;
import ci.cotenotes.dao.NoteDao;
import ci.cotenotes.model.CoursClasse;
import ci.cotenotes.model.Etudiant;
import ci.cotenotes.model.Evaluation;
import ci.cotenotes.model.Note;
import ci.cotenotes.service.MoyenneService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class EtudiantsController implements Initializable {

    @FXML private Label                        lblTitreEspace;
    @FXML private Label                        lblSousTitre;
    @FXML private Label                        lblNbEtudiants;
    @FXML private TableView<Etudiant>          tableEtudiants;
    @FXML private TableColumn<Etudiant, String> colNumero;
    @FXML private TableColumn<Etudiant, String> colNom;
    @FXML private TableColumn<Etudiant, String> colPrenom;
    @FXML private TableColumn<Etudiant, String> colMoyenne;
    @FXML private TableColumn<Etudiant, String> colActions;

    private final EtudiantDao   etudiantDao   = new EtudiantDao();
    private final EvaluationDao evaluationDao = new EvaluationDao();
    private final NoteDao       noteDao       = new NoteDao();
    private final MoyenneService moyenneService = new MoyenneService();

    private CoursClasse coursClasse;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerTableau();
    }

    // ── Initialiser avec l'espace matière/classe ─────────────────────
    public void setCoursClasse(CoursClasse cc) {
        this.coursClasse = cc;
        lblTitreEspace.setText("Étudiants — " + cc.getLibelle());
        lblSousTitre.setText(cc.getCoursNom() + " · " + cc.getClasseNom());
        chargerEtudiants();
    }

    // ── Configurer les colonnes ───────────────────────────────────────
    private void configurerTableau() {

        // Numéro de ligne
        colNumero.setCellValueFactory(data -> {
            int index = tableEtudiants.getItems().indexOf(data.getValue()) + 1;
            return new SimpleStringProperty(String.valueOf(index));
        });

        colNom.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getNom()));

        colPrenom.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getPrenom()));

        // Moyenne calculée
        colMoyenne.setCellValueFactory(data -> {
            Etudiant e = data.getValue();
            if (coursClasse == null) return new SimpleStringProperty("—");
            List<Evaluation> evals = evaluationDao
                .lireParCoursClasse(coursClasse.getId());
            List<Note> notes = noteDao
                .lireParEtudiant(e.getId());
            double moy = moyenneService.calculerMoyenne(evals, notes);
            return new SimpleStringProperty(
                evals.isEmpty() ? "—" : String.format("%.2f / 20", moy));
        });

        // Colonne actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier  = new Button("✏ Modifier");
            private final Button btnSupprimer = new Button("🗑 Supprimer");
            private final javafx.scene.layout.HBox box =
                new javafx.scene.layout.HBox(6, btnModifier, btnSupprimer);

            {
                btnModifier.setStyle(
                    "-fx-background-color: #2E75B6; -fx-text-fill: white;" +
                    "-fx-font-size: 11px; -fx-padding: 4 10;" +
                    "-fx-background-radius: 4; -fx-cursor: hand;");
                btnSupprimer.setStyle(
                    "-fx-background-color: #C00000; -fx-text-fill: white;" +
                    "-fx-font-size: 11px; -fx-padding: 4 10;" +
                    "-fx-background-radius: 4; -fx-cursor: hand;");

                btnModifier.setOnAction(e -> {
                    Etudiant etudiant = getTableView().getItems().get(getIndex());
                    modifierEtudiant(etudiant);
                });
                btnSupprimer.setOnAction(e -> {
                    Etudiant etudiant = getTableView().getItems().get(getIndex());
                    supprimerEtudiant(etudiant);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    // ── Charger les étudiants ─────────────────────────────────────────
    private void chargerEtudiants() {
        if (coursClasse == null) return;
        List<Etudiant> liste = etudiantDao.lireParCoursClasse(coursClasse.getId());
        tableEtudiants.setItems(FXCollections.observableArrayList(liste));
        lblNbEtudiants.setText(liste.size() + " étudiant(s)");
    }

    // ── Ajouter manuellement ──────────────────────────────────────────
    @FXML
    private void ajouterEtudiant() {
        Dialog<Etudiant> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un étudiant");
        dialog.setHeaderText("Saisir les informations de l'étudiant");

        ButtonType btnOk = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField txtNom    = new TextField();
        TextField txtPrenom = new TextField();
        txtNom.setPromptText("Nom de famille");
        txtPrenom.setPromptText("Prénom");

        grid.add(new Label("Nom *"),    0, 0);
        grid.add(txtNom,                1, 0);
        grid.add(new Label("Prénom *"), 0, 1);
        grid.add(txtPrenom,             1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnOk) {
                String nom    = txtNom.getText().trim().toUpperCase();
                String prenom = txtPrenom.getText().trim();
                if (!nom.isEmpty() && !prenom.isEmpty()) {
                    return new Etudiant(nom, prenom, coursClasse.getId());
                }
            }
            return null;
        });

        Optional<Etudiant> result = dialog.showAndWait();
        result.ifPresent(etudiant -> {
            etudiantDao.creer(etudiant);
            chargerEtudiants();
        });
    }

    // ── Modifier un étudiant ──────────────────────────────────────────
    private void modifierEtudiant(Etudiant etudiant) {
        Dialog<Etudiant> dialog = new Dialog<>();
        dialog.setTitle("Modifier l'étudiant");
        dialog.setHeaderText("Modifier les informations");

        ButtonType btnOk = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField txtNom    = new TextField(etudiant.getNom());
        TextField txtPrenom = new TextField(etudiant.getPrenom());

        grid.add(new Label("Nom *"),    0, 0);
        grid.add(txtNom,                1, 0);
        grid.add(new Label("Prénom *"), 0, 1);
        grid.add(txtPrenom,             1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnOk) {
                etudiant.setNom(txtNom.getText().trim().toUpperCase());
                etudiant.setPrenom(txtPrenom.getText().trim());
                return etudiant;
            }
            return null;
        });

        Optional<Etudiant> result = dialog.showAndWait();
        result.ifPresent(e -> {
            etudiantDao.modifier(e);
            chargerEtudiants();
        });
    }

    // ── Supprimer un étudiant ─────────────────────────────────────────
    private void supprimerEtudiant(Etudiant etudiant) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer " + etudiant.getNomComplet() + " ?");
        confirm.setContentText(
            "⚠ Toutes les notes de cet étudiant seront supprimées.\n" +
            "Cette action est irréversible.");

        confirm.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.OK) {
                etudiantDao.supprimer(etudiant.getId());
                chargerEtudiants();
            }
        });
    }

    // ── Importer depuis Excel ─────────────────────────────────────────
    @FXML
    private void importerExcel() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Sélectionner un fichier Excel");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx"));
        File fichier = fc.showOpenDialog(tableEtudiants.getScene().getWindow());

        if (fichier != null) {
            try {
                List<Etudiant> etudiants =
                    ImportService.importerDepuisExcel(fichier, coursClasse.getId());
                etudiantDao.importerListe(etudiants);
                chargerEtudiants();
                new Alert(Alert.AlertType.INFORMATION,
                    etudiants.size() + " étudiant(s) importé(s) avec succès !")
                    .showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                    "Erreur lors de l'import : " + e.getMessage())
                    .showAndWait();
            }
        }
    }

    // ── Importer depuis photo (OCR) ───────────────────────────────────
    @FXML
    private void importerPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Sélectionner une photo de liste de classe");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.jpg","*.jpeg","*.png","*.bmp"));
        File fichier = fc.showOpenDialog(tableEtudiants.getScene().getWindow());

        if (fichier != null) {
            // Afficher un message d'attente
            Alert attente = new Alert(Alert.AlertType.INFORMATION);
            attente.setTitle("OCR en cours...");
            attente.setHeaderText("Analyse de l'image en cours");
            attente.setContentText("Veuillez patienter pendant la reconnaissance des noms...");
            attente.show();

            // Lancer OCR dans un thread séparé pour ne pas bloquer l'interface
            Thread thread = new Thread(() -> {
                try {
                    List<Etudiant> etudiants = OcrService.importerDepuisPhoto(
                        fichier, coursClasse.getId());

                    javafx.application.Platform.runLater(() -> {
                        attente.close();

                        if (etudiants.isEmpty()) {
                            new Alert(Alert.AlertType.WARNING,
                                "Aucun nom reconnu dans l'image.\n\n" +
                                "Conseils :\n" +
                                "• Photo bien éclairée et nette\n" +
                                "• Texte horizontal\n" +
                                "• Résolution suffisante (min 300 dpi)")
                                .showAndWait();
                            return;
                        }

                        // Afficher aperçu avant import
                        StringBuilder apercu = new StringBuilder();
                        apercu.append(etudiants.size()).append(" étudiant(s) reconnu(s) :\n\n");
                        int max = Math.min(etudiants.size(), 10);
                        for (int i = 0; i < max; i++) {
                            Etudiant e = etudiants.get(i);
                            apercu.append("• ").append(e.getNomComplet()).append("\n");
                        }
                        if (etudiants.size() > 10) {
                            apercu.append("... et ").append(etudiants.size() - 10)
                                  .append(" autres.");
                        }
                        apercu.append("\n\nConfirmer l'import ?");

                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Confirmer l'import OCR");
                        confirm.setHeaderText("Résultats de la reconnaissance");
                        confirm.setContentText(apercu.toString());

                        confirm.showAndWait().ifPresent(rep -> {
                            if (rep == ButtonType.OK) {
                                etudiantDao.importerListe(etudiants);
                                chargerEtudiants();
                                new Alert(Alert.AlertType.INFORMATION,
                                    etudiants.size() + " étudiant(s) importé(s) avec succès !")
                                    .showAndWait();
                            }
                        });
                    });

                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        attente.close();
                        new Alert(Alert.AlertType.ERROR,
                            "Erreur : " + e.getMessage()).showAndWait();
                    });
                }
            });
            thread.setDaemon(true);
            thread.start();
        }
    }

    // ── Fermer et retourner au dashboard ─────────────────────────────
    @FXML
    private void fermer() {
        Stage stage = (Stage) tableEtudiants.getScene().getWindow();
        stage.close();
    }
}