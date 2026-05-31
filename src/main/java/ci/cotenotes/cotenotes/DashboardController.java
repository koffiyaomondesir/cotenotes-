package ci.cotenotes.cotenotes;
import javafx.scene.layout.BorderPane;
import ci.cotenotes.dao.ClasseDao;
import ci.cotenotes.dao.CoursDao;
import ci.cotenotes.dao.CoursClasseDao;
import ci.cotenotes.dao.EtudiantDao;
import ci.cotenotes.dao.EvaluationDao;
import ci.cotenotes.model.CoursClasse;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.scene.control.ChoiceDialog;
import ci.cotenotes.dao.EnseignantDao;
import ci.cotenotes.model.Enseignant;

public class DashboardController implements Initializable {

    // ── Labels statistiques ──────────────────────────────────────────
    @FXML private Label lblDate;
    @FXML private Label lblNomEnseignant;
    @FXML private Label lblNbClasses;
    @FXML private Label lblNbCours;
    @FXML private Label lblNbEtudiants;
    @FXML private Label lblNbEvaluations;

    // ── Tableau des espaces matière/classe ───────────────────────────
    @FXML private TableView<CoursClasse>              tableCours;
    @FXML private TableColumn<CoursClasse, String>    colNomCours;
    @FXML private TableColumn<CoursClasse, String>    colClasse;
    @FXML private TableColumn<CoursClasse, Integer>   colVolume;
    @FXML private TableColumn<CoursClasse, String>    colNbEtudiants;
    @FXML private TableColumn<CoursClasse, String>    colActions;
    @FXML private javafx.scene.image.ImageView logoView;
    // ── DAO ──────────────────────────────────────────────────────────
    private final ClasseDao      classeDao      = new ClasseDao();
    private final CoursDao       coursDao       = new CoursDao();
    private final CoursClasseDao coursClasseDao = new CoursClasseDao();
    private final EtudiantDao    etudiantDao    = new EtudiantDao();
    private final EvaluationDao  evaluationDao  = new EvaluationDao();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        afficherDate();
        configurerTableau();
        chargerStatistiques();
        chargerEspaces();
        chargerProfil();
     // Charger le logo
        try {
            java.io.InputStream is = getClass()
                .getResourceAsStream("/images/logo.jpeg");
            if (is != null) {
                logoView.setImage(new javafx.scene.image.Image(is));
            }
        } catch (Exception e) {
            System.out.println("Logo non trouvé — ignoré.");
        }
       
    }

    // ── Date du jour ─────────────────────────────────────────────────
    private void afficherDate() {
        String date = LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy",
            java.util.Locale.FRENCH));
        lblDate.setText(date.substring(0,1).toUpperCase() + date.substring(1));
    }

    // ── Configurer les colonnes ───────────────────────────────────────
    private void configurerTableau() {

        colNomCours.setCellValueFactory(new PropertyValueFactory<>("coursNom"));
        colClasse.setCellValueFactory(new PropertyValueFactory<>("classeNom"));

        // Colonne volume horaire — récupérée depuis le cours
        colVolume.setCellValueFactory(data -> {
            int vh = coursDao.lireTout().stream()
                .filter(c -> c.getId() == data.getValue().getCoursId())
                .findFirst()
                .map(c -> c.getVolumeHoraire())
                .orElse(0);
            return new javafx.beans.property.SimpleIntegerProperty(vh).asObject();
        });

        // Colonne étudiants
        colNbEtudiants.setCellValueFactory(data -> {
            int nb = data.getValue().getNbEtudiants();
            return new javafx.beans.property.SimpleStringProperty(nb + " élèves");
        });

        // Colonne actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Ouvrir →");
            {
                btn.setStyle(
                    "-fx-background-color: #2E75B6; -fx-text-fill: white;" +
                    "-fx-font-size: 11px; -fx-padding: 4 10;" +
                    "-fx-background-radius: 4; -fx-cursor: hand;");
                btn.setOnAction(e -> {
                    CoursClasse cc = getTableView().getItems().get(getIndex());
                    ouvrirEspace(cc);
                });
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    // ── Charger les statistiques ──────────────────────────────────────
    private void chargerStatistiques() {
        lblNbClasses.setText(String.valueOf(classeDao.lireTout().size()));
        lblNbCours.setText(String.valueOf(coursDao.lireTout().size()));

        List<CoursClasse> espaces = coursClasseDao.lireTout();
        int totalEtudiants = espaces.stream()
            .mapToInt(CoursClasse::getNbEtudiants).sum();
        int totalEvals = espaces.stream()
            .mapToInt(CoursClasse::getNbEvaluations).sum();

        lblNbEtudiants.setText(String.valueOf(totalEtudiants));
        lblNbEvaluations.setText(String.valueOf(totalEvals));
    }

    // ── Charger les espaces matière/classe ────────────────────────────
    private void chargerEspaces() {
        List<CoursClasse> espaces = coursClasseDao.lireTout();
        tableCours.setItems(FXCollections.observableArrayList(espaces));
    }

    // ── Navigation ────────────────────────────────────────────────────
    @FXML private void afficherDashboard() {
        chargerStatistiques();
        chargerEspaces();
    }

    @FXML private void afficherCours() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/CoursForm.fxml"));
            VBox root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Nouvelle matière");
            stage.setScene(new Scene(root, 500, 420));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
            chargerStatistiques();
            chargerEspaces();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void afficherEtudiants() {
        List<CoursClasse> espaces = coursClasseDao.lireTout();
        if (espaces.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                "Aucun cours créé. Créez d'abord un cours avec '+ Nouveau cours'.")
                .showAndWait();
            return;
        }
        if (espaces.size() == 1) {
            ouvrirEtudiantsEspace(espaces.get(0));
        } else {
            // Demander quel espace ouvrir
            ChoiceDialog<CoursClasse> dialog =
                new ChoiceDialog<>(espaces.get(0), espaces);
            dialog.setTitle("Choisir un cours");
            dialog.setHeaderText("Gérer les étudiants de quel cours ?");
            dialog.setContentText("Cours :");
            dialog.showAndWait().ifPresent(cc -> ouvrirEtudiantsEspace(cc));
        }
    }

    @FXML
    private void afficherNotes() {
        List<CoursClasse> espaces = coursClasseDao.lireTout();
        if (espaces.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                "Aucun cours créé. Créez d'abord un cours avec '+ Nouveau cours'.")
                .showAndWait();
            return;
        }
        if (espaces.size() == 1) {
            ouvrirNotesEspace(espaces.get(0));
        } else {
            ChoiceDialog<CoursClasse> dialog =
                new ChoiceDialog<>(espaces.get(0), espaces);
            dialog.setTitle("Choisir un cours");
            dialog.setHeaderText("Saisir les notes de quel cours ?");
            dialog.setContentText("Cours :");
            dialog.showAndWait().ifPresent(cc -> ouvrirNotesEspace(cc));
        }
    }

    private void ouvrirEtudiantsEspace(CoursClasse cc) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Etudiants.fxml"));
            BorderPane root = loader.load();
            EtudiantsController ctrl = loader.getController();
            ctrl.setCoursClasse(cc);
            Stage stage = new Stage();
            stage.setTitle("Étudiants — " + cc.getLibelle());
            stage.setScene(new Scene(root, 900, 600));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
            chargerStatistiques();
            chargerEspaces();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void ouvrirNotesEspace(CoursClasse cc) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Notes.fxml"));
            BorderPane root = loader.load();
            NotesController ctrl = loader.getController();
            ctrl.setCoursClasse(cc);
            Stage stage = new Stage();
            stage.setTitle("Notes — " + cc.getLibelle());
            stage.setScene(new Scene(root, 1000, 650));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
            chargerStatistiques();
            chargerEspaces();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Nouveau cours : ouvre d'abord la création de matière ─────────
    @FXML
    private void nouveauCours() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/CoursForm.fxml"));
            VBox root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Nouvelle matière");
            stage.setScene(new Scene(root, 500, 420));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
            chargerStatistiques();
            chargerEspaces();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Ouvrir un espace matière/classe ───────────────────────────────
    private void ouvrirEspace(CoursClasse cc) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Notes.fxml"));
            BorderPane root = loader.load();
            NotesController ctrl = loader.getController();
            ctrl.setCoursClasse(cc);
            Stage stage = new Stage();
            stage.setTitle("Notes — " + cc.getLibelle());
            stage.setScene(new Scene(root, 1000, 650));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
            chargerStatistiques();
            chargerEspaces();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
 // ── Charger le nom de l'enseignant dans la sidebar ───────────────
    private void chargerProfil() {
        Enseignant e = new EnseignantDao().lire();
        if (e != null && e.getNom() != null) {
            lblNomEnseignant.setText(e.getNomComplet());
        }
    }

    // ── Ouvrir l'écran profil ─────────────────────────────────────────
    @FXML
    private void ouvrirProfil() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Profil.fxml"));
            BorderPane root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Mon profil");
            stage.setScene(new Scene(root, 600, 580));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
            chargerProfil();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
