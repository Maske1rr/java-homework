package reporter.formatters;

import model.Statistics;

import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;

public class MarkdownFormatter implements ReportFormatter{
    @Override
    public String format(List<Path> files, Statistics stats){
        List<String> parts = new ArrayList<>();
        parts.add("#### Общая информация\n\n");
        parts.add("| Метрика | Значение |\n");
        parts.add("|---|---:|\n");
        parts.add("| Файл(-ы) | ");
        List<String> fileNames = new ArrayList<>();
        for(int i = 0; i < files.size(); i++){
            fileNames.add(files.get(i).getFileName().toString());
        }
        parts.add(String.join(", ", fileNames));
        parts.add(" |\n");
        parts.add("| Количество запросов | ");
        parts.add(String.valueOf(stats.getTotalRequests()));
        parts.add(" |\n");
        parts.add("| Средний размер ответа | ");
        parts.add(String.valueOf(stats.getAverageBytes()));
        parts.add(" |\n");
        parts.add("| Максимальный размер ответа | ");
        parts.add(String.valueOf(stats.getMaxBytes()));
        parts.add(" |\n");
        double p95 = calculator.PercentileCalculator.percentileInt(stats.getAllBytes(), 95.0);
        parts.add("| 95p размера ответа | ");
        parts.add(String.format("%.2f", p95));
        parts.add(" |\n\n");
        parts.add("#### Запрашиваемые ресурсы\n\n");
        parts.add("| Ресурс | Количество |\n");
        parts.add("|---|---:|\n");
        for(var e : stats.getTopResources(10)){
            parts.add("| ");
            parts.add(e.getKey());
            parts.add(" | ");
            parts.add(String.valueOf(e.getValue()));
            parts.add(" |\n");
        }
        parts.add("\n#### Коды ответа\n\n");
        parts.add("| Код | Количество |\n");
        parts.add("|---:|---:|\n");
        for(var e : stats.getStatusCounts().entrySet()){
            parts.add("| ");
            parts.add(String.valueOf(e.getKey()));
            parts.add(" | ");
            parts.add(String.valueOf(e.getValue()));
            parts.add(" |\n");
        }
        return String.join("", parts);
    }
}
