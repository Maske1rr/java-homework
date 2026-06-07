package orm.repository;

import orm.annotation.Table;
import orm.annotation.Column;
import orm.annotation.Id;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EntityManager {

    private final Connection connection;

    public EntityManager(Connection connection) {
        this.connection = connection;
    }

    public void createTable(Class<?> clazz) {
        if (!clazz.isAnnotationPresent(Table.class)) {
            throw new RuntimeException("Класс " + clazz.getName() + " не помечен аннотацией @Table");
        }

        Table table = clazz.getAnnotation(Table.class);
        String tableName = table.name().isEmpty()
                ? clazz.getSimpleName().toLowerCase()
                : table.name();

        List<String> columnDefinitions = new ArrayList<>();

        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Id.class)) {
                String columnName = "id";
                if (field.isAnnotationPresent(Column.class)) {
                    Column column = field.getAnnotation(Column.class);
                    if (!column.name().isEmpty()) {
                        columnName = column.name();
                    }
                }
                columnDefinitions.add(columnName + " BIGINT AUTO_INCREMENT PRIMARY KEY");
            }
            else if (field.isAnnotationPresent(Column.class)) {
                Column column = field.getAnnotation(Column.class);
                String columnName = column.name().isEmpty() ? field.getName() : column.name();
                String sqlType = getSqlType(field.getType());
                columnDefinitions.add(columnName + " " + sqlType);
            }
        }

        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE IF NOT EXISTS ").append(tableName).append(" (");
        sql.append(String.join(", ", columnDefinitions));
        sql.append(")");

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql.toString());
        }
        catch (Exception e) {
            throw new RuntimeException("Ошибка при создании таблицы: " + e.getMessage(), e);
        }
    }

    public Long save(Object entity) {
        Class<?> clazz = entity.getClass();

        if (!clazz.isAnnotationPresent(Table.class)) {
            throw new RuntimeException("Класс " + clazz.getName() + " не помечен аннотацией @Table");
        }

        Table table = clazz.getAnnotation(Table.class);
        String tableName = table.name().isEmpty()
                ? clazz.getSimpleName().toLowerCase()
                : table.name();

        List<String> columnNames = new ArrayList<>();
        List<Object> values = new ArrayList<>();

        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(Id.class)) {
                continue;
            }
            if (field.isAnnotationPresent(Column.class)) {
                Column column = field.getAnnotation(Column.class);
                String columnName = column.name().isEmpty() ? field.getName() : column.name();
                columnNames.add(columnName);
                try {
                    values.add(field.get(entity));
                }
                catch (IllegalAccessException e) {
                    throw new RuntimeException("Не удалось получить значение поля: " + field.getName(), e);
                }
            }
        }

        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(tableName).append(" (");
        sql.append(String.join(", ", columnNames));
        sql.append(") VALUES (");
        sql.append("?, ".repeat(columnNames.size()));
        sql.delete(sql.length() - 2, sql.length());
        sql.append(")");

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < values.size(); i++) {
                Object value = values.get(i);
                if (value instanceof String) {
                    stmt.setString(i + 1, (String) value);
                }
                else if (value instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) value);
                }
                else if (value instanceof Long) {
                    stmt.setLong(i + 1, (Long) value);
                }
                else if (value instanceof Double) {
                    stmt.setDouble(i + 1, (Double) value);
                }
                else if (value instanceof Boolean) {
                    stmt.setBoolean(i + 1, (Boolean) value);
                }
                else {
                    stmt.setObject(i + 1, value);
                }
            }

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    for (Field field : clazz.getDeclaredFields()) {
                        if (field.isAnnotationPresent(Id.class)) {
                            field.setAccessible(true);
                            field.set(entity, id);
                            break;
                        }
                    }
                    return id;
                }
            }
        }
        catch (Exception e) {
            throw new RuntimeException("Ошибка при сохранении: " + e.getMessage(), e);
        }

        throw new RuntimeException("Не удалось получить сгенерированный id");
    }

    private String getSqlType(Class<?> javaType) {
        if (javaType == String.class) {
            return "VARCHAR(255)";
        }
        else if (javaType == int.class || javaType == Integer.class) {
            return "INT";
        }
        else if (javaType == long.class || javaType == Long.class) {
            return "BIGINT";
        }
        else if (javaType == double.class || javaType == Double.class) {
            return "DOUBLE";
        }
        else if (javaType == boolean.class || javaType == Boolean.class) {
            return "BOOLEAN";
        }
        throw new RuntimeException("Неподдерживаемый тип: " + javaType.getName());
    }

}