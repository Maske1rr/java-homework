package com.aggregator.export;

import com.aggregator.model.Vacancy;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportService {
    public String exportToCsv(List<Vacancy> vacancies, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("ID,Название,Компания,Город,Зарплата от,Зарплата до,URL,Дата,Источник");
            writer.newLine();

            for (Vacancy v : vacancies) {
                String line = String.join(",",
                        safe(String.valueOf(v.getId())),
                        safe(v.getTitle()),
                        safe(v.getCompany()),
                        safe(v.getCity()),
                        v.getSalaryFrom() != null ? v.getSalaryFrom().toString() : "",
                        v.getSalaryTo()   != null ? v.getSalaryTo().toString()   : "",
                        safe(v.getUrl()),
                        v.getPublishedDate() != null ? v.getPublishedDate().toString() : "",
                        safe(v.getSource())
                );
                writer.write(line);
                writer.newLine();
            }

            System.out.println("CSV сохранён: " + filename);
            return filename;
        } catch (IOException e) {
            System.err.println("Ошибка CSV экспорта: " + e.getMessage());
            return null;
        }
    }

    public String exportToJson(List<Vacancy> vacancies, String filename) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < vacancies.size(); i++) {
            sb.append(toJsonObject(vacancies.get(i)));
            if (i < vacancies.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(sb.toString());
            System.out.println("JSON сохранён: " + filename);
            return filename;
        } catch (IOException e) {
            System.err.println("Ошибка JSON экспорта: " + e.getMessage());
            return null;
        }
    }

    private String toJsonObject(Vacancy v) {
        return String.format(
            """
              {
                "id": %d,
                "title": "%s",
                "company": "%s",
                "city": "%s",
                "salaryFrom": %s,
                "salaryTo": %s,
                "url": "%s",
                "publishedDate": "%s",
                "source": "%s"
              }""",
            v.getId() != null ? v.getId() : 0,
            escapeJson(v.getTitle()),
            escapeJson(v.getCompany()),
            escapeJson(v.getCity()),
            v.getSalaryFrom() != null ? v.getSalaryFrom().toString() : "null",
            v.getSalaryTo()   != null ? v.getSalaryTo().toString()   : "null",
            escapeJson(v.getUrl()),
            v.getPublishedDate() != null ? v.getPublishedDate().toString() : "",
            escapeJson(v.getSource())
        );
    }

    private String safe(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}