package com.aggregator.ui;

import com.aggregator.export.ExportService;
import com.aggregator.model.Vacancy;
import com.aggregator.scheduler.UpdateScheduler;
import com.aggregator.service.VacancyService;

import java.util.List;
import java.util.Scanner;
public class ConsoleUI {

    private final VacancyService vacancyService;
    private final ExportService exportService;
    private final UpdateScheduler scheduler;
    private final Scanner scanner;

    private String lastKeyword = "Java";

    public ConsoleUI(VacancyService service, ExportService exportService, UpdateScheduler scheduler) {
        this.vacancyService = service;
        this.exportService  = exportService;
        this.scheduler      = scheduler;
        this.scanner        = new Scanner(System.in);
    }

    public void start() {
        System.out.println("╔══════════════════════════════╗");
        System.out.println("║      АГРЕГАТОР ВАКАНСИЙ      ║");
        System.out.println("╚══════════════════════════════╝");

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1"  -> handleFetch();
                case "2"  -> handleShowAll();
                case "3"  -> handleSearch();
                case "4"  -> handleFilterBySource();
                case "5"  -> handleExport();
                case "6"  -> handleAutoUpdate();
                case "0"  -> {
                    scheduler.stop();
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Введите число от 0 до 6");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n──────────────────────────────────");
        System.out.println("Вакансий в базе: " + vacancyService.getTotalCount());
        System.out.println("──────────────────────────────────");
        System.out.println(" 1.  Загрузить вакансии с сайтов");
        System.out.println(" 2.  Показать все вакансии");
        System.out.println(" 3.  Поиск по ключевому слову");
        System.out.println(" 4.  Фильтр по источнику (hh / habr)");
        System.out.println(" 5.  Экспорт (CSV / JSON)");
        System.out.printf(" 6.  Автообновление [%s]%n",
            scheduler.isRunning() ? "ВКЛЮЧЕНО ✓" : "ВЫКЛЮЧЕНО");
        System.out.println(" 0.  Выход");
        System.out.print("Выбор: ");
    }

    private void handleFetch() {
        System.out.printf("Запрос [%s]: ", lastKeyword);
        String input = scanner.nextLine().trim();
        if (!input.isBlank()) lastKeyword = input;

        System.out.println("Загружаю...");
        int added = vacancyService.fetchAndSave(lastKeyword);
        System.out.println("Готово. Новых вакансий добавлено: " + added);
    }

    private void handleShowAll() {
        printVacancies(vacancyService.getAllVacancies());
    }

    private void handleSearch() {
        System.out.print("Ключевое слово: ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isBlank()) { System.out.println("Введите слово"); return; }
        printVacancies(vacancyService.searchByKeyword(keyword));
    }

    private void handleFilterBySource() {
        System.out.println("1. hh.ru   2. habr.career");
        System.out.print("Выбор: ");
        String source = switch (scanner.nextLine().trim()) {
            case "1" -> "hh.ru";
            case "2" -> "habr.career";
            default  -> { System.out.println("Неверный выбор"); yield null; }
        };
        if (source != null) printVacancies(vacancyService.filterBySource(source));
    }

    private void handleExport() {
        if (vacancyService.getTotalCount() == 0) {
            System.out.println("База пуста — нечего экспортировать");
            return;
        }
        System.out.println("1. CSV   2. JSON");
        System.out.print("Выбор: ");
        List<Vacancy> all = vacancyService.getAllVacancies();
        String file = switch (scanner.nextLine().trim()) {
            case "1" -> exportService.exportToCsv(all,  "vacancies_export.csv");
            case "2" -> exportService.exportToJson(all, "vacancies_export.json");
            default  -> { System.out.println("Неверный выбор"); yield null; }
        };
        if (file != null) System.out.println("Файл сохранён: " + file);
    }

    private void handleAutoUpdate() {
        if (scheduler.isRunning()) {
            scheduler.stop();
        } else {
            System.out.printf("Запрос для автообновления [%s]: ", lastKeyword);
            String input = scanner.nextLine().trim();
            if (!input.isBlank()) lastKeyword = input;
            scheduler.start(lastKeyword);
        }
    }

    private void printVacancies(List<Vacancy> vacancies) {
        if (vacancies == null || vacancies.isEmpty()) {
            System.out.println("Вакансии не найдены");
            return;
        }
        System.out.println("\nНайдено: " + vacancies.size());
        System.out.println("─".repeat(65));

        for (int i = 0; i < vacancies.size(); i++) {
            Vacancy v = vacancies.get(i);
            System.out.printf("%d. %s%n", i + 1, v.getTitle());
            System.out.printf("   Компания : %s | Город: %s%n", v.getCompany(), v.getCity());
            System.out.printf("   Зарплата : %s | Источник: %s%n",
                formatSalary(v), v.getSource() != null ? v.getSource() : "?");
            System.out.printf("   Дата     : %s%n",
                v.getPublishedDate() != null ? v.getPublishedDate() : "?");
            System.out.printf("   URL      : %s%n", v.getUrl());
            System.out.println();
        }
    }

    private String formatSalary(Vacancy v) {
        if (v.getSalaryFrom() == null && v.getSalaryTo() == null) return "Не указана";
        if (v.getSalaryFrom() != null && v.getSalaryTo() != null)
            return v.getSalaryFrom() + "–" + v.getSalaryTo() + " руб.";
        if (v.getSalaryFrom() != null) return "от " + v.getSalaryFrom() + " руб.";
        return "до " + v.getSalaryTo() + " руб.";
    }
}