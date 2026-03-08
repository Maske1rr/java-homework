package reporter.formatters;

import model.Statistics;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class JsonFormatter implements ReportFormatter{
    @Override
    public String format(List<Path> files, Statistics stats){
        List<String> parts = new ArrayList<>();
        
        parts.add("{");
        
        parts.add("\"files\": [");
        for (int i = 0; i < files.size(); i++){
            parts.add("\"");
            parts.add(files.get(i).getFileName().toString());
            parts.add("\"");
            if (i < files.size() - 1) parts.add(",");
        }
        parts.add("],");
        
        parts.add("\"totalRequestsCount\":");
        parts.add(String.valueOf(stats.getTotalRequests()));
        parts.add(",");
        
        parts.add("\"responseSizeInBytes\":{");
        parts.add("\"average\":");
        parts.add(String.valueOf(stats.getAverageBytes()));
        parts.add(",");
        
        parts.add("\"max\":");
        parts.add(String.valueOf(stats.getMaxBytes()));
        parts.add(",");
        
        double p95 = Double.NaN;
        try{
            p95 = calculator.PercentileCalculator.percentileInt(stats.getAllBytes(), 95.0);
        }
        catch(Exception ignored){
        }
        parts.add("\"p95\":");
        parts.add(String.format("%.2f", p95));
        parts.add("},");
        
        parts.add("\"resources\":[");
        List<Map.Entry<String,Integer>> top = stats.getTopResources(10);
        for(int i = 0; i < top.size(); i++){
            Map.Entry<String,Integer> e = top.get(i);
            parts.add("{\"resource\":\"");
            parts.add(e.getKey());
            parts.add("\",\"totalRequestsCount\":");
            parts.add(String.valueOf(e.getValue()));
            parts.add("}");
            if(i < top.size() - 1){
                parts.add(",");
            }
        }
        parts.add("],");
        
        parts.add("\"responseCodes\":[");
        int idx = 0;
        for (Map.Entry<Integer,Integer> e : stats.getStatusCounts().entrySet()){
            parts.add("{\"code\":");
            parts.add(String.valueOf(e.getKey()));
            parts.add(",\"totalResponsesCount\":");
            parts.add(String.valueOf(e.getValue()));
            parts.add("}");
            if (++idx < stats.getStatusCounts().size()) parts.add(",");
        }
        parts.add("],");
        
        parts.add("\"requestsPerDate\":[");
        idx = 0;
        for(Map.Entry<java.time.LocalDate,Integer> e : stats.getRequestsByDate().entrySet()){
            double pct = stats.getTotalRequests() == 0 ? 0.0 : Math.round((e.getValue() * 100.0 / stats.getTotalRequests()) * 100.0) / 100.0;
            parts.add("{\"date\":\"");
            parts.add(e.getKey().toString());
            parts.add("\",\"weekday\":\"");
            parts.add(e.getKey().getDayOfWeek().toString());
            parts.add("\",\"totalRequestsCount\":");
            parts.add(String.valueOf(e.getValue()));
            parts.add(",\"totalRequestsPercentage\":");
            parts.add(String.format("%.2f", pct));
            parts.add("}");
            if(++idx < stats.getRequestsByDate().size()){
                parts.add(",");
            }
        }
        parts.add(" ]");
        parts.add("}");
        
        return String.join("", parts);
    }
}