package lt.viko.eif.jguscia.newsScraper.controller;

import lt.viko.eif.jguscia.newsScraper.dto.ScrapeResult;
import lt.viko.eif.jguscia.newsScraper.service.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
/**
 * Controller responsible for refreshing scraped news articles from supported sources.
 */
@RestController
@RequestMapping("/scraper/refresh")
public class ScrapeController {

    private final Scraper scraper;
    private final RytasListParser rytasListParser;
    private final DelfiListParser delfiListParser;
    private final RespublikaListParser respublikaListParser;
    private final ArticleFilterService articleFilterService;
    private final ArticleScraperService articleScraperService;
    private final ArticleParserService articleParserService;
    private final ArticleService articleService;
    /**
     * Creates a new scrape controller with the required scraping and article services.
     *
     * @param scraper service used to download page HTML
     * @param rytasListParser parser for extracting article links from Lrytas
     * @param delfiListParser parser for extracting article links from Delfi
     * @param respublikaListParser parser for extracting article links from Respublika
     * @param articleFilterService service used to filter already saved article URLs
     * @param articleScraperService service used to scrape full article pages
     * @param articleParserService service used to parse scraped article pages
     * @param articleService service used to save parsed articles
     */
    public ScrapeController(Scraper scraper, RytasListParser rytasListParser, DelfiListParser delfiListParser,
                            RespublikaListParser respublikaListParser, ArticleFilterService articleFilterService,
                            ArticleScraperService articleScraperService, ArticleParserService articleParserService,
                            ArticleService articleService){
        this.scraper = scraper;
        this.rytasListParser = rytasListParser;
        this.delfiListParser = delfiListParser;
        this.respublikaListParser = respublikaListParser;
        this.articleFilterService = articleFilterService;
        this.articleScraperService = articleScraperService;
        this.articleParserService = articleParserService;
        this.articleService = articleService;
    }
    /**
     * Scrapes latest article links, filters new URLs, parses full article data, and saves the results.
     *
     * @return collection model containing scraped article results and related HATEOAS links
     */
    @GetMapping
    public CollectionModel<ScrapeResult> scrape() {
        String rytasUrl = "https://www.lrytas.lt/naujausi";
        String delfiUrl = "https://www.delfi.lt/paieska/";
        String respublikaUrl = "https://www.respublika.lt/lt/naujienos/";

        CompletableFuture <String> rytas = CompletableFuture.supplyAsync(() ->
                scraper.scrapeUrl(rytasUrl)
        );
        CompletableFuture<String> delfi = CompletableFuture.supplyAsync(() ->
                scraper.scrapeUrl(delfiUrl)
        );
        CompletableFuture<String> respublika = CompletableFuture.supplyAsync(() ->
                scraper.scrapeUrl(respublikaUrl)
        );
        String rytasHtml = rytas.join();
        String delfiHtml = delfi.join();
        String respublikaHtml = respublika.join();
        List<String> rytasParsedUrls = rytasListParser.parse(rytasHtml);
        List<String> delfiParsedUrls = delfiListParser.parse(delfiHtml);
        List<String> respublikasParsedUrls = respublikaListParser.parse(respublikaHtml);

        List<String> allParsedUrls = new ArrayList<>();
        allParsedUrls.addAll(rytasParsedUrls);
        allParsedUrls.addAll(delfiParsedUrls);
        allParsedUrls.addAll(respublikasParsedUrls);

        List<String> newUrlsList = articleFilterService.filterNewUrls(allParsedUrls);

        List<ArticleScraperService.ScrapedPage> fullArticleData = articleScraperService.scrapeFullArticles(newUrlsList);
        List<ScrapeResult> fullArticleDataParsed = articleParserService.parse(fullArticleData);
        articleService.saveParsedArticles(fullArticleDataParsed);
        return CollectionModel.of(
                fullArticleDataParsed,
                linkTo(methodOn(ScrapeController.class).scrape()).withRel("refresh"),
                linkTo(methodOn(ArticlesController.class).getAllArticles()).withRel("articles")
        );
    }
}
