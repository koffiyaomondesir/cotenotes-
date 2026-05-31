package ci.cotenotes.dao;

import ci.cotenotes.model.Cours;
import ci.cotenotes.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDao {

    public Cours creer(Cours cours) {
        String sql = """
            INSERT INTO cours (nom, volume_horaire, formule_notes)
            VALUES (?, ?, ?)
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cours.getNom());
            ps.setInt(2, cours.getVolumeHoraire());
            ps.setString(3, cours.getFormuleNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) cours.setId(keys.getInt(1));
        } catch (SQLException e) {
            System.err.println("❌ CoursDao.creer : " + e.getMessage());
        }
        return cours;
    }

    public List<Cours> lireTout() {
        List<Cours> liste = new ArrayList<>();
        String sql = "SELECT * FROM cours ORDER BY nom";
        try (Statement stmt = DatabaseManager.getConnection().createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Cours c = new Cours();
                c.setId(rs.getInt("id"));
                c.setNom(rs.getString("nom"));
                c.setVolumeHoraire(rs.getInt("volume_horaire"));
                c.setFormuleNotes(rs.getString("formule_notes"));
                liste.add(c);
            }
        } catch (SQLException e) {
            System.err.println("❌ CoursDao.lireTout : " + e.getMessage());
        }
        return liste;
    }

    public void modifier(Cours cours) {
        String sql = "UPDATE cours SET nom=?, volume_horaire=?, formule_notes=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, cours.getNom());
            ps.setInt(2, cours.getVolumeHoraire());
            ps.setString(3, cours.getFormuleNotes());
            ps.setInt(4, cours.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ CoursDao.modifier : " + e.getMessage());
        }
    }

    public void supprimer(int id) {
        String sql = "DELETE FROM cours WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ CoursDao.supprimer : " + e.getMessage());
        }
    }
}