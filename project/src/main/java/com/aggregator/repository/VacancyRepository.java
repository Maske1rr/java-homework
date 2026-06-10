package com.aggregator.repository;

import com.aggregator.model.Vacancy;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class VacancyRepository {

    private final DatabaseManager databaseManager;
    private Connection connection;

    public VacancyRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
        this.connection = databaseManager.getConnection();
    }

    public int save(Vacancy vacancy) {
        String sql = """
                INSERT OR IGNORE INTO vacancies
                (title, company, city, salary_from, salary_to, description, url, published_date, source)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, vacancy.getTitle());
            stmt.setString(2, vacancy.getCompany());
            stmt.setString(3, vacancy.getCity());
            stmt.setObject(4, vacancy.getSalaryFrom());
            stmt.setObject(5, vacancy.getSalaryTo());
            stmt.setString(6, vacancy.getDescription());
            stmt.setString(7, vacancy.getUrl());
            stmt.setString(8, vacancy.getPublishedDate() != null
                    ? vacancy.getPublishedDate().toString() : null);
            stmt.setString(9, vacancy.getSource());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
            return 0;
        }
    }

    public List<Vacancy> findAll() {
        return runQuery("SELECT * FROM vacancies ORDER BY published_date DESC");
    }

    public List<Vacancy> findByKeyword(String keyword) {
        String sql = """
                SELECT * FROM vacancies
                WHERE LOWER(title) LIKE ? OR LOWER(description) LIKE ?
                ORDER BY published_date DESC
                """;
        List<Vacancy> result = new ArrayList<>();
        String pattern = "%" + keyword.toLowerCase() + "%";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return result;
    }

    public List<Vacancy> findBySource(String source) {
        String sql = "SELECT * FROM vacancies WHERE source = ? ORDER BY published_date DESC";
        List<Vacancy> result = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, source);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка фильтрации по источнику: " + e.getMessage());
        }
        return result;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM vacancies";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Ошибка подсчёта: " + e.getMessage());
            return 0;
        }
    }

    public void clearDatabase() {
        databaseManager.clearDatabase();
        connection = databaseManager.getConnection();
    }

    private List<Vacancy> runQuery(String sql) {
        List<Vacancy> result = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Ошибка запроса: " + e.getMessage());
        }
        return result;
    }

    private Vacancy mapRow(ResultSet rs) throws SQLException {
        Vacancy v = new Vacancy();
        v.setId(rs.getLong("id"));
        v.setTitle(rs.getString("title"));
        v.setCompany(rs.getString("company"));
        v.setCity(rs.getString("city"));

        int salaryFrom = rs.getInt("salary_from");
        v.setSalaryFrom(rs.wasNull() ? null : salaryFrom);

        int salaryTo = rs.getInt("salary_to");
        v.setSalaryTo(rs.wasNull() ? null : salaryTo);

        v.setDescription(rs.getString("description"));
        v.setUrl(rs.getString("url"));

        String dateStr = rs.getString("published_date");
        v.setPublishedDate(dateStr != null ? LocalDate.parse(dateStr) : null);

        v.setSource(rs.getString("source"));
        return v;
    }
}