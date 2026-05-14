package lt.viko.eif.jguscia.newsScraper.service;

import lt.viko.eif.jguscia.newsScraper.dto.ScrapeResult;
import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import lt.viko.eif.jguscia.newsScraper.repository.ArticleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
;

/**
 * Service for managing saved news articles.
 */
@Service
public class ArticleService {
    private final ArticleRepository articleRepository;
    /**
     * Creates an article service with the article repository.
     *
     * @param articleRepository repository used to access article data
     */
    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }
    /**
     * Saves parsed articles that do not already exist in the database.
     *
     * @param articles parsed article results to save
     */
    public void saveParsedArticles(List<ScrapeResult> articles) {
        for (ScrapeResult article : articles) {
            if (!articleRepository.existsByLink(article.getLink())) {
                ArticleEntity entity = new ArticleEntity(
                        article.getLink(),
                        article.getTitle(),
                        article.getBody()
                );
                articleRepository.save(entity);
            }
        }
    }
    /**
     * Returns all saved articles.
     *
     * @return list of all article entities
     */
    public List<ArticleEntity> getAllArticles() {
        return articleRepository.findAll();
    }
    /**
     * Returns an article by its ID.
     *
     * @param id article ID
     * @return matching article entity
     * @throws RuntimeException if no article exists with the given ID
     */
    public ArticleEntity getArticleById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
    }
    /**
     * Increases the upvote count of an article and saves the updated entity.
     *
     * @param id article ID
     * @return updated article entity
     * @throws RuntimeException if no article exists with the given ID
     */
    public ArticleEntity upvoteArticle(Long id) {
        ArticleEntity article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
        article.upvote();
        return articleRepository.save(article);
    }
}