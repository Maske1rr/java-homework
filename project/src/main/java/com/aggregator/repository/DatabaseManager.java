package com.aggregator.repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:vacancies.db";

    private Connection connection;

    public DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("База данных подключена: vacancies.db");
            createTables();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подключения к базе данных: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS vacancies (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    title          TEXT NOT NULL,
                    company        TEXT,
                    city           TEXT,
                    salary_from    INTEGER,
                    salary_to      INTEGER,
                    description    TEXT,
                    url            TEXT UNIQUE,
                    published_date TEXT,
                    source         TEXT
                )
                """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            stmt.execute("PRAGMA journal_mode=WAL");
        }
    }

    public synchronized void clearDatabase() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            deleteDatabaseFiles();
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка очистки базы данных: " + e.getMessage(), e);
        }
    }

    private void deleteDatabaseFiles() {
        deleteIfExists("vacancies.db");
        deleteIfExists("vacancies.db-wal");
        deleteIfExists("vacancies.db-shm");
    }

    private void deleteIfExists(String path) {
        File file = new File(path);
        if (file.exists() && !file.delete()) {
            throw new RuntimeException("Не удалось удалить файл базы данных: " + path);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("База данных закрыта");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка закрытия: " + e.getMessage());
        }
    }
}