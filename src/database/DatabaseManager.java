package database;

import model.CandidateScore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;

public class DatabaseManager {

    private static final String DB_URL =
            "jdbc:sqlite:data/resume_screener.db";

    public void initializeDatabase() throws Exception {

        Files.createDirectories(Path.of("data"));

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);
             Statement statement = connection.createStatement()) {

            String sql = """
                    CREATE TABLE IF NOT EXISTS screening_results (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        resume_file TEXT NOT NULL,
                        mandatory_score REAL,
                        optional_bonus REAL,
                        final_score REAL,
                        justification TEXT,
                        screening_date DATETIME DEFAULT CURRENT_TIMESTAMP
                    )
                    """;

            statement.execute(sql);
        }
    }

    public void saveResult(CandidateScore result)
            throws SQLException {

        String sql = """
                INSERT INTO screening_results
                (resume_file, mandatory_score, optional_bonus,
                 final_score, justification)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, result.getFileName());
            statement.setDouble(2, result.getMandatoryScore());
            statement.setDouble(3, result.getOptionalBonus());
            statement.setDouble(4, result.getFinalScore());
            statement.setString(5, result.getJustification());

            statement.executeUpdate();
        }
    }
}