package com.aggregator.scheduler;

import com.aggregator.service.VacancyService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class UpdateScheduler {

    private final VacancyService vacancyService;
    private final int intervalMinutes;

    private ScheduledExecutorService executor;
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

        executor = Executors.newSingleThreadScheduledExecutor();

        executor.scheduleAtFixedRate(
            this::runUpdate,
            intervalMinutes,
            intervalMinutes,
            TimeUnit.MINUTES
        );

        System.out.println("Автообновление запущено. Интервал: "
            + intervalMinutes + " мин. Запрос: \"" + keyword + "\"");
    }

    private void runUpdate() {
        System.out.println("\n[Авто] Обновляю вакансии: \"" + keyword + "\"");
        int newCount = vacancyService.fetchAndSave(keyword);
        System.out.println("[Авто] Новых вакансий добавлено: " + newCount);
    }

    public void stop() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
            System.out.println("Автообновление остановлено");
        }
    }

    public boolean isRunning() {
        return executor != null && !executor.isShutdown();
    }
}