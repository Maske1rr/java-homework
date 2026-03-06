package reporter.formatters;

import model.Statistics;
import java.nio.file.Path;
import java.util.List;

public interface ReportFormatter{
    String format(List<Path> files, Statistics stats);
}
