package lt.viko.eif.jguscia.newsScraper.service;
import lt.viko.eif.jguscia.newsScraper.dto.ScrapeResult;
import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import lt.viko.eif.jguscia.newsScraper.repository.ArticleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {
    @Mock
    private ArticleRepository articleRepository;
    @InjectMocks
    private ArticleService articleService;

    // Tests that new parsed articles are saved when their links do not already exist.
    @Test
    void saveParsedArticlesShouldSaveNewArticles() {
        ScrapeResult article = new ScrapeResult(
                "https://news.lt/article-1",
                "Article title",
                "Article body"
        );
        when(articleRepository.existsByLink("https://news.lt/article-1"))
                .thenReturn(false);
        articleService.saveParsedArticles(List.of(article));
        ArgumentCaptor<ArticleEntity> articleCaptor =
                ArgumentCaptor.forClass(ArticleEntity.class);
        verify(articleRepository).save(articleCaptor.capture());
        ArticleEntity savedArticle = articleCaptor.getValue();
        assertThat(savedArticle.getLink()).isEqualTo("https://news.lt/article-1");
        assertThat(savedArticle.getTitle()).isEqualTo("Article title");
        assertThat(savedArticle.getText()).isEqualTo("Article body");
        verify(articleRepository).existsByLink("https://news.lt/article-1");
    }

    // Tests that parsed articles are not saved when their links already exist.
    @Test
    void saveParsedArticlesShouldNotSaveExistingArticles() {
        ScrapeResult article = new ScrapeResult(
                "https://news.lt/article-1",
                "Article title",
                "Article body"
        );
        when(articleRepository.existsByLink("https://news.lt/article-1"))
                .thenReturn(true);
        articleService.saveParsedArticles(List.of(article));
        verify(articleRepository).existsByLink("https://news.lt/article-1");
        verify(articleRepository, never()).save(any(ArticleEntity.class));
    }

    // Tests that multiple parsed articles are checked and only new ones are saved.
    @Test
    void saveParsedArticlesShouldSaveOnlyArticlesThatDoNotExist() {
        ScrapeResult existingArticle = new ScrapeResult(
                "https://news.lt/existing",
                "Existing title",
                "Existing body"
        );
        ScrapeResult newArticle = new ScrapeResult(
                "https://news.lt/new",
                "New title",
                "New body"
        );
        when(articleRepository.existsByLink("https://news.lt/existing"))
                .thenReturn(true);
        when(articleRepository.existsByLink("https://news.lt/new"))
                .thenReturn(false);
        articleService.saveParsedArticles(List.of(existingArticle, newArticle));
        ArgumentCaptor<ArticleEntity> articleCaptor =
                ArgumentCaptor.forClass(ArticleEntity.class);
        verify(articleRepository).save(articleCaptor.capture());
        ArticleEntity savedArticle = articleCaptor.getValue();
        assertThat(savedArticle.getLink()).isEqualTo("https://news.lt/new");
        assertThat(savedArticle.getTitle()).isEqualTo("New title");
        assertThat(savedArticle.getText()).isEqualTo("New body");
        verify(articleRepository).existsByLink("https://news.lt/existing");
        verify(articleRepository).existsByLink("https://news.lt/new");
    }

    // Tests that all saved articles are returned from the repository.
    @Test
    void getAllArticlesShouldReturnAllArticles() {
        ArticleEntity article1 = mock(ArticleEntity.class);
        ArticleEntity article2 = mock(ArticleEntity.class);
        when(articleRepository.findAll())
                .thenReturn(List.of(article1, article2));
        List<ArticleEntity> result = articleService.getAllArticles();
        assertThat(result).containsExactly(article1, article2);
        verify(articleRepository).findAll();
    }

    // Tests that an article is returned when the ID exists.
    @Test
    void getArticleByIdShouldReturnArticleWhenFound() {
        ArticleEntity article = mock(ArticleEntity.class);
        when(articleRepository.findById(1L))
                .thenReturn(Optional.of(article));
        ArticleEntity result = articleService.getArticleById(1L);
        assertThat(result).isEqualTo(article);
        verify(articleRepository).findById(1L);
    }

    // Tests that an exception is thrown when no article exists with the given ID.
    @Test
    void getArticleByIdShouldThrowExceptionWhenArticleNotFound() {
        when(articleRepository.findById(99L))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> articleService.getArticleById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Article not found with id: 99");
        verify(articleRepository).findById(99L);
    }

    // Tests that upvoting an article calls upvote and saves the updated article.
    @Test
    void upvoteArticleShouldUpvoteAndSaveArticleWhenFound() {
        ArticleEntity article = mock(ArticleEntity.class);
        when(articleRepository.findById(1L))
                .thenReturn(Optional.of(article));
        when(articleRepository.save(article))
                .thenReturn(article);
        ArticleEntity result = articleService.upvoteArticle(1L);
        assertThat(result).isEqualTo(article);
        verify(articleRepository).findById(1L);
        verify(article).upvote();
        verify(articleRepository).save(article);
    }

    // Tests that upvoting throws an exception when no article exists with the given ID.
    @Test
    void upvoteArticleShouldThrowExceptionWhenArticleNotFound() {
        when(articleRepository.findById(99L))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> articleService.upvoteArticle(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Article not found with id: 99");
        verify(articleRepository).findById(99L);
        verify(articleRepository, never()).save(any(ArticleEntity.class));
    }

    // Tests that an empty parsed article list does not save anything.
    @Test
    void saveParsedArticlesShouldDoNothingWhenInputIsEmpty() {
        articleService.saveParsedArticles(List.of());
        verifyNoInteractions(articleRepository);
    }
}