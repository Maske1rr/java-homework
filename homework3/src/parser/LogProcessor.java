package parser;

import analyzer.StatisticsCollector;
import filter.DateRangeFilter;
import model.LogEntry;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LogProcessor{
    private final NginxLogParser parser;
    private final DateRangeFilter filter;
    private final StatisticsCollector collector;

    public LogProcessor(NginxLogParser parser, DateRangeFilter filter, StatisticsCollector collector){
        this.parser = parser;
        this.filter = filter;
        this.collector = collector;
    }
    public void process(Path file){
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)){
            String line;
            while((line = r.readLine()) != null){
                LogEntry e = parser.parse(line);
                if(e == null){
                    System.err.println("WARN: skipping unparsable line");
                    continue;
                }
                if(!filter.matches(e)){
                    continue;
                }
                collector.addEntry(e);
            }
        }
        catch(IOException ex){
            System.err.println("ERROR: failed reading " + file + ": " + ex.getMessage());
        }
    }
}
