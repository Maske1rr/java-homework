package com.aggregator.api;

import com.aggregator.model.Vacancy;
import java.util.List;
public interface Parser {
    String getSourceName();
    List<Vacancy> fetchVacancies(String keyword) throws Exception;
}