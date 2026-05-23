import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;

public class CsvParser {

    public <T> List<T> parseFromCsv(String filename, Class<T> klass) {
        List<T> result = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return result;
            }
            
            String[] headers = headerLine.split(",");
            Map<String, Field> fieldMap = createFieldMapping(klass, headers);
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                T obj = createObject(klass, fieldMap, headers, values);
                result.add(obj);
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error reading CSV file: " + filename, e);
        }
        return result;
    }

    public <T> void saveToCsv(String filename, Collection<T> collection, Class<T> klass) {
    try {
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        Field[] fields = klass.getDeclaredFields();
        
        String headerLine = "";
        for (int i = 0; i < fields.length; i++) {
            fields[i].setAccessible(true);
            headerLine = headerLine + getHeaderName(fields[i]);
            if (i < fields.length - 1) {
                headerLine = headerLine + ",";
            }
        }
        writer.write(headerLine);
        writer.newLine();
        
        for (T item : collection) {
            String valueLine = "";
            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);
                Object value = fields[i].get(item);
                
                if (value != null) {
                    valueLine = valueLine + value.toString();
                }
                
                if (i < fields.length - 1) {
                    valueLine = valueLine + ",";
                }
            }
            writer.write(valueLine);
            writer.newLine();
        }
        
        writer.close();
        
    } catch (Exception e) {
        throw new RuntimeException("Error writing CSV file: " + filename, e);
    }
}

    private Map<String, Field> createFieldMapping(Class<?> klass, String[] headers) {
        Map<String, Field> fieldMap = new LinkedHashMap<>();
        Field[] fields = klass.getDeclaredFields();
        
        for (int i = 0; i < headers.length; i++) {
            String header = headers[i];
            
            for (int j = 0; j < fields.length; j++) {
                fields[j].setAccessible(true);
                String fieldHeader = getHeaderName(fields[j]);
                
                if (fieldHeader.equals(header)) {
                    fieldMap.put(header, fields[j]);
                    break;
                }
            }
        }
        
        return fieldMap;
    }

    private String getHeaderName(Field field) {
        CsvName annotation = field.getAnnotation(CsvName.class);
        
        if (annotation != null) {
            return annotation.value();
        } else {
            return field.getName();
        }
    }

    private <T> T createObject(Class<T> klass, Map<String, Field> fieldMap, 
                            String[] headers, String[] values) {
        try {
            Constructor<T> constructor = klass.getDeclaredConstructor();
            constructor.setAccessible(true);
            T obj = constructor.newInstance();
            
            for (int i = 0; i < headers.length && i < values.length; i++) {
                String header = headers[i];
                Field field = fieldMap.get(header);
                
                if (field != null) {
                    field.setAccessible(true);
                    setFieldValue(obj, field, values[i]);
                }
            }
            
            return obj;
            
        } catch (Exception e) {
            throw new RuntimeException("Error creating object of class " + klass.getName(), e);
        }
    }

    private void setFieldValue(Object obj, Field field, String value) throws IllegalAccessException {
        Class<?> type = field.getType();
        
        if (type == int.class || type == Integer.class) {
            field.set(obj, Integer.parseInt(value));
        } else if (type == long.class || type == Long.class) {
            field.set(obj, Long.parseLong(value));
        } else if (type == double.class || type == Double.class) {
            field.set(obj, Double.parseDouble(value));
        } else if (type == boolean.class || type == Boolean.class) {
            field.set(obj, Boolean.parseBoolean(value));
        } else if (type == String.class) {
            field.set(obj, value);
        }
    }
}