package com.aggregator.model;

import java.time.LocalDate;
public class Vacancy {

    private Long id;
    private String title;
    private String company;
    private String city;
    private Integer salaryFrom;
    private Integer salaryTo;
    private String description;
    private String url;
    private LocalDate publishedDate;
    private String source;

    public Vacancy() {}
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