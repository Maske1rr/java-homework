package analyzer;

import model.LogEntry;
import model.Statistics;
import java.time.LocalDate;

public class StatisticsCollector{
    private final Statistics stats = new Statistics();
    public void addEntry(LogEntry e){
        if(e == null){
            return;
        }
        LocalDate d;
        if(e.getTimestamp() == null){
            d = LocalDate.now();
        }
        else{
            d = e.getTimestamp().toLocalDate();
        }
        String resource;
        if(e.getResource() == null){
            resource = "-";
        }
        else{
            resource = e.getResource();
        }
        stats.add(e.getBytes(), e.getStatus(), resource, d);
    }
    public Statistics getStatistics(){
        return stats;
    }
}
