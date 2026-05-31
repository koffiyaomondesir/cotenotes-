package ci.cotenotes.dao;

import ci.cotenotes.model.Etudiant;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDao {

    public Etudiant creer(Etudiant etudiant) {
        String sql = """
            INSERT INTO etudiant (nom, prenom, cours_classe_id)
            VALUES (?, ?, ?)
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, etudiant.getNom());
            ps.setString(2, etudiant.getPrenom());
            ps.setInt(3, etudiant.getCoursClasseId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) etudiant.setId(keys.getInt(1));
        } catch (SQLException e) {
            System.err.println("❌ EtudiantDao.creer : " + e.getMessage());
        }
        return etudiant;
    }

    // ── Lire les étudiants d'un espace matière/classe ────────────────
    public List<Etudiant> lireParCoursClasse(int coursClasseId) {
        List<Etudiant> liste = new ArrayList<>();
        String sql = """
            SELECT * FROM etudiant
            WHERE cours_classe_id = ?
            ORDER BY nom, prenom
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursClasseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Etudiant e = new Etudiant();
                e.setId(rs.getInt("id"));
                e.setNom(rs.getString("nom"));
                e.setPrenom(rs.getString("prenom"));
                e.setCoursClasseId(rs.getInt("cours_classe_id"));
                liste.add(e);
            }
        } catch (SQLException e) {
            System.err.println("❌ EtudiantDao.lireParCoursClasse : " + e.getMessage());
        }
        return liste;
    }

    public void modifier(Etudiant etudiant) {
        String sql = "UPDATE etudiant SET nom=?, prenom=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, etudiant.getNom());
            ps.setString(2, etudiant.getPrenom());
            ps.setInt(3, etudiant.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ EtudiantDao.modifier : " + e.getMessage());
        }
    }

    public void supprimer(int id) {
        String sql = "DELETE FROM etudiant WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ EtudiantDao.supprimer : " + e.getMessage());
        }
    }

    public void importerListe(List<Etudiant> etudiants) {
        for (Etudiant e : etudiants) creer(e);
    }
}