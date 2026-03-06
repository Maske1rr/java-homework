import cli.CliHandler;
import cli.ExitCode;
import exception.FileAccessException;
import exception.InvalidArgumentException;
import file.FileCollector;
import file.FileValidator;
import file.OutputFileHandler;
import parser.LogProcessor;
import parser.NginxLogParser;
import filter.DateRangeFilter;
import analyzer.StatisticsCollector;
import reporter.ReportGenerator;
import reporter.formatters.JsonFormatter;
import reporter.formatters.MarkdownFormatter;

import java.nio.file.Path;
import java.util.List;

public class Main{
    public static void main(String[] args){
        try{
            CliHandler cli = new CliHandler(args);
            List<Path> files = FileCollector.collect(cli.getPathPattern());
            if(files.isEmpty()){
                System.err.println("ERROR: no files found for pattern: " + cli.getPathPattern());
                System.exit(ExitCode.INVALID_ARGUMENT.code());
            }
            for(Path p : files){
                FileValidator.validate(p);
            }
            OutputFileHandler.ensureWritable(cli.getOutputFile(), cli.getFormat());

            NginxLogParser parser = new NginxLogParser();
            DateRangeFilter filter = new DateRangeFilter(cli.getFrom(), cli.getTo());
            StatisticsCollector collector = new StatisticsCollector();
            LogProcessor processor = new LogProcessor(parser, filter, collector);

            for(Path p : files){
                System.out.println("INFO: processing " + p);
                processor.process(p);
            }
            ReportGenerator gen = new ReportGenerator(
                    cli.getFormat().equals("json") ? new JsonFormatter() : new MarkdownFormatter()
            );
            String report = gen.generate(files, collector.getStatistics());
            OutputFileHandler.writeOutput(cli.getOutputFile(), report);
            System.out.println("INFO: report written to " + cli.getOutputFile());
            System.exit(ExitCode.SUCCESS.code());
        }
        catch(InvalidArgumentException | FileAccessException e){
            System.err.println("ERROR: " + e.getMessage());
            System.exit(ExitCode.INVALID_ARGUMENT.code());
        }
        catch(Exception e){
            System.err.println("ERROR: unexpected: " + e.getMessage());
            System.exit(ExitCode.ERROR.code());
        }
    }
}