package lt.viko.eif.jguscia.newsScraper.service;
import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import lt.viko.eif.jguscia.newsScraper.entity.ReadLaterEntity;
import lt.viko.eif.jguscia.newsScraper.repository.ArticleRepository;
import lt.viko.eif.jguscia.newsScraper.repository.ReadLaterRepository;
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
class ReadLaterServiceTest {
    @Mock
    private ReadLaterRepository readLaterRepository;
    @Mock
    private ArticleRepository articleRepository;
    @InjectMocks
    private ReadLaterService readLaterService;

    // Tests that an article is added to read-later when it exists and is not already saved.
    @Test
    void addToReadLaterShouldSaveArticleWhenArticleExistsAndIsNotAlreadySaved() {
        ArticleEntity article = mock(ArticleEntity.class);
        ReadLaterEntity savedReadLater = mock(ReadLaterEntity.class);
        when(articleRepository.findById(1L))
                .thenReturn(Optional.of(article));
        when(readLaterRepository.existsByIpAddressAndArticleId("127.0.0.1", 1L))
                .thenReturn(false);
        when(readLaterRepository.save(any(ReadLaterEntity.class)))
                .thenReturn(savedReadLater);
        ReadLaterEntity result =
                readLaterService.addToReadLater(1L, "127.0.0.1");
        assertThat(result).isEqualTo(savedReadLater);
        ArgumentCaptor<ReadLaterEntity> readLaterCaptor =
                ArgumentCaptor.forClass(ReadLaterEntity.class);
        verify(readLaterRepository).save(readLaterCaptor.capture());
        ReadLaterEntity capturedReadLater = readLaterCaptor.getValue();
        assertThat(capturedReadLater.getIpAddress()).isEqualTo("127.0.0.1");
        assertThat(capturedReadLater.getArticle()).isEqualTo(article);
        verify(articleRepository).findById(1L);
        verify(readLaterRepository).existsByIpAddressAndArticleId("127.0.0.1", 1L);
    }

    // Tests that adding to read-later throws an exception when the article does not exist.
    @Test
    void addToReadLaterShouldThrowExceptionWhenArticleDoesNotExist() {
        when(articleRepository.findById(99L))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> readLaterService.addToReadLater(99L, "127.0.0.1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Article not found with id: 99");
        verify(articleRepository).findById(99L);
        verify(readLaterRepository, never())
                .existsByIpAddressAndArticleId(anyString(), anyLong());
        verify(readLaterRepository, never()).save(any(ReadLaterEntity.class));
    }

    // Tests that adding to read-later throws an exception when the article is already saved.
    @Test
    void addToReadLaterShouldThrowExceptionWhenArticleAlreadyExistsInReadLater() {
        ArticleEntity article = mock(ArticleEntity.class);
        when(articleRepository.findById(1L))
                .thenReturn(Optional.of(article));
        when(readLaterRepository.existsByIpAddressAndArticleId("127.0.0.1", 1L))
                .thenReturn(true);
        assertThatThrownBy(() -> readLaterService.addToReadLater(1L, "127.0.0.1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Article already exists in read later list.");
        verify(articleRepository).findById(1L);
        verify(readLaterRepository).existsByIpAddressAndArticleId("127.0.0.1", 1L);
        verify(readLaterRepository, never()).save(any(ReadLaterEntity.class));
    }

    // Tests that read-later records are converted into their article entities.
    @Test
    void getReadLaterArticlesShouldReturnArticlesForIpAddress() {
        ArticleEntity article1 = mock(ArticleEntity.class);
        ArticleEntity article2 = mock(ArticleEntity.class);
        ReadLaterEntity readLater1 = mock(ReadLaterEntity.class);
        ReadLaterEntity readLater2 = mock(ReadLaterEntity.class);
        when(readLater1.getArticle()).thenReturn(article1);
        when(readLater2.getArticle()).thenReturn(article2);
        when(readLaterRepository.findByIpAddress("127.0.0.1"))
                .thenReturn(List.of(readLater1, readLater2));
        List<ArticleEntity> result =
                readLaterService.getReadLaterArticles("127.0.0.1");
        assertThat(result).containsExactly(article1, article2);
        verify(readLaterRepository).findByIpAddress("127.0.0.1");
        verify(readLater1).getArticle();
        verify(readLater2).getArticle();
    }

    // Tests that an empty read-later list returns an empty article list.
    @Test
    void getReadLaterArticlesShouldReturnEmptyListWhenNoArticlesAreSaved() {
        when(readLaterRepository.findByIpAddress("127.0.0.1"))
                .thenReturn(List.of());
        List<ArticleEntity> result =
                readLaterService.getReadLaterArticles("127.0.0.1");
        assertThat(result).isEmpty();
        verify(readLaterRepository).findByIpAddress("127.0.0.1");
    }

    // Tests that a read-later record is deleted when it exists.
    @Test
    void removeFromReadLaterShouldDeleteReadLaterRecordWhenFound() {
        ReadLaterEntity readLater = mock(ReadLaterEntity.class);
        when(readLaterRepository.findByIpAddressAndArticleId("127.0.0.1", 1L))
                .thenReturn(Optional.of(readLater));
        readLaterService.removeFromReadLater(1L, "127.0.0.1");
        verify(readLaterRepository).findByIpAddressAndArticleId("127.0.0.1", 1L);
        verify(readLaterRepository).delete(readLater);
    }

    // Tests that removing from read-later throws an exception when the record does not exist.
    @Test
    void removeFromReadLaterShouldThrowExceptionWhenArticleIsNotInReadLaterList() {
        when(readLaterRepository.findByIpAddressAndArticleId("127.0.0.1", 99L))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> readLaterService.removeFromReadLater(99L, "127.0.0.1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Article is not in read later list.");
        verify(readLaterRepository).findByIpAddressAndArticleId("127.0.0.1", 99L);
        verify(readLaterRepository, never()).delete(any(ReadLaterEntity.class));
    }
}