package lt.viko.eif.jguscia.newsScraper.controller;

import jakarta.servlet.http.HttpServletRequest;
import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import lt.viko.eif.jguscia.newsScraper.entity.ReadLaterEntity;
import lt.viko.eif.jguscia.newsScraper.service.ArticleService;
import lt.viko.eif.jguscia.newsScraper.service.ReadLaterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticlesControllerTest {
    @Mock
    private ArticleService articleService;
    @Mock
    private ReadLaterService readLaterService;
    @Mock
    private HttpServletRequest request;
    @InjectMocks
    private ArticlesController articlesController;
    // Tests that all articles are returned with article and collection HATEOAS links.
    @Test
    void getAllArticlesShouldReturnAllArticlesWithLinks() {
        ArticleEntity article1 = createArticle(1L);
        ArticleEntity article2 = createArticle(2L);
        when(articleService.getAllArticles()).thenReturn(List.of(article1, article2));
        CollectionModel<EntityModel<ArticleEntity>> result =
                articlesController.getAllArticles();
        assertThat(result.getContent()).hasSize(2);
        EntityModel<ArticleEntity> firstArticleModel =
                result.getContent().iterator().next();
        assertThat(firstArticleModel.getContent()).isEqualTo(article1);
        assertThat(firstArticleModel.getLink("self")).isPresent();
        assertThat(firstArticleModel.getLink("upvote")).isPresent();
        assertThat(firstArticleModel.getLink("readLater")).isPresent();
        assertThat(result.getLink("self")).isPresent();
        assertThat(result.getLink("refresh")).isPresent();
        assertThat(result.getLink("readLater")).isPresent();
        verify(articleService).getAllArticles();
        verifyNoInteractions(readLaterService);
    }

    // Tests that one article is returned by ID with the correct HATEOAS links.
    @Test
    void getArticleByIdShouldReturnArticleWithLinks() {
        ArticleEntity article = createArticle(1L);
        when(articleService.getArticleById(1L)).thenReturn(article);
        EntityModel<ArticleEntity> result =
                articlesController.getArticleById(1L);
        assertThat(result.getContent()).isEqualTo(article);
        assertThat(result.getLink("self")).isPresent();
        assertThat(result.getLink("articles")).isPresent();
        assertThat(result.getLink("upvote")).isPresent();
        assertThat(result.getLink("readLater")).isPresent();
        verify(articleService).getArticleById(1L);
        verifyNoInteractions(readLaterService);
    }

    // Tests that upvoting an article returns the updated article and related links.
    @Test
    void upvoteArticleShouldReturnUpdatedArticleWithLinks() {
        ArticleEntity article = mock(ArticleEntity.class);
        when(articleService.upvoteArticle(1L)).thenReturn(article);
        EntityModel<ArticleEntity> result =
                articlesController.upvoteArticle(1L);
        assertThat(result.getContent()).isEqualTo(article);
        assertThat(result.getLink("self")).isPresent();
        assertThat(result.getLink("articles")).isPresent();
        assertThat(result.getLink("upvote")).isPresent();
        verify(articleService).upvoteArticle(1L);
        verifyNoInteractions(readLaterService);
    }

    // Tests that adding to read-later uses the request IP address and returns the created record.
    @Test
    void addToReadLaterShouldUseUserIpAddressAndReturnReadLaterEntity() {
        ReadLaterEntity readLater = createReadLater();
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(readLaterService.addToReadLater(5L, "127.0.0.1"))
                .thenReturn(readLater);
        EntityModel<ReadLaterEntity> result =
                articlesController.addToReadLater(5L, request);
        assertThat(result.getContent()).isEqualTo(readLater);
        assertThat(result.getLink("article")).isPresent();
        assertThat(result.getLink("readLater")).isPresent();
        verify(request).getRemoteAddr();
        verify(readLaterService).addToReadLater(5L, "127.0.0.1");
        verifyNoInteractions(articleService);
    }

    // Tests that read-later articles are returned for the current user's IP address.
    @Test
    void getReadLaterShouldReturnArticlesSavedForUserIpAddress() {
        ArticleEntity article = createArticle(10L);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(readLaterService.getReadLaterArticles("127.0.0.1"))
                .thenReturn(List.of(article));
        CollectionModel<EntityModel<ArticleEntity>> result =
                articlesController.getReadLater(request);
        assertThat(result.getContent()).hasSize(1);
        EntityModel<ArticleEntity> articleModel =
                result.getContent().iterator().next();
        assertThat(articleModel.getContent()).isEqualTo(article);
        assertThat(articleModel.getLink("self")).isPresent();
        assertThat(articleModel.getLink("upvote")).isPresent();
        assertThat(articleModel.getLink("removeFromReadLater")).isPresent();
        assertThat(result.getLink("self")).isPresent();
        assertThat(result.getLink("articles")).isPresent();
        verify(request).getRemoteAddr();
        verify(readLaterService).getReadLaterArticles("127.0.0.1");
        verifyNoInteractions(articleService);
    }

    // Tests that removing from read-later deletes the article and returns the updated list.
    @Test
    void removeFromReadLaterShouldRemoveArticleAndReturnUpdatedReadLaterList() {
        ArticleEntity remainingArticle = createArticle(2L);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(readLaterService.getReadLaterArticles("127.0.0.1"))
                .thenReturn(List.of(remainingArticle));
        CollectionModel<EntityModel<ArticleEntity>> result =
                articlesController.removeFromReadLater(1L, request);
        assertThat(result.getContent()).hasSize(1);
        EntityModel<ArticleEntity> articleModel =
                result.getContent().iterator().next();
        assertThat(articleModel.getContent()).isEqualTo(remainingArticle);
        assertThat(articleModel.getLink("self")).isPresent();
        assertThat(articleModel.getLink("upvote")).isPresent();
        assertThat(result.getLink("readLater")).isPresent();
        assertThat(result.getLink("articles")).isPresent();
        verify(request).getRemoteAddr();
        verify(readLaterService).removeFromReadLater(1L, "127.0.0.1");
        verify(readLaterService).getReadLaterArticles("127.0.0.1");
        verifyNoInteractions(articleService);
    }

    private ArticleEntity createArticle(Long id) {
        ArticleEntity article = mock(ArticleEntity.class);
        when(article.getId()).thenReturn(id);
        return article;
    }

    private ReadLaterEntity createReadLater() {
        return mock(ReadLaterEntity.class);
    }
}