package com.aggregator.service;

import com.aggregator.api.Parser;
import com.aggregator.model.Vacancy;
import com.aggregator.repository.VacancyRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
public class VacancyService {

    private final List<Parser> parsers;
    private final VacancyRepository repository;

    public VacancyService(List<Parser> parsers, VacancyRepository repository) {
        this.parsers = parsers;
        this.repository = repository;
    }

    public int fetchAndSave(String keyword) {
        int totalNew = 0;
        for (Parser parser : parsers) {
            try {
                System.out.println("Загружаю с " + parser.getSourceName() + "...");
                List<Vacancy> fetched = parser.fetchVacancies(keyword);
                for (Vacancy v : fetched) {
                    v.setSource(parser.getSourceName());
                    totalNew += repository.save(v);
                }
                System.out.println("  Получено: " + fetched.size());
            } catch (Exception e) {
                System.err.println("Ошибка с " + parser.getSourceName() + ": " + e.getMessage());
            }
        }
        return totalNew;
    }

    public List<Vacancy> getAllVacancies()               { return repository.findAll(); }
    public List<Vacancy> searchByKeyword(String kw)     { return repository.findByKeyword(kw); }
    public List<Vacancy> filterByCity(String city)      { return repository.findByCity(city); }
    public List<Vacancy> filterBySource(String source)  { return repository.findBySource(source); }
    public int deleteOlderThan(int days)                { return repository.deleteOlderThan(days); }
    public int getTotalCount()                          { return repository.count(); }

    public List<Vacancy> sortBySalary(boolean ascending) {
        List<Vacancy> all = repository.findAll();
        all.sort((v1, v2) -> {
            int s1 = v1.getSalaryFrom() != null ? v1.getSalaryFrom() : Integer.MAX_VALUE;
            int s2 = v2.getSalaryFrom() != null ? v2.getSalaryFrom() : Integer.MAX_VALUE;
            return ascending ? Integer.compare(s1, s2) : Integer.compare(s2, s1);
        });
        return all;
    }

    public List<Vacancy> sortByDate(boolean ascending) {
        List<Vacancy> all = repository.findAll();
        all.sort((v1, v2) -> {
            if (v1.getPublishedDate() == null && v2.getPublishedDate() == null) return 0;
            if (v1.getPublishedDate() == null) return ascending ? 1 : -1;
            if (v2.getPublishedDate() == null) return ascending ? -1 : 1;
            int cmp = v1.getPublishedDate().compareTo(v2.getPublishedDate());
            return ascending ? cmp : -cmp;
        });
        return all;
    }

    public Map<String, Long> getStatsByCity() {
        return repository.findAll().stream()
                .filter(v -> v.getCity() != null
                        && !v.getCity().isBlank()
                        && !v.getCity().equals("Не указан"))
                .collect(Collectors.groupingBy(Vacancy::getCity, Collectors.counting()));
    }

    public Map<String, Long> getStatsBySource() {
        return repository.findAll().stream()
                .filter(v -> v.getSource() != null)
                .collect(Collectors.groupingBy(Vacancy::getSource, Collectors.counting()));
    }
}