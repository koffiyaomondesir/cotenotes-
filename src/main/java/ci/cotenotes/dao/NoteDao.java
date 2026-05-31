package ci.cotenotes.dao;

import ci.cotenotes.model.Note;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoteDao {

    public Note sauvegarder(Note note) {
        String sqlSelect = "SELECT id FROM note WHERE etudiant_id=? AND evaluation_id=?";
        try {
            PreparedStatement psSelect = DatabaseManager.getConnection()
                .prepareStatement(sqlSelect);
            psSelect.setInt(1, note.getEtudiantId());
            psSelect.setInt(2, note.getEvaluationId());
            ResultSet rs = psSelect.executeQuery();

            if (rs.next()) {
                int existingId = rs.getInt("id");
                note.setId(existingId);
                String sqlUpdate = "UPDATE note SET valeur=?, bonus_malus=? WHERE id=?";
                PreparedStatement psUpdate = DatabaseManager.getConnection()
                    .prepareStatement(sqlUpdate);
                if (note.getValeur() == null)
                    psUpdate.setNull(1, Types.REAL);
                else
                    psUpdate.setDouble(1, note.getValeur());
                psUpdate.setDouble(2, note.getBonusMalus());
                psUpdate.setInt(3, existingId);
                psUpdate.executeUpdate();
            } else {
                String sqlInsert = """
                    INSERT INTO note (valeur, bonus_malus, etudiant_id, evaluation_id)
                    VALUES (?, ?, ?, ?)
                """;
                PreparedStatement psInsert = DatabaseManager.getConnection()
                    .prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                if (note.getValeur() == null)
                    psInsert.setNull(1, Types.REAL);
                else
                    psInsert.setDouble(1, note.getValeur());
                psInsert.setDouble(2, note.getBonusMalus());
                psInsert.setInt(3, note.getEtudiantId());
                psInsert.setInt(4, note.getEvaluationId());
                psInsert.executeUpdate();
                ResultSet keys = psInsert.getGeneratedKeys();
                if (keys.next()) note.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            System.err.println("❌ NoteDao.sauvegarder : " + e.getMessage());
        }
        return note;
    }

    // ── Lire toutes les notes d'un espace cours_classe ───────────────
    public List<Note> lireParCours(int coursClasseId) {
        List<Note> liste = new ArrayList<>();
        String sql = """
            SELECT n.* FROM note n
            JOIN evaluation ev ON n.evaluation_id = ev.id
            WHERE ev.cours_classe_id = ?
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursClasseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Note n = new Note();
                n.setId(rs.getInt("id"));
                double val = rs.getDouble("valeur");
                n.setValeur(rs.wasNull() ? null : val);
                n.setBonusMalus(rs.getDouble("bonus_malus"));
                n.setEtudiantId(rs.getInt("etudiant_id"));
                n.setEvaluationId(rs.getInt("evaluation_id"));
                liste.add(n);
            }
        } catch (SQLException e) {
            System.err.println("❌ NoteDao.lireParCours : " + e.getMessage());
        }
        return liste;
    }

    // ── Lire les notes d'un étudiant ──────────────────────────────────
    public List<Note> lireParEtudiant(int etudiantId) {
        List<Note> liste = new ArrayList<>();
        String sql = "SELECT * FROM note WHERE etudiant_id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Note n = new Note();
                n.setId(rs.getInt("id"));
                double val = rs.getDouble("valeur");
                n.setValeur(rs.wasNull() ? null : val);
                n.setBonusMalus(rs.getDouble("bonus_malus"));
                n.setEtudiantId(rs.getInt("etudiant_id"));
                n.setEvaluationId(rs.getInt("evaluation_id"));
                liste.add(n);
            }
        } catch (SQLException e) {
            System.err.println("❌ NoteDao.lireParEtudiant : " + e.getMessage());
        }
        return liste;
    }

    public void supprimer(int etudiantId, int evaluationId) {
        String sql = "DELETE FROM note WHERE etudiant_id=? AND evaluation_id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ps.setInt(2, evaluationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ NoteDao.supprimer : " + e.getMessage());
        }
    }
}
