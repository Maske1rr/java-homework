package com.aggregator.parser;

import com.aggregator.model.Vacancy;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HabrApiClient implements Parser {

    @Override
    public List<Vacancy> fetchVacancies(String keyword) throws IOException {
        String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String url = "https://career.habr.com/vacancies?q=" + encoded;
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .timeout(10000)
                .get();

        List<Vacancy> vacancies = new ArrayList<>();
        Elements vacancyCards = doc.select("div.vacancy-card");

        int count = 0;
        for (Element card : vacancyCards) {
            if (count >= 30) break;
            Vacancy v = parseVacancyFromCard(card);
            if (v != null) {
                vacancies.add(v);
                count++;
            }
            try { Thread.sleep(300); } catch (InterruptedException e) {}
        }
        return vacancies;
    }

    private Vacancy parseVacancyFromCard(Element card) {
        Vacancy v = new Vacancy();

        Element titleLink = card.selectFirst("a.vacancy-card__title-link");
        if (titleLink == null) return null;
        v.setTitle(titleLink.text());
        String href = titleLink.attr("href");
        v.setUrl("https://career.habr.com" + href);

        String company = null;
        Element companyElem = card.selectFirst("div.vacancy-card__company-title");
        if (companyElem == null) companyElem = card.selectFirst("div.vacancy-card__meta-item_place_company");
        if (companyElem == null) companyElem = card.selectFirst("[class*='company']");
        if (companyElem != null) company = companyElem.text();
        if (company != null) {
            company = company.replaceAll("\\s+\\d+(\\.\\d+)?$", "").trim();
        }
        v.setCompany(company != null && !company.isBlank() ? company : "Не указана");

        String city = extractCityFromCard(card);
        if (city == null && v.getUrl() != null) {
            city = fetchCityFromVacancyPage(v.getUrl());
        }
        v.setCity(city != null && !city.isBlank() ? city : "Не указан");

        Integer[] salary = parseSalaryFromText(card.text());
        v.setSalaryFrom(salary[0]);
        v.setSalaryTo(salary[1]);

        Element dateElem = card.selectFirst("div.vacancy-card__date");
        v.setPublishedDate(dateElem != null ? parseHabrDate(dateElem.text()) : LocalDate.now());

        Element descElem = card.selectFirst("div.vacancy-card__description");
        v.setDescription(descElem != null ? descElem.text() : "");

        return v;
    }

    private String extractCityFromCard(Element card) {
        Element cityElem = card.selectFirst("div.vacancy-card__meta-item_place_city");
        if (cityElem == null) cityElem = card.selectFirst("div.vacancy-card__meta-item_location");
        if (cityElem == null) cityElem = card.selectFirst("span[class*='city']");
        if (cityElem != null) {
            String city = cityElem.text();
            if (city != null && !city.isBlank()) return city;
        }
        return null;
    }

    private String fetchCityFromVacancyPage(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(8000)
                    .get();
Elements conditionSections = doc.select("div.vacancy-description__section:contains(Условия)");
            if (!conditionSections.isEmpty()) {
                Element conditionsBlock = conditionSections.first().nextElementSibling();
                if (conditionsBlock != null) {
                    String text = conditionsBlock.text();
                    String city = extractCityFromText(text);
                    if (city != null) return city;
                }
            }

            Element locationLabel = doc.selectFirst("div.vacancy-description__section:contains(Локация)");
            if (locationLabel == null) locationLabel = doc.selectFirst("div.vacancy-description__section:contains(Место работы)");
            if (locationLabel != null) {
                Element locationValue = locationLabel.nextElementSibling();
                if (locationValue != null) {
                    String city = extractCityFromText(locationValue.text());
                    if (city != null) return city;
                }
            }

            String bodyText = doc.body().text();
            return extractCityFromText(bodyText);
        } catch (Exception e) {
            return null;
        }
    }

    private String extractCityFromText(String text) {
        if (text == null) return null;
        Pattern p = Pattern.compile("\\b([А-Я][а-я]+(?:[\\-\\s]?[А-Я][а-я]+)?)\\b");
        Matcher m = p.matcher(text);
        while (m.find()) {
            String candidate = m.group();
            if (isCityName(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isCityName(String word) {
        if (word.length() < 3) return false;
        if (word.matches(".*\\d.*")) return false;
        String[] blacklist = {"Условия", "Требования", "Обязанности", "Компания", "Зарплата", "Навыки", "Опыт", "График"};
        for (String bl : blacklist) {
            if (word.equalsIgnoreCase(bl)) return false;
        }
        return true;
    }

    private Integer[] parseSalaryFromText(String text) {
        Integer from = null, to = null;
        if (text == null) return new Integer[]{null, null};
        String normalized = text.replaceAll("\\s", "").toLowerCase();
        Matcher fromMatcher = Pattern.compile("от(\\d+)").matcher(normalized);
        if (fromMatcher.find()) from = Integer.parseInt(fromMatcher.group(1));
        Matcher toMatcher = Pattern.compile("до(\\d+)").matcher(normalized);
        if (toMatcher.find()) to = Integer.parseInt(toMatcher.group(1));
        Matcher rangeMatcher = Pattern.compile("(\\d+)[–-](\\d+)").matcher(normalized);
        if (rangeMatcher.find()) {
            from = Integer.parseInt(rangeMatcher.group(1));
            to = Integer.parseInt(rangeMatcher.group(2));
        }
        return new Integer[]{from, to};
    }

    private LocalDate parseHabrDate(String dateText) {
        try {
            dateText = dateText.toLowerCase().replace("опубликовано", "").trim();
            if (dateText.contains("сегодня")) return LocalDate.now();
            if (dateText.contains("вчера")) return LocalDate.now().minusDays(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM", new Locale("ru"));
            LocalDate date = LocalDate.parse(dateText, formatter);
            return date.withYear(LocalDate.now().getYear());
        } catch (Exception e) {
            return LocalDate.now();
        }
    }

    @Override
    public String getSourceName() {
        return "habr.career";
    }
}