package ci.cotenotes.dao;

import ci.cotenotes.model.CoursClasse;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursClasseDao {

    // ── Assigner un cours à une classe ───────────────────────────────
    public CoursClasse creer(CoursClasse cc) {
        String sql = """
            INSERT INTO cours_classe (cours_id, classe_id)
            VALUES (?, ?)
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cc.getCoursId());
            ps.setInt(2, cc.getClasseId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) cc.setId(keys.getInt(1));
        } catch (SQLException e) {
            System.err.println("❌ CoursClasseDao.creer : " + e.getMessage());
        }
        return cc;
    }

    // ── Lire tous les espaces avec infos jointes ─────────────────────
    public List<CoursClasse> lireTout() {
        List<CoursClasse> liste = new ArrayList<>();
        String sql = """
            SELECT cc.id, cc.cours_id, cc.classe_id,
                   c.nom  AS cours_nom,
                   cl.nom AS classe_nom,
                   cl.niveau AS classe_niveau,
                   (SELECT COUNT(*) FROM etudiant e
                    WHERE e.cours_classe_id = cc.id) AS nb_etudiants,
                   (SELECT COUNT(*) FROM evaluation ev
                    WHERE ev.cours_classe_id = cc.id) AS nb_evaluations
            FROM cours_classe cc
            JOIN cours  c  ON cc.cours_id  = c.id
            JOIN classe cl ON cc.classe_id = cl.id
            ORDER BY c.nom, cl.niveau, cl.nom
        """;
        try (Statement stmt = DatabaseManager.getConnection().createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CoursClasse cc = new CoursClasse();
                cc.setId(rs.getInt("id"));
                cc.setCoursId(rs.getInt("cours_id"));
                cc.setClasseId(rs.getInt("classe_id"));
                cc.setCoursNom(rs.getString("cours_nom"));
                cc.setClasseNom(rs.getString("classe_nom"));
                cc.setClasseNiveau(rs.getString("classe_niveau"));
                cc.setNbEtudiants(rs.getInt("nb_etudiants"));
                cc.setNbEvaluations(rs.getInt("nb_evaluations"));
                liste.add(cc);
            }
        } catch (SQLException e) {
            System.err.println("❌ CoursClasseDao.lireTout : " + e.getMessage());
        }
        return liste;
    }

    // ── Lire les espaces d'un cours précis ───────────────────────────
    public List<CoursClasse> lireParCours(int coursId) {
        List<CoursClasse> liste = new ArrayList<>();
        String sql = """
            SELECT cc.id, cc.cours_id, cc.classe_id,
                   c.nom AS cours_nom, cl.nom AS classe_nom, cl.niveau AS classe_niveau
            FROM cours_classe cc
            JOIN cours  c  ON cc.cours_id  = c.id
            JOIN classe cl ON cc.classe_id = cl.id
            WHERE cc.cours_id = ?
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CoursClasse cc = new CoursClasse();
                cc.setId(rs.getInt("id"));
                cc.setCoursId(rs.getInt("cours_id"));
                cc.setClasseId(rs.getInt("classe_id"));
                cc.setCoursNom(rs.getString("cours_nom"));
                cc.setClasseNom(rs.getString("classe_nom"));
                cc.setClasseNiveau(rs.getString("classe_niveau"));
                liste.add(cc);
            }
        } catch (SQLException e) {
            System.err.println("❌ CoursClasseDao.lireParCours : " + e.getMessage());
        }
        return liste;
    }

    // ── Supprimer un espace matière/classe ───────────────────────────
    public void supprimer(int id) {
        String sql = "DELETE FROM cours_classe WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ CoursClasseDao.supprimer : " + e.getMessage());
        }
    }
}