package lt.viko.eif.jguscia.newsScraper.controller;

import lt.viko.eif.jguscia.newsScraper.dto.ScrapeResult;
import lt.viko.eif.jguscia.newsScraper.service.ArticleFilterService;
import lt.viko.eif.jguscia.newsScraper.service.ArticleParserService;
import lt.viko.eif.jguscia.newsScraper.service.ArticleScraperService;
import lt.viko.eif.jguscia.newsScraper.service.ArticleService;
import lt.viko.eif.jguscia.newsScraper.service.DelfiListParser;
import lt.viko.eif.jguscia.newsScraper.service.RespublikaListParser;
import lt.viko.eif.jguscia.newsScraper.service.RytasListParser;
import lt.viko.eif.jguscia.newsScraper.service.Scraper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScrapeControllerTest {

    @Mock
    private Scraper scraper;

    @Mock
    private RytasListParser rytasListParser;

    @Mock
    private DelfiListParser delfiListParser;

    @Mock
    private RespublikaListParser respublikaListParser;

    @Mock
    private ArticleFilterService articleFilterService;

    @Mock
    private ArticleScraperService articleScraperService;

    @Mock
    private ArticleParserService articleParserService;

    @Mock
    private ArticleService articleService;

    @InjectMocks
    private ScrapeController scrapeController;

    // Tests that scraper loads HTML from all supported news sources.
    @Test
    void scrapeShouldLoadHtmlFromAllSources() {
        when(scraper.scrapeUrl("https://www.lrytas.lt/naujausi"))
                .thenReturn("rytas html");
        when(scraper.scrapeUrl("https://www.delfi.lt/paieska/"))
                .thenReturn("delfi html");
        when(scraper.scrapeUrl("https://www.respublika.lt/lt/naujienos/"))
                .thenReturn("respublika html");

        when(rytasListParser.parse("rytas html")).thenReturn(List.of());
        when(delfiListParser.parse("delfi html")).thenReturn(List.of());
        when(respublikaListParser.parse("respublika html")).thenReturn(List.of());
        when(articleFilterService.filterNewUrls(List.of())).thenReturn(List.of());
        when(articleScraperService.scrapeFullArticles(List.of())).thenReturn(List.of());
        when(articleParserService.parse(List.of())).thenReturn(List.of());

        scrapeController.scrape();

        verify(scraper).scrapeUrl("https://www.lrytas.lt/naujausi");
        verify(scraper).scrapeUrl("https://www.delfi.lt/paieska/");
        verify(scraper).scrapeUrl("https://www.respublika.lt/lt/naujienos/");
    }

    // Tests that parsed URLs from all sources are combined and filtered.
    @Test
    void scrapeShouldCombineParsedUrlsAndFilterOnlyNewUrls() {
        when(scraper.scrapeUrl("https://www.lrytas.lt/naujausi"))
                .thenReturn("rytas html");
        when(scraper.scrapeUrl("https://www.delfi.lt/paieska/"))
                .thenReturn("delfi html");
        when(scraper.scrapeUrl("https://www.respublika.lt/lt/naujienos/"))
                .thenReturn("respublika html");

        when(rytasListParser.parse("rytas html"))
                .thenReturn(List.of("https://lrytas.lt/article-1"));
        when(delfiListParser.parse("delfi html"))
                .thenReturn(List.of("https://delfi.lt/article-2"));
        when(respublikaListParser.parse("respublika html"))
                .thenReturn(List.of("https://respublika.lt/article-3"));

        List<String> allParsedUrls = List.of(
                "https://lrytas.lt/article-1",
                "https://delfi.lt/article-2",
                "https://respublika.lt/article-3"
        );

        List<String> newUrls = List.of(
                "https://lrytas.lt/article-1",
                "https://delfi.lt/article-2"
        );

        when(articleFilterService.filterNewUrls(allParsedUrls))
                .thenReturn(newUrls);
        when(articleScraperService.scrapeFullArticles(newUrls))
                .thenReturn(List.of());
        when(articleParserService.parse(List.of()))
                .thenReturn(List.of());

        scrapeController.scrape();

        verify(articleFilterService).filterNewUrls(allParsedUrls);
    }

    // Tests that new URLs are scraped as full article pages.
    @Test
    void scrapeShouldScrapeFullArticlesFromNewUrls() {
        List<String> newUrls = List.of(
                "https://lrytas.lt/article-1",
                "https://delfi.lt/article-2"
        );

        when(scraper.scrapeUrl(anyString())).thenReturn("html");

        when(rytasListParser.parse("html")).thenReturn(List.of("https://lrytas.lt/article-1"));
        when(delfiListParser.parse("html")).thenReturn(List.of("https://delfi.lt/article-2"));
        when(respublikaListParser.parse("html")).thenReturn(List.of());

        when(articleFilterService.filterNewUrls(List.of(
                "https://lrytas.lt/article-1",
                "https://delfi.lt/article-2"
        ))).thenReturn(newUrls);

        when(articleScraperService.scrapeFullArticles(newUrls))
                .thenReturn(List.of());

        when(articleParserService.parse(List.of()))
                .thenReturn(List.of());

        scrapeController.scrape();

        verify(articleScraperService).scrapeFullArticles(newUrls);
    }

    // Tests that scraped article pages are parsed and saved.
    @Test
    void scrapeShouldParseAndSaveScrapedArticles() {
        ArticleScraperService.ScrapedPage scrapedPage =
                mock(ArticleScraperService.ScrapedPage.class);

        ScrapeResult scrapeResult = mock(ScrapeResult.class);

        List<String> newUrls = List.of("https://lrytas.lt/article-1");
        List<ArticleScraperService.ScrapedPage> scrapedPages = List.of(scrapedPage);
        List<ScrapeResult> parsedResults = List.of(scrapeResult);

        when(scraper.scrapeUrl(anyString())).thenReturn("html");

        when(rytasListParser.parse("html")).thenReturn(List.of("https://lrytas.lt/article-1"));
        when(delfiListParser.parse("html")).thenReturn(List.of());
        when(respublikaListParser.parse("html")).thenReturn(List.of());

        when(articleFilterService.filterNewUrls(newUrls)).thenReturn(newUrls);
        when(articleScraperService.scrapeFullArticles(newUrls)).thenReturn(scrapedPages);
        when(articleParserService.parse(scrapedPages)).thenReturn(parsedResults);

        CollectionModel<ScrapeResult> result = scrapeController.scrape();

        assertThat(result.getContent()).containsExactly(scrapeResult);

        verify(articleParserService).parse(scrapedPages);
        verify(articleService).saveParsedArticles(parsedResults);
    }

    // Tests that scrape returns parsed articles with HATEOAS links.
    @Test
    void scrapeShouldReturnParsedArticlesWithLinks() {
        ScrapeResult scrapeResult = mock(ScrapeResult.class);

        List<ScrapeResult> parsedResults = List.of(scrapeResult);

        when(scraper.scrapeUrl(anyString())).thenReturn("html");

        when(rytasListParser.parse("html")).thenReturn(List.of());
        when(delfiListParser.parse("html")).thenReturn(List.of());
        when(respublikaListParser.parse("html")).thenReturn(List.of());

        when(articleFilterService.filterNewUrls(List.of())).thenReturn(List.of());
        when(articleScraperService.scrapeFullArticles(List.of())).thenReturn(List.of());
        when(articleParserService.parse(List.of())).thenReturn(parsedResults);

        CollectionModel<ScrapeResult> result = scrapeController.scrape();

        assertThat(result.getContent()).containsExactly(scrapeResult);
        assertThat(result.getLink("refresh")).isPresent();
        assertThat(result.getLink("articles")).isPresent();

        verify(articleService).saveParsedArticles(parsedResults);
    }
}