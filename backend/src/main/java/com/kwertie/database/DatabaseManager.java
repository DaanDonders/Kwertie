package com.kwertie.database;

import org.postgresql.ds.PGSimpleDataSource;
import javax.sql.DataSource;

public class DatabaseManager {

    private static final String URL = "jdbc:postgresql://localhost:5432/kwertie_db";
    private static final String USER = "admin";
    private static final String PASSWORD = "admin";

    private static final PGSimpleDataSource dataSource = new PGSimpleDataSource();

    static {
        dataSource.setUrl(URL);
        dataSource.setUser(USER);
        dataSource.setPassword(PASSWORD);
    }

    public static DataSource getDataSource() {
        return dataSource;
    }
}
