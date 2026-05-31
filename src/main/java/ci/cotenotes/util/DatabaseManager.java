package ci.cotenotes.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:cotenotes.db";
    private static Connection connection = null;

    private DatabaseManager() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("✅ Connexion à la base de données établie.");
                creerTables();
            } catch (SQLException e) {
                System.err.println("❌ Erreur de connexion : " + e.getMessage());
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("✅ Connexion fermée.");
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la fermeture : " + e.getMessage());
            }
        }
    }

    // Alias pour compatibilité avec MainApp
    public static void fermer() {
        closeConnection();
    }

    private static void creerTables() {
        try (Statement stmt = connection.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS enseignant (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom           TEXT,
                    prenom        TEXT,
                    email         TEXT,
                    etablissement TEXT,
                    matiere       TEXT
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS cours (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom            TEXT    NOT NULL UNIQUE,
                    volume_horaire INTEGER DEFAULT 0,
                    formule_notes  TEXT    DEFAULT 'moyenne_ponderee'
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS classe (
                    id      INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom     TEXT    NOT NULL UNIQUE,
                    niveau  TEXT
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS cours_classe (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    cours_id  INTEGER NOT NULL,
                    classe_id INTEGER NOT NULL,
                    FOREIGN KEY (cours_id)  REFERENCES cours(id)  ON DELETE CASCADE,
                    FOREIGN KEY (classe_id) REFERENCES classe(id) ON DELETE CASCADE,
                    UNIQUE (cours_id, classe_id)
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS etudiant (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom             TEXT    NOT NULL,
                    prenom          TEXT    NOT NULL,
                    cours_classe_id INTEGER NOT NULL,
                    FOREIGN KEY (cours_classe_id)
                        REFERENCES cours_classe(id) ON DELETE CASCADE
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS evaluation (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom             TEXT    NOT NULL,
                    type            TEXT    NOT NULL DEFAULT 'Devoir',
                    coefficient     REAL    NOT NULL DEFAULT 1.0,
                    cours_classe_id INTEGER NOT NULL,
                    FOREIGN KEY (cours_classe_id)
                        REFERENCES cours_classe(id) ON DELETE CASCADE,
                    CHECK (coefficient > 0),
                    CHECK (type IN ('Devoir','Interrogation','Khôlle','Exposé','Examen'))
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS note (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    valeur        REAL,
                    bonus_malus   REAL    DEFAULT 0.0,
                    etudiant_id   INTEGER NOT NULL,
                    evaluation_id INTEGER NOT NULL,
                    FOREIGN KEY (etudiant_id)   REFERENCES etudiant(id)   ON DELETE CASCADE,
                    FOREIGN KEY (evaluation_id) REFERENCES evaluation(id) ON DELETE CASCADE,
                    UNIQUE (etudiant_id, evaluation_id),
                    CHECK (valeur IS NULL OR (valeur >= 0 AND valeur <= 20))
                );
            """);

            System.out.println("✅ Tables vérifiées/créées avec succès.");

        } catch (SQLException e) {
            System.err.println("❌ Erreur création tables : " + e.getMessage());
        }
    }
    public static void sauvegarderCopie() {
        try {
            java.nio.file.Path source = java.nio.file.Paths.get("cotenotes.db");
            if (!java.nio.file.Files.exists(source)) return;

            String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter
                    .ofPattern("yyyyMMdd_HHmmss"));

            java.nio.file.Path dossier =
                java.nio.file.Paths.get("backups");
            java.nio.file.Files.createDirectories(dossier);

            java.nio.file.Path dest =
                dossier.resolve("cotenotes_" + timestamp + ".db");
            java.nio.file.Files.copy(source, dest,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            System.out.println("✅ Sauvegarde créée : " + dest.getFileName());
        } catch (Exception e) {
            System.err.println("❌ Sauvegarde échouée : " + e.getMessage());
        }
    }
}