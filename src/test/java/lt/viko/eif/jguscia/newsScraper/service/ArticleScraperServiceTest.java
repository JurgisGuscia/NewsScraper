package lt.viko.eif.jguscia.newsScraper.service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleScraperServiceTest {
    @Mock
    private Scraper scraper;
    @InjectMocks
    private ArticleScraperService articleScraperService;

    // Tests that each URL is scraped and returned together with its HTML.
    @Test
    void scrapeFullArticlesShouldScrapeAllUrlsAndReturnScrapedPages() {
        List<String> urls = List.of(
                "https://news.lt/article-1",
                "https://news.lt/article-2"
        );
        when(scraper.scrapeUrl("https://news.lt/article-1"))
                .thenReturn("<html>Article 1</html>");
        when(scraper.scrapeUrl("https://news.lt/article-2"))
                .thenReturn("<html>Article 2</html>");
        List<ArticleScraperService.ScrapedPage> result =
                articleScraperService.scrapeFullArticles(urls);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).url()).isEqualTo("https://news.lt/article-1");
        assertThat(result.get(0).html()).isEqualTo("<html>Article 1</html>");
        assertThat(result.get(1).url()).isEqualTo("https://news.lt/article-2");
        assertThat(result.get(1).html()).isEqualTo("<html>Article 2</html>");
        verify(scraper).scrapeUrl("https://news.lt/article-1");
        verify(scraper).scrapeUrl("https://news.lt/article-2");
    }

    // Tests that an empty URL list returns an empty result and does not call the scraper.
    @Test
    void scrapeFullArticlesShouldReturnEmptyListWhenInputIsEmpty() {
        List<ArticleScraperService.ScrapedPage> result =
                articleScraperService.scrapeFullArticles(List.of());
        assertThat(result).isEmpty();
        verifyNoInteractions(scraper);
    }

    // Tests that duplicate URLs are scraped separately because this service does not filter duplicates.
    @Test
    void scrapeFullArticlesShouldScrapeDuplicateUrlsSeparately() {
        List<String> urls = List.of(
                "https://news.lt/article-1",
                "https://news.lt/article-1"
        );
        when(scraper.scrapeUrl("https://news.lt/article-1"))
                .thenReturn("<html>Article 1</html>");
        List<ArticleScraperService.ScrapedPage> result =
                articleScraperService.scrapeFullArticles(urls);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).url()).isEqualTo("https://news.lt/article-1");
        assertThat(result.get(0).html()).isEqualTo("<html>Article 1</html>");
        assertThat(result.get(1).url()).isEqualTo("https://news.lt/article-1");
        assertThat(result.get(1).html()).isEqualTo("<html>Article 1</html>");
        verify(scraper, times(2)).scrapeUrl("https://news.lt/article-1");
    }
}