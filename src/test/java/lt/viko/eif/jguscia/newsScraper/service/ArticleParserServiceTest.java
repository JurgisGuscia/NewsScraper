package lt.viko.eif.jguscia.newsScraper.service;
import lt.viko.eif.jguscia.newsScraper.dto.ScrapeResult;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class ArticleParserServiceTest {
    private final ArticleParserService articleParserService = new ArticleParserService();

    // Tests that an Lrytas article page is parsed into a ScrapeResult.
    @Test
    void parseShouldParseLrytasArticle() {
        String html = """
                <html>
                    <body>
                        <div class="summary">Lrytas article title</div>
                        <p class="custom-text text-black-custom text-xl">First paragraph.</p>
                        <div class="custom-text text-black-custom text-xl">Second paragraph.</div>
                    </body>
                </html>
                """;
        ArticleScraperService.ScrapedPage scrapedPage =
                new ArticleScraperService.ScrapedPage(
                        "https://www.lrytas.lt/example-article",
                        html
                );
        List<ScrapeResult> result =
                articleParserService.parse(List.of(scrapedPage));
        assertThat(result).hasSize(1);
        ScrapeResult scrapeResult = result.get(0);
        assertThat(scrapeResult.getLink()).isEqualTo("https://www.lrytas.lt/example-article");
        assertThat(scrapeResult.getTitle()).isEqualTo("Lrytas article title");
        assertThat(scrapeResult.getBody()).isEqualTo("First paragraph. Second paragraph.");
    }

    // Tests that a Delfi article page is parsed into a ScrapeResult.
    @Test
    void parseShouldParseDelfiArticle() {
        String html = """
                <html>
                    <body>
                        <h1 class="article-info__title">Delfi article title</h1>
                        <div class="fragment fragment-html fragment-html--paragraph">
                            <p>First Delfi paragraph.</p>
                        </div>
                        <div class="fragment fragment-html fragment-html--paragraph">
                            <p>Second Delfi paragraph.</p>
                        </div>
                    </body>
                </html>
                """;
        ArticleScraperService.ScrapedPage scrapedPage =
                new ArticleScraperService.ScrapedPage(
                        "https://www.delfi.lt/example-article",
                        html
                );
        List<ScrapeResult> result =
                articleParserService.parse(List.of(scrapedPage));
        assertThat(result).hasSize(1);
        ScrapeResult scrapeResult = result.get(0);
        assertThat(scrapeResult.getLink()).isEqualTo("https://www.delfi.lt/example-article");
        assertThat(scrapeResult.getTitle()).isEqualTo("Delfi article title");
        assertThat(scrapeResult.getBody()).isEqualTo("First Delfi paragraph. Second Delfi paragraph.");
    }

    // Tests that a Respublika article page is parsed into a ScrapeResult.
    @Test
    void parseShouldParseRespublikaArticle() {
        String html = """
                <html>
                    <body>
                        <h1 class="news_title_red_link">Respublika article title</h1>
                        <div id="p2">
                            <p>Skipped paragraph 1.</p>
                            <p>Skipped paragraph 2.</p>
                            <p>First Respublika paragraph.</p>
                            <p>Second Respublika paragraph.</p>
                        </div>
                    </body>
                </html>
                """;
        ArticleScraperService.ScrapedPage scrapedPage =
                new ArticleScraperService.ScrapedPage(
                        "https://www.respublika.lt/example-article",
                        html
                );
        List<ScrapeResult> result =
                articleParserService.parse(List.of(scrapedPage));
        assertThat(result).hasSize(1);
        ScrapeResult scrapeResult = result.get(0);
        assertThat(scrapeResult.getLink()).isEqualTo("https://www.respublika.lt/example-article");
        assertThat(scrapeResult.getTitle()).isEqualTo("Respublika article title");
        assertThat(scrapeResult.getBody()).isEqualTo("First Respublika paragraph. Second Respublika paragraph.");
    }

    // Tests that multiple article pages are parsed into multiple ScrapeResults.
    @Test
    void parseShouldParseMultipleArticles() {
        ArticleScraperService.ScrapedPage lrytasPage =
                new ArticleScraperService.ScrapedPage(
                        "https://www.lrytas.lt/article-1",
                        """
                        <div class="summary">Lrytas title</div>
                        <p class="custom-text text-black-custom text-xl">Lrytas body.</p>
                        """
                );
        ArticleScraperService.ScrapedPage delfiPage =
                new ArticleScraperService.ScrapedPage(
                        "https://www.delfi.lt/article-2",
                        """
                        <h1 class="article-info__title">Delfi title</h1>
                        <div class="fragment fragment-html fragment-html--paragraph">
                            <p>Delfi body.</p>
                        </div>
                        """
                );
        List<ScrapeResult> result =
                articleParserService.parse(List.of(lrytasPage, delfiPage));
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getLink()).isEqualTo("https://www.lrytas.lt/article-1");
        assertThat(result.get(0).getTitle()).isEqualTo("Lrytas title");
        assertThat(result.get(0).getBody()).isEqualTo("Lrytas body.");
        assertThat(result.get(1).getLink()).isEqualTo("https://www.delfi.lt/article-2");
        assertThat(result.get(1).getTitle()).isEqualTo("Delfi title");
        assertThat(result.get(1).getBody()).isEqualTo("Delfi body.");
    }

    // Tests that unsupported article URLs are ignored.
    @Test
    void parseShouldIgnoreUnsupportedUrls() {
        ArticleScraperService.ScrapedPage scrapedPage =
                new ArticleScraperService.ScrapedPage(
                        "https://www.unknown-news.lt/article",
                        """
                        <h1>Unknown article title</h1>
                        <p>Unknown body.</p>
                        """
                );
        List<ScrapeResult> result =
                articleParserService.parse(List.of(scrapedPage));

        assertThat(result).isEmpty();
    }

    // Tests that an empty input list returns an empty result.
    @Test
    void parseShouldReturnEmptyListWhenInputIsEmpty() {
        List<ScrapeResult> result =
                articleParserService.parse(List.of());
        assertThat(result).isEmpty();
    }
}