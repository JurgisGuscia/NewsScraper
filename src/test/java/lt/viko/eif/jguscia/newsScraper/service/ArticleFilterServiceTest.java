package lt.viko.eif.jguscia.newsScraper.service;
import lt.viko.eif.jguscia.newsScraper.repository.ArticleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleFilterServiceTest {
    @Mock
    private ArticleRepository articleRepository;
    @InjectMocks
    private ArticleFilterService articleFilterService;

    // Tests that duplicate URLs are removed and only new URLs are returned.
    @Test
    void filterNewUrlsShouldRemoveDuplicatesAndReturnOnlyNewUrls() {
        List<String> urls = List.of(
                "https://news.lt/article-1",
                "https://news.lt/article-1",
                "https://news.lt/article-2",
                "https://news.lt/article-3"
        );
        when(articleRepository.existsByLink("https://news.lt/article-1"))
                .thenReturn(false);
        when(articleRepository.existsByLink("https://news.lt/article-2"))
                .thenReturn(true);
        when(articleRepository.existsByLink("https://news.lt/article-3"))
                .thenReturn(false);
        List<String> result = articleFilterService.filterNewUrls(urls);
        assertThat(result).containsExactly(
                "https://news.lt/article-1",
                "https://news.lt/article-3"
        );
        verify(articleRepository).existsByLink("https://news.lt/article-1");
        verify(articleRepository).existsByLink("https://news.lt/article-2");
        verify(articleRepository).existsByLink("https://news.lt/article-3");
    }

    // Tests that already saved URLs are not returned.
    @Test
    void filterNewUrlsShouldNotReturnExistingUrls() {
        List<String> urls = List.of(
                "https://news.lt/article-1",
                "https://news.lt/article-2"
        );
        when(articleRepository.existsByLink("https://news.lt/article-1"))
                .thenReturn(true);
        when(articleRepository.existsByLink("https://news.lt/article-2"))
                .thenReturn(true);
        List<String> result = articleFilterService.filterNewUrls(urls);
        assertThat(result).isEmpty();
        verify(articleRepository).existsByLink("https://news.lt/article-1");
        verify(articleRepository).existsByLink("https://news.lt/article-2");
    }

    // Tests that all new URLs are returned when none already exist.
    @Test
    void filterNewUrlsShouldReturnAllUrlsWhenNoneExist() {
        List<String> urls = List.of(
                "https://news.lt/article-1",
                "https://news.lt/article-2"
        );
        when(articleRepository.existsByLink("https://news.lt/article-1"))
                .thenReturn(false);
        when(articleRepository.existsByLink("https://news.lt/article-2"))
                .thenReturn(false);
        List<String> result = articleFilterService.filterNewUrls(urls);
        assertThat(result).containsExactly(
                "https://news.lt/article-1",
                "https://news.lt/article-2"
        );
        verify(articleRepository).existsByLink("https://news.lt/article-1");
        verify(articleRepository).existsByLink("https://news.lt/article-2");
    }

    // Tests that an empty input list returns an empty result.
    @Test
    void filterNewUrlsShouldReturnEmptyListWhenInputIsEmpty() {
        List<String> result = articleFilterService.filterNewUrls(List.of());
        assertThat(result).isEmpty();
        verifyNoInteractions(articleRepository);
    }
}