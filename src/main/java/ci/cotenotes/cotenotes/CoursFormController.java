package ci.cotenotes.cotenotes;

import ci.cotenotes.dao.ClasseDao;
import ci.cotenotes.dao.CoursDao;
import ci.cotenotes.dao.CoursClasseDao;
import ci.cotenotes.model.Classe;
import ci.cotenotes.model.Cours;
import ci.cotenotes.model.CoursClasse;
import ci.cotenotes.service.ValidationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class CoursFormController implements Initializable {

    @FXML private Label            lblTitre;
    @FXML private TextField        txtNomCours;
    @FXML private TextField        txtVolumeHoraire;
    @FXML private ComboBox<Classe> cmbClasse;
    @FXML private Label            errNomCours;
    @FXML private Label            errClasse;

    private final ClasseDao      classeDao      = new ClasseDao();
    private final CoursDao       coursDao       = new CoursDao();
    private final CoursClasseDao coursClasseDao = new CoursClasseDao();

    private Cours coursAModifier = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        chargerClasses();
    }

    private void chargerClasses() {
        List<Classe> classes = classeDao.lireTout();
        cmbClasse.setItems(FXCollections.observableArrayList(classes));
    }

    public void setCours(Cours cours) {
        this.coursAModifier = cours;
        lblTitre.setText("Modifier la matière");
        txtNomCours.setText(cours.getNom());
        txtVolumeHoraire.setText(String.valueOf(cours.getVolumeHoraire()));
    }

    @FXML
    private void nouvelleClasse() {
        TextInputDialog d1 = new TextInputDialog();
        d1.setTitle("Nouvelle classe");
        d1.setHeaderText("Créer une nouvelle classe");
        d1.setContentText("Nom (ex: SIGL2) :");
        Optional<String> nom = d1.showAndWait();

        nom.ifPresent(n -> {
            if (!n.trim().isEmpty()) {
                TextInputDialog d2 = new TextInputDialog();
                d2.setTitle("Niveau");
                d2.setHeaderText("Niveau de la classe");
                d2.setContentText("Niveau (ex: Licence, Master…) :");
                Optional<String> niveau = d2.showAndWait();

                Classe c = new Classe(n.trim(), niveau.orElse("").trim());
                classeDao.creer(c);
                chargerClasses();

                cmbClasse.getItems().stream()
                    .filter(cl -> cl.getNom().equals(n.trim()))
                    .findFirst()
                    .ifPresent(cl -> cmbClasse.setValue(cl));
            }
        });
    }

    @FXML
    private void enregistrer() {
        errNomCours.setText("");
        errClasse.setText("");

        boolean valide = true;

        String nom = txtNomCours.getText();
        if (!ValidationService.champValide(nom)) {
            errNomCours.setText("⚠ Le nom de la matière est obligatoire.");
            valide = false;
        }

        Classe classe = cmbClasse.getValue();
        if (classe == null) {
            errClasse.setText("⚠ Veuillez sélectionner ou créer une classe.");
            valide = false;
        }

        if (!valide) return;

        int volume = 0;
        String volTexte = txtVolumeHoraire.getText().trim();
        if (!volTexte.isEmpty()) {
            try { volume = Integer.parseInt(volTexte); }
            catch (NumberFormatException e) { volume = 0; }
        }

        if (coursAModifier == null) {
            // Créer la matière
            Cours cours = new Cours(nom.trim(), volume);
            coursDao.creer(cours);

            // Assigner à la classe sélectionnée
            CoursClasse cc = new CoursClasse(cours.getId(), classe.getId());
            coursClasseDao.creer(cc);

            afficherSucces("Matière créée et assignée à " + classe.getNom() + " !");
        } else {
            // Modifier la matière existante
            coursAModifier.setNom(nom.trim());
            coursAModifier.setVolumeHoraire(volume);
            coursDao.modifier(coursAModifier);

            // Créer un nouvel espace si nécessaire
            CoursClasse cc = new CoursClasse(coursAModifier.getId(), classe.getId());
            coursClasseDao.creer(cc);

            afficherSucces("Matière modifiée et assignée à " + classe.getNom() + " !");
        }

        fermerFenetre();
    }

    @FXML
    private void annuler() { fermerFenetre(); }

    private void fermerFenetre() {
        Stage stage = (Stage) txtNomCours.getScene().getWindow();
        stage.close();
    }

    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}