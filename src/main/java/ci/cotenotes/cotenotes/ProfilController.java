package ci.cotenotes.cotenotes;

import ci.cotenotes.dao.EnseignantDao;
import ci.cotenotes.model.Enseignant;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class ProfilController implements Initializable {

    @FXML private Label     lblNomComplet;
    @FXML private Label     lblInitiales;
    @FXML private Label     lblEtablissement;
    @FXML private Label     lblMatiere;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtEtablissement;
    @FXML private TextField txtMatiere;

    private final EnseignantDao enseignantDao = new EnseignantDao();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        chargerProfil();

        // Mettre à jour l'aperçu en temps réel
        txtNom.textProperty().addListener((o, a, b) -> majApercu());
        txtPrenom.textProperty().addListener((o, a, b) -> majApercu());
        txtEtablissement.textProperty().addListener((o, a, b) -> majApercu());
        txtMatiere.textProperty().addListener((o, a, b) -> majApercu());
    }

    private void chargerProfil() {
        Enseignant e = enseignantDao.lire();
        if (e != null) {
            txtNom.setText(e.getNom() != null ? e.getNom() : "");
            txtPrenom.setText(e.getPrenom() != null ? e.getPrenom() : "");
            txtEmail.setText(e.getEmail() != null ? e.getEmail() : "");
            txtEtablissement.setText(
                e.getEtablissement() != null ? e.getEtablissement() : "");
            txtMatiere.setText(e.getMatiere() != null ? e.getMatiere() : "");
            majApercu();
        }
    }

    private void majApercu() {
        String prenom = txtPrenom.getText().trim();
        String nom    = txtNom.getText().trim().toUpperCase();
        String initP  = prenom.isEmpty() ? "" :
            String.valueOf(prenom.charAt(0)).toUpperCase();
        String initN  = nom.isEmpty() ? "" :
            String.valueOf(nom.charAt(0)).toUpperCase();

        lblInitiales.setText(initP + initN);
        lblNomComplet.setText(
            prenom.isEmpty() && nom.isEmpty() ? "Mon profil" : prenom + " " + nom);
        lblEtablissement.setText(
            txtEtablissement.getText().trim().isEmpty()
            ? "Établissement" : txtEtablissement.getText().trim());
        lblMatiere.setText(
            txtMatiere.getText().trim().isEmpty()
            ? "Matière enseignée" : txtMatiere.getText().trim());
    }

    @FXML
    private void enregistrer() {
        Enseignant e = new Enseignant();
        e.setNom(txtNom.getText().trim().toUpperCase());
        e.setPrenom(txtPrenom.getText().trim());
        e.setEmail(txtEmail.getText().trim());
        e.setEtablissement(txtEtablissement.getText().trim());
        e.setMatiere(txtMatiere.getText().trim());
        enseignantDao.sauvegarder(e);

        new Alert(Alert.AlertType.INFORMATION,
            "Profil enregistré avec succès !").showAndWait();
        fermer();
    }

    @FXML
    private void fermer() {
        Stage stage = (Stage) txtNom.getScene().getWindow();
        stage.close();
    }
}