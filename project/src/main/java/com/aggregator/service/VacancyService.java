package com.aggregator.service;

import com.aggregator.api.Parser;
import com.aggregator.model.Vacancy;
import com.aggregator.repository.VacancyRepository;

import java.util.List;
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

    public List<Vacancy> getAllVacancies()            { return repository.findAll(); }
    public List<Vacancy> searchByKeyword(String kw)    { return repository.findByKeyword(kw); }
    public List<Vacancy> filterBySource(String source) { return repository.findBySource(source); }
    public int getTotalCount()                         { return repository.count(); }
    public void clearDatabase()                        { repository.clearDatabase(); }
}