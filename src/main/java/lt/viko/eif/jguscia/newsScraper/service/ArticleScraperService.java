package lt.viko.eif.jguscia.newsScraper.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 * Service for scraping full article pages from article URLs.
 */
@Service
public class ArticleScraperService {
    private final Scraper scraper;
    /**
     * Creates an article scraper service with the given scraper.
     *
     * @param scraper service used to download page HTML
     */
    ArticleScraperService(Scraper scraper){
        this.scraper = scraper;
    }
    /**
     * Contains the original article URL and its scraped HTML content.
     *
     * @param url original article URL
     * @param html scraped article HTML
     */
    public record ScrapedPage(String url, String html) {
    }
    /**
     * Scrapes full article pages asynchronously using a fixed thread pool.
     *
     * @param urls article URLs to scrape
     * @return list of scraped pages containing URLs and HTML content
     */
    public List<ScrapedPage> scrapeFullArticles(List<String> urls) {
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<CompletableFuture<ScrapedPage>> futures = new ArrayList<>();
            for (String url : urls) {
                CompletableFuture<ScrapedPage> future = CompletableFuture.supplyAsync(() -> {
                    String html = scraper.scrapeUrl(url);
                    return new ScrapedPage(url, html);
                }, executor);

                futures.add(future);
            }
            List<ScrapedPage> response = new ArrayList<>();
            for (CompletableFuture<ScrapedPage> future : futures) {
                response.add(future.join());
            }
            return response;

        } finally {
            executor.shutdown();
        }
    }
}
