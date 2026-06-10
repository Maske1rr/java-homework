package com.aggregator.model;

import java.time.LocalDate;

// Простой класс-данных. Только поля + геттеры + сеттеры.
// Никакой логики — за логику отвечает VacancyService.
public class Vacancy {

    private Long id;           // id в базе данных (null пока не сохранён)
    private String title;      // название вакансии
    private String company;    // компания
    private String city;       // город
    private Integer salaryFrom; // Integer (не int) — чтобы можно было хранить null
    private Integer salaryTo;
    private String description; // описание
    private String url;         // ссылка на вакансию
    private LocalDate publishedDate; // дата публикации
    private String source;      // откуда пришла: "hh.ru" или "habr.career"

    // Пустой конструктор обязателен: парсеры делают new Vacancy() и потом вызывают сеттеры
    public Vacancy() {}

    // Геттеры — читаем поля
    public Long getId()                  { return id; }
    public String getTitle()             { return title; }
    public String getCompany()           { return company; }
    public String getCity()              { return city; }
    public Integer getSalaryFrom()       { return salaryFrom; }
    public Integer getSalaryTo()         { return salaryTo; }
    public String getDescription()       { return description; }
    public String getUrl()               { return url; }
    public LocalDate getPublishedDate()  { return publishedDate; }
    public String getSource()            { return source; }

    // Сеттеры — заполняем поля
    public void setId(Long id)                        { this.id = id; }
    public void setTitle(String title)                { this.title = title; }
    public void setCompany(String company)            { this.company = company; }
    public void setCity(String city)                  { this.city = city; }
    public void setSalaryFrom(Integer salaryFrom)     { this.salaryFrom = salaryFrom; }
    public void setSalaryTo(Integer salaryTo)         { this.salaryTo = salaryTo; }
    public void setDescription(String description)    { this.description = description; }
    public void setUrl(String url)                    { this.url = url; }
    public void setPublishedDate(LocalDate date)      { this.publishedDate = date; }
    public void setSource(String source)              { this.source = source; }

    @Override
    public String toString() {
        String salary = "Не указана";
        if (salaryFrom != null && salaryTo != null) salary = salaryFrom + "–" + salaryTo + " руб.";
        else if (salaryFrom != null) salary = "от " + salaryFrom + " руб.";
        else if (salaryTo != null)   salary = "до " + salaryTo + " руб.";

        return String.format("[%s] %s | %s | %s | %s",
            source != null ? source : "?", title, company, city, salary);
    }
}