package ci.cotenotes.dao;

import ci.cotenotes.model.Enseignant;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;

public class EnseignantDao {

    // Récupère le profil (il n'y en a qu'un)
    public Enseignant lire() {
        String sql = "SELECT * FROM enseignant LIMIT 1";
        try (Statement stmt = DatabaseManager.getConnection().createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            if (rs.next()) {
                Enseignant e = new Enseignant();
                e.setId(rs.getInt("id"));
                e.setNom(rs.getString("nom"));
                e.setPrenom(rs.getString("prenom"));
                e.setEmail(rs.getString("email"));
                e.setEtablissement(rs.getString("etablissement"));
                e.setMatiere(rs.getString("matiere"));
                return e;
            }
        } catch (SQLException e) {
            System.err.println("❌ EnseignantDao.lire : " + e.getMessage());
        }
        return null;
    }

    // Sauvegarde le profil (insert ou update)
    public void sauvegarder(Enseignant enseignant) {
        Enseignant existant = lire();
        if (existant == null) {
            String sql = """
                INSERT INTO enseignant
                (nom, prenom, email, etablissement, matiere)
                VALUES (?, ?, ?, ?, ?)
            """;
            try (PreparedStatement ps = DatabaseManager.getConnection()
                    .prepareStatement(sql)) {
                ps.setString(1, enseignant.getNom());
                ps.setString(2, enseignant.getPrenom());
                ps.setString(3, enseignant.getEmail());
                ps.setString(4, enseignant.getEtablissement());
                ps.setString(5, enseignant.getMatiere());
                ps.executeUpdate();
            } catch (SQLException e) {
                System.err.println("❌ EnseignantDao.insert : " + e.getMessage());
            }
        } else {
            String sql = """
                UPDATE enseignant
                SET nom=?, prenom=?, email=?, etablissement=?, matiere=?
                WHERE id=?
            """;
            try (PreparedStatement ps = DatabaseManager.getConnection()
                    .prepareStatement(sql)) {
                ps.setString(1, enseignant.getNom());
                ps.setString(2, enseignant.getPrenom());
                ps.setString(3, enseignant.getEmail());
                ps.setString(4, enseignant.getEtablissement());
                ps.setString(5, enseignant.getMatiere());
                ps.setInt(6, existant.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                System.err.println("❌ EnseignantDao.update : " + e.getMessage());
            }
        }
    }
}