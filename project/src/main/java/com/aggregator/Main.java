package com.aggregator;

import com.aggregator.api.HabrApiClient;
import com.aggregator.api.HhApiClient;
import com.aggregator.api.Parser;
import com.aggregator.export.ExportService;
import com.aggregator.repository.DatabaseManager;
import com.aggregator.repository.VacancyRepository;
import com.aggregator.scheduler.UpdateScheduler;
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
        UpdateScheduler scheduler   = new UpdateScheduler(service, 30);

        ConsoleUI ui = new ConsoleUI(service, exportService, scheduler);
        ui.start();
        db.close();
    }
}