package com.aggregator.parser;

import com.aggregator.model.Vacancy;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HhApiClient implements Parser {

    @Override
    public String getSourceName() {
        return "hh.ru";
    }

    public List<Vacancy> fetchVacancies(String keyword) throws Exception {
        String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String rssUrl = "https://hh.ru/search/vacancy/rss?text=" + encoded + "&area=113";
        List<Vacancy> vacancies = new ArrayList<>();

        URL urlObj = new URL(rssUrl);
        HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
        try (InputStream in = conn.getInputStream()) {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in);
            NodeList items = doc.getElementsByTagName("item");

            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                Vacancy v = new Vacancy();

                String title = getElementText(item, "title");
                v.setTitle(title);
                v.setUrl(getElementText(item, "link"));

                String description = cleanHtml(getElementText(item, "description"));
                v.setDescription(description);

                String company = extractCompanyFromDescription(description);
                if (company == null) {
                    String author = getElementText(item, "author");
                    company = extractCompanyFromAuthor(author);
                }
                v.setCompany(company != null ? company : "Не указана");

                String city = extractCityFromDescription(description);
                if (city == null) {
                    city = extractCityFromTitle(title);
                }
                v.setCity(city != null ? city : "Не указан");

                Integer[] salary = extractSalaryFromDescription(description);
                v.setSalaryFrom(salary[0]);
                v.setSalaryTo(salary[1]);

                LocalDate pubDate = parseDateFromDescription(description);
                if (pubDate == null) {
                    String rssDate = getElementText(item, "pubDate");
                    pubDate = parseRssDate(rssDate);
                }
                v.setPublishedDate(pubDate);

                vacancies.add(v);
            }
        }
        return vacancies;
    }

    private String getElementText(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return "";
        return nodes.item(0).getTextContent();
    }

    private String extractCompanyFromAuthor(String author) {
        if (author == null || author.isBlank()) return null;
        int idx = author.indexOf('(');
        if (idx > 0) return author.substring(0, idx).trim();
        return author.trim();
    }

    private String extractCompanyFromDescription(String desc) {
        if (desc == null) return null;
        Pattern p = Pattern.compile("Вакансия компании:\\s*([^\\n\\r]+?)(?:\\s+Создана|\\s+Регион|$)");
        Matcher m = p.matcher(desc);
        if (m.find()) {
            return m.group(1).trim();
        }
        p = Pattern.compile("Компания:\\s*([^\\n\\r]+?)(?:\\s+Создана|\\s+Регион|$)");
        m = p.matcher(desc);
        if (m.find()) {
            return m.group(1).trim();
        }
        return null;
    }

> Эмиль:
private String extractCityFromDescription(String desc) {
        if (desc == null) return null;
        Pattern p = Pattern.compile("Регион:\\s*([А-Яа-яёЁ\\s-]+?)(?:\\s+Предполагаемый|$)");
        Matcher m = p.matcher(desc);
        if (m.find()) {
            return m.group(1).trim();
        }
        p = Pattern.compile("Город:\\s*([А-Яа-яёЁ\\s-]+?)(?:\\s+Предполагаемый|$)");
        m = p.matcher(desc);
        if (m.find()) {
            return m.group(1).trim();
        }
        return null;
    }

    private String extractCityFromTitle(String title) {
        if (title == null) return null;
        Pattern p = Pattern.compile("[(\\(\\[]([А-Яа-яёЁ\\s-]+)[)\\]\\s]*$");
        Matcher m = p.matcher(title);
        if (m.find()) {
            return m.group(1).trim();
        }
        return null;
    }

    private LocalDate parseDateFromDescription(String desc) {
        if (desc == null) return null;
        Pattern p = Pattern.compile("Создана:\\s*(\\d{2}\\.\\d{2}\\.\\d{4})");
        Matcher m = p.matcher(desc);
        if (m.find()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
                return LocalDate.parse(m.group(1), formatter);
            } catch (Exception e) {}
        }
        p = Pattern.compile("Дата:\\s*(\\d{4}-\\d{2}-\\d{2})");
        m = p.matcher(desc);
        if (m.find()) {
            try {
                return LocalDate.parse(m.group(1));
            } catch (Exception e) {}
        }
        return null;
    }

    private LocalDate parseRssDate(String pubDate) {
        if (pubDate == null || pubDate.isBlank()) return LocalDate.now();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);
            return LocalDate.parse(pubDate, formatter);
        } catch (Exception e) {
            return LocalDate.now();
        }
    }

    private Integer[] extractSalaryFromDescription(String text) {
        Integer from = null;
        Integer to = null;
        if (text == null) return new Integer[]{null, null};

        String normalized = text.replaceAll("\\s", "");
        Pattern fromPattern = Pattern.compile("от(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher fromMatcher = fromPattern.matcher(normalized);
        if (fromMatcher.find()) {
            from = Integer.parseInt(fromMatcher.group(1));
        }
        Pattern toPattern = Pattern.compile("до(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher toMatcher = toPattern.matcher(normalized);
        if (toMatcher.find()) {
            to = Integer.parseInt(toMatcher.group(1));
        }
        Pattern rangePattern = Pattern.compile("(\\d+)[–-](\\d+)");
        Matcher rangeMatcher = rangePattern.matcher(normalized);
        if (rangeMatcher.find()) {
            from = Integer.parseInt(rangeMatcher.group(1));
            to = Integer.parseInt(rangeMatcher.group(2));
        }
        return new Integer[]{from, to};
    }

    private String cleanHtml(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]*>", "")
                .replaceAll("&nbsp;", " ")
                .replaceAll("&quot;", "\"")
                .replaceAll("&amp;", "&")
                .trim();
    }
}