package reporter;

import model.Statistics;
import java.nio.file.Path;
import java.util.List;
import reporter.formatters.ReportFormatter;

public class ReportGenerator{
    private final ReportFormatter formatter;

    public ReportGenerator(ReportFormatter formatter){
        this.formatter = formatter;
    }
    public String generate(List<Path> files, Statistics stats){
        return formatter.format(files, stats);
    }
}
