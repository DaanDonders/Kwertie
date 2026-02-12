package com.kwertie.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseManager
 *
 * Verantwoordelijkheid:
 * - Centrale plek voor het maken van een database connectie.
 * - Verbergt de JDBC-configuratie voor de rest van de applicatie.
 *
 * Andere onderdelen (bijv. repositories) vragen hier een Connection op
 * en hoeven zelf niet te weten hoe de verbinding wordt opgezet.
 */
public class DatabaseManager {

    // JDBC connectiestring:
    // - localhost:1433 → SQL Server draait lokaal op poort 1433
    // - databaseName → naam van de database
    // - encrypt/trustServerCertificate → nodig voor lokale SQL Server configuratie
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=KwertieDB;encrypt=true;trustServerCertificate=true";

    // Inloggegevens voor SQL Server
    private static final String USER = "sa";
    private static final String PASSWORD = "YourStrong!Passw0rd";

    /**
     * Maakt en returnt een actieve database connectie.
     *
     * Werking:
     * - DriverManager gebruikt de URL + credentials om verbinding te maken.
     * - Bij succes wordt een Connection object teruggegeven.
     * - Bij falen wordt de applicatie direct gestopt.
     *
     * Waarom static?
     * - We hoeven geen instantie van DatabaseManager te maken.
     * - Deze class fungeert als utility/helper.
     */
    public static Connection getConnection() {
        try {
            // Probeert verbinding te maken met SQL Server
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Connected to DB successfully!");
            return conn;

        } catch (SQLException e) {

            // Als de database niet bereikbaar is, kan de backend niet functioneren
            System.err.println("Cannot connect to database. Exiting.");
            e.printStackTrace();

            // Stop de applicatie volledig
            System.exit(1);

            return null; // Technisch verplicht, maar wordt nooit bereikt
        }
    }
}
