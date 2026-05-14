package lt.viko.eif.jguscia.newsScraper.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import java.io.IOException;
/**
 * Service for downloading HTML content from web pages.
 */
@Service
public class Scraper {
    /**
     * Scrapes the HTML content from the given URL.
     *
     * @param url web page URL to scrape
     * @return HTML content of the requested page
     * @throws RuntimeException if the page cannot be scraped
     */
    public String scrapeUrl(String url) {
        try {
            Document document = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(10_000)
                    .get();
            return document.html();
        } catch (IOException e) {
            throw new RuntimeException("Failed to scrape URL: " + url, e);
        }
    }
}
