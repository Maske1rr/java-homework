package com.aggregator.scheduler;

import com.aggregator.service.VacancyService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class UpdateScheduler {

    private final VacancyService vacancyService;
    private final int intervalMinutes;

    private ScheduledExecutorService executor; // null пока не запущен
    private String keyword = "Java";

    public UpdateScheduler(VacancyService vacancyService, int intervalMinutes) {
        this.vacancyService = vacancyService;
        this.intervalMinutes = intervalMinutes;
    }

    public void start(String searchKeyword) {
        if (isRunning()) {
            System.out.println("Автообновление уже работает");
            return;
        }
        this.keyword = searchKeyword;

        // newSingleThreadScheduledExecutor создаёт один фоновый поток для задач по расписанию
        executor = Executors.newSingleThreadScheduledExecutor();

        // scheduleAtFixedRate(задача, задержка до первого запуска, интервал, единица времени)
        // Первый запуск через intervalMinutes, затем каждые intervalMinutes
        executor.scheduleAtFixedRate(
            this::runUpdate,
            intervalMinutes,
            intervalMinutes,
            TimeUnit.MINUTES
        );

        System.out.println("Автообновление запущено. Интервал: "
            + intervalMinutes + " мин. Запрос: \"" + keyword + "\"");
    }

    // Этот метод выполняется в фоновом потоке — не в главном
    private void runUpdate() {
        System.out.println("\n[Авто] Обновляю вакансии: \"" + keyword + "\"");
        int newCount = vacancyService.fetchAndSave(keyword);
        System.out.println("[Авто] Новых вакансий добавлено: " + newCount);
    }

    public void stop() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown(); // завершаем текущую задачу и останавливаемся
            System.out.println("Автообновление остановлено");
        }
    }

    public boolean isRunning() {
        return executor != null && !executor.isShutdown();
    }
}