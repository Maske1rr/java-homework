package com.aggregator.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    // jdbc:sqlite: — это протокол. vacancies.db — имя файла базы.
    // SQLite создаст файл автоматически если его нет.
    private static final String DB_URL = "jdbc:sqlite:vacancies.db";

    private Connection connection;

    public DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("База данных подключена: vacancies.db");
            createTables();
        } catch (SQLException e) {
            // Если база не открылась — дальше работать невозможно
            throw new RuntimeException("Ошибка подключения к базе данных: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        // Текстовый блок Java 15+ — удобная многострочная строка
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
            // WAL-режим: позволяет читать и писать одновременно.
            // Нужен чтобы автообновление (отдельный поток) не конфликтовало с консолью.
            stmt.execute("PRAGMA journal_mode=WAL");
        }
    }

    // Остальные классы получают соединение через этот метод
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