import cli.CliHandler; // обработка параметров командной строки
import cli.ExitCode; // коды возврата (0,1,2)
import exception.FileAccessException; // ошибки доступа к файлам
import exception.InvalidArgumentException; // неверные аргументы
import file.FileCollector; // сбор файлов по паттерну
import file.FileValidator; // проверка файлов
import file.OutputFileHandler; // проверка и запись выходного файла
import parser.LogProcessor; // обработка логов (читает файл)
import parser.NginxLogParser; // парсит одну строку лога
import filter.DateRangeFilter; // фильтр по датам
import analyzer.StatisticsCollector; // сбор статистики
import reporter.ReportGenerator; // генерация отчета
import reporter.formatters.JsonFormatter; // JSON форматер
import reporter.formatters.MarkdownFormatter; // MD форматер

import java.nio.file.Path;   // путь к файлу
import java.util.List;       // список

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