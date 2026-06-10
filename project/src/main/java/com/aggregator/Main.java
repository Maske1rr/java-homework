package com.aggregator;

import com.aggregator.api.HabrApiClient;
import com.aggregator.api.HhApiClient;
import com.aggregator.api.Parser;
import com.aggregator.export.ExportService;
import com.aggregator.repository.DatabaseManager;
import com.aggregator.repository.VacancyRepository;
import com.aggregator.service.VacancyService;
import com.aggregator.ui.ConsoleUI;

import java.util.List;
public class Main {

    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager();
        VacancyRepository repository = new VacancyRepository(db);
        List<Parser> parsers = List.of(
            new HhApiClient(),
            new HabrApiClient()
        );
        VacancyService service = new VacancyService(parsers, repository);
        ExportService exportService = new ExportService();

        ConsoleUI ui = new ConsoleUI(service, exportService);
        ui.start();
        db.close();
    }
}