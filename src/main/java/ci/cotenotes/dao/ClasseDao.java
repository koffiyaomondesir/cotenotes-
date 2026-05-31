package ci.cotenotes.dao;

import ci.cotenotes.model.Classe;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasseDao {

    // ── Créer une classe ─────────────────────────────────────────────
    public Classe creer(Classe classe) {
        String sql = "INSERT INTO classe (nom, niveau) VALUES (?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, classe.getNom());
            ps.setString(2, classe.getNiveau());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) classe.setId(keys.getInt(1));
        } catch (SQLException e) {
            System.err.println("❌ ClasseDao.creer : " + e.getMessage());
        }
        return classe;
    }

    // ── Lire toutes les classes ──────────────────────────────────────
    public List<Classe> lireTout() {
        List<Classe> liste = new ArrayList<>();
        String sql = "SELECT * FROM classe ORDER BY niveau, nom";
        try (Statement stmt = DatabaseManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Classe c = new Classe();
                c.setId(rs.getInt("id"));
                c.setNom(rs.getString("nom"));
                c.setNiveau(rs.getString("niveau"));
                liste.add(c);
            }
        } catch (SQLException e) {
            System.err.println("❌ ClasseDao.lireTout : " + e.getMessage());
        }
        return liste;
    }

    // ── Modifier une classe ──────────────────────────────────────────
    public void modifier(Classe classe) {
        String sql = "UPDATE classe SET nom=?, niveau=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, classe.getNom());
            ps.setString(2, classe.getNiveau());
            ps.setInt(3, classe.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ ClasseDao.modifier : " + e.getMessage());
        }
    }

    // ── Supprimer une classe ─────────────────────────────────────────
    public void supprimer(int id) {
        String sql = "DELETE FROM classe WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ ClasseDao.supprimer : " + e.getMessage());
        }
    }
}