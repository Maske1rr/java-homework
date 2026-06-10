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

// Main — единственное место где мы пишем new.
// Все объекты создаются здесь и передаются через конструкторы.
// Это и есть ручной Dependency Injection.
public class Main {

    public static void main(String[] args) {

        // 1. База данных (создаёт файл vacancies.db и таблицы если их нет)
        DatabaseManager db = new DatabaseManager();

        // 2. Репозиторий (знает SQL, получает соединение из DatabaseManager)
        VacancyRepository repository = new VacancyRepository(db);

        // 3. Парсеры (оба реализуют интерфейс Parser)
        List<Parser> parsers = List.of(
            new HhApiClient(),
            new HabrApiClient()
        );

        // 4. Сервис (бизнес-логика, зависит от репозитория и парсеров)
        VacancyService service = new VacancyService(parsers, repository);

        // 5. Вспомогательные сервисы
        ExportService exportService = new ExportService();
        UpdateScheduler scheduler   = new UpdateScheduler(service, 30); // каждые 30 минут

        // 6. Запускаем консольный интерфейс
        ConsoleUI ui = new ConsoleUI(service, exportService, scheduler);
        ui.start(); // блокирует поток пока пользователь не нажмёт 0

        // 7. После выхода закрываем базу данных
        db.close();
    }
}