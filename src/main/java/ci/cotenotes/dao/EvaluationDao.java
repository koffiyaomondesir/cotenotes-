package ci.cotenotes.dao;

import ci.cotenotes.model.Evaluation;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EvaluationDao {

    public Evaluation creer(Evaluation eval) {
        String sql = """
            INSERT INTO evaluation (nom, type, coefficient, cours_classe_id)
            VALUES (?, ?, ?, ?)
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, eval.getNom());
            ps.setString(2, eval.getType().getLibelle());
            ps.setDouble(3, eval.getCoefficient());
            ps.setInt(4, eval.getCoursClasseId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) eval.setId(keys.getInt(1));
        } catch (SQLException e) {
            System.err.println("❌ EvaluationDao.creer : " + e.getMessage());
        }
        return eval;
    }

    public List<Evaluation> lireParCoursClasse(int coursClasseId) {
        List<Evaluation> liste = new ArrayList<>();
        String sql = """
            SELECT * FROM evaluation
            WHERE cours_classe_id = ?
            ORDER BY id
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursClasseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Evaluation ev = new Evaluation();
                ev.setId(rs.getInt("id"));
                ev.setNom(rs.getString("nom"));
                ev.setType(Evaluation.Type.fromLibelle(rs.getString("type")));
                ev.setCoefficient(rs.getDouble("coefficient"));
                ev.setCoursClasseId(rs.getInt("cours_classe_id"));
                liste.add(ev);
            }
        } catch (SQLException e) {
            System.err.println("❌ EvaluationDao.lireParCoursClasse : " + e.getMessage());
        }
        return liste;
    }

    public void modifier(Evaluation eval) {
        String sql = """
            UPDATE evaluation
            SET nom=?, type=?, coefficient=?
            WHERE id=?
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, eval.getNom());
            ps.setString(2, eval.getType().getLibelle());
            ps.setDouble(3, eval.getCoefficient());
            ps.setInt(4, eval.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ EvaluationDao.modifier : " + e.getMessage());
        }
    }

    public void supprimer(int id) {
        String sql = "DELETE FROM evaluation WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ EvaluationDao.supprimer : " + e.getMessage());
        }
    }
}