package reporter.formatters;  // класс лежит в папке reporter/formatters

import model.Statistics;  // импортнул Statistics с собранными данными из логов
import java.nio.file.Path;  // для работы с путями к файлам
import java.util.List;  // для работы со списками
import java.util.Map;  // для работы со словарями
import java.util.ArrayList;  // список

public class JsonFormatter implements ReportFormatter{  // класс, который выполняет интерфейс ReportFormatter
    @Override  // переопределяем метод родителя
    public String format(List<Path> files, Statistics stats){  // Метод принимает список файлов и статистику, возвращает строку с JSON
        List<String> parts = new ArrayList<>();  // Создаем список, куда будем складывать кусочки JSON (так удобнее, чем клеить строку)
        
        parts.add("{");  // Открываем главный объект JSON
        
        parts.add("\"files\": [");  // Начинаем массив files (это список обработанных файлов)
        for (int i = 0; i < files.size(); i++){  // Проходим по каждому файлу из списка
            parts.add("\"");  // Добавляем открывающую кавычку для строки
            parts.add(files.get(i).getFileName().toString());  // Добавляем имя файла (без пути)
            parts.add("\"");  // Добавляем закрывающую кавычку
            if (i < files.size() - 1) parts.add(",");  // Если это не последний файл, ставим запятую
        }
        parts.add("],");  // Закрываем массив files и ставим запятую
        
        parts.add("\"totalRequestsCount\":");  // Ключ для общего количества запросов
        parts.add(String.valueOf(stats.getTotalRequests()));  // Значение - общее количество запросов (превращаем число в строку)
        parts.add(",");  // Запятая после значения
        
        parts.add("\"responseSizeInBytes\":{");  // Открываем объект с размерами ответов
        parts.add("\"average\":");  // Ключ для среднего размера
        parts.add(String.valueOf(stats.getAverageBytes()));  // Значение среднего размера
        parts.add(",");  // Запятая
        
        parts.add("\"max\":");  // Ключ для максимального размера
        parts.add(String.valueOf(stats.getMaxBytes()));  // Значение максимального размера
        parts.add(",");  // Запятая
        
        double p95 = Double.NaN;  // Создаем переменную для 95-го перцентиля, пока что "Not a Number"
        try{  // Пытаемся посчитать перцентиль
            p95 = calculator.PercentileCalculator.percentileInt(stats.getAllBytes(), 95.0);  // Вызываем внешний калькулятор
        }
        catch(Exception ignored){  // Если что-то пошло не так (например, пустой список) - просто игнорируем
            // ничего не делаем, p95 останется NaN
        }
        parts.add("\"p95\":");  // Ключ для 95-го перцентиля
        parts.add(String.format("%.2f", p95));  // Добавляем значение с двумя знаками после запятой
        parts.add("},");  // Закрываем объект responseSizeInBytes и ставим запятую
        
        parts.add("\"resources\":[");  // Начинаем массив ресурсов (топ запрашиваемых страниц)
        List<Map.Entry<String,Integer>> top = stats.getTopResources(10);  // Получаем топ-10 ресурсов из статистики
        for(int i = 0; i < top.size(); i++){  // Проходим по каждому ресурсу из топа
            Map.Entry<String,Integer> e = top.get(i);  // Берем очередную пару "ресурс-количество"
            parts.add("{\"resource\":\"");  // Открываем объект ресурса и добавляем ключ resource
            parts.add(e.getKey());  // Добавляем название ресурса (например, "/index.html")
            parts.add("\",\"totalRequestsCount\":");  // Закрываем кавычки и добавляем следующий ключ
            parts.add(String.valueOf(e.getValue()));  // Добавляем количество запросов к этому ресурсу
            parts.add("}");  // Закрываем объект ресурса
            if(i < top.size() - 1){  // Если это не последний ресурс
                parts.add(",");  // Ставим запятую
            }
        }
        parts.add("],");  // Закрываем массив resources и ставим запятую
        
        parts.add("\"responseCodes\":[");  // Начинаем массив кодов ответа
        int idx = 0;  // Счетчик для отслеживания позиции в цикле
        for (Map.Entry<Integer,Integer> e : stats.getStatusCounts().entrySet()){  // Проходим по всем кодам ответа
            parts.add("{\"code\":");  // Открываем объект кода и добавляем ключ code
            parts.add(String.valueOf(e.getKey()));  // Добавляем сам код (200, 404 и т.д.)
            parts.add(",\"totalResponsesCount\":");  // Добавляем ключ для количества ответов
            parts.add(String.valueOf(e.getValue()));  // Добавляем количество ответов с этим кодом
            parts.add("}");  // Закрываем объект кода
            if (++idx < stats.getStatusCounts().size()) parts.add(",");  // Увеличиваем счетчик и ставим запятую, если не последний
        }
        parts.add("],");  // Закрываем массив responseCodes и ставим запятую
        
        parts.add("\"requestsPerDate\":[");  // Начинаем массив запросов по датам (это дополнительное задание)
        idx = 0;  // Сбрасываем счетчик
        for(Map.Entry<java.time.LocalDate,Integer> e : stats.getRequestsByDate().entrySet()){  // Проходим по всем датам
            // Считаем процент: (запросов за эту дату * 100 / всего запросов), округляем до 2 знаков
            double pct = stats.getTotalRequests() == 0 ? 0.0 : Math.round((e.getValue() * 100.0 / stats.getTotalRequests()) * 100.0) / 100.0;
            parts.add("{\"date\":\"");  // Открываем объект даты и добавляем ключ date
            parts.add(e.getKey().toString());  // Добавляем дату в формате ISO (ГГГГ-ММ-ДД)
            parts.add("\",\"weekday\":\"");  // Добавляем ключ weekday (день недели)
            parts.add(e.getKey().getDayOfWeek().toString());  // Добавляем день недели (MONDAY, TUESDAY и т.д.)
            parts.add("\",\"totalRequestsCount\":");  // Добавляем ключ для количества запросов
            parts.add(String.valueOf(e.getValue()));  // Добавляем количество запросов за эту дату
            parts.add(",\"totalRequestsPercentage\":");  // Добавляем ключ для процента
            parts.add(String.format("%.2f", pct));  // Добавляем процент с двумя знаками после запятой
            parts.add("}");  // Закрываем объект даты
            if(++idx < stats.getRequestsByDate().size()){  // Увеличиваем счетчик и проверяем, не последний ли элемент
                parts.add(",");  // Ставим запятую, если не последний
            }
        }
        parts.add(" ]");  // Закрываем массив requestsPerDate (обрати внимание на пробел перед ])
        parts.add("}");  // Закрываем главный объект JSON
        
        return String.join("", parts);  // Склеиваем все кусочки в одну строку и возвращаем
    }
}