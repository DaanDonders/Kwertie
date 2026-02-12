package com.kwertie.repository;

import com.kwertie.database.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * MessageRepository
 *
 * Repository-laag:
 * - Verantwoordelijk voor communicatie met de database.
 * - Bevat SQL queries.
 * - Returnt ruwe data (of eenvoudige objecten) naar de hogere lagen.
 *
 * Belangrijk:
 * - Hier mag GEEN HTTP-logica staan.
 * - Deze class weet niets van Javalin of endpoints.
 * - Alleen database-interactie.
 */
public class MessageRepository {

    /**
     * Haalt de tekst van een bericht op basis van het ID.
     *
     * @param id Het ID van het bericht in de database.
     * @return De tekst uit de kolom 'text', of een fallback-bericht.
     */
    public String getMessageById(int id) {

        // SQL query met parameter-placeholder (?)
        // Dit voorkomt SQL-injection en maakt de query veilig.
        String sql = "SELECT text FROM messages WHERE id = ?";

        /*
         * try-with-resources:
         * - Zorgt ervoor dat Connection en PreparedStatement automatisch worden
         * gesloten.
         * - Voorkomt memory leaks en open database connecties.
         */
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Vult de eerste ? in de query met het meegegeven id
            stmt.setInt(1, id);

            /*
             * executeQuery():
             * - Wordt gebruikt bij SELECT statements.
             * - Geeft een ResultSet terug (een soort tabel in geheugen).
             */
            try (ResultSet rs = stmt.executeQuery()) {

                // rs.next() beweegt naar de eerste rij (als die bestaat)
                if (rs.next()) {

                    // Haalt de waarde op uit de kolom "text"
                    return rs.getString("text");

                } else {
                    // Geen rij gevonden met dit ID
                    return "No message found";
                }
            }

        } catch (SQLException e) {

            // Databasefouten worden hier afgehandeld
            e.printStackTrace();

            return "Error fetching message";
        }
    }
}
