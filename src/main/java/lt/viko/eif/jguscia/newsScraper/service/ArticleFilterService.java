package lt.viko.eif.jguscia.newsScraper.service;

import lt.viko.eif.jguscia.newsScraper.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import java.util.List;
/**
 * Service for filtering scraped article URLs before saving new articles.
 */
@Service
public class ArticleFilterService {
    private final ArticleRepository articleRepository;
    /**
     * Creates an article filter service with the article repository.
     *
     * @param articleRepository repository used to check existing article links
     */
    public ArticleFilterService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }
    /**
     * Removes duplicate URLs and filters out URLs that already exist in the database.
     *
     * @param urls scraped article URLs
     * @return list of unique URLs that are not yet saved
     */
    public List<String> filterNewUrls(List<String> urls) {
        return urls.stream()
                .distinct()
                .filter(url -> !articleRepository.existsByLink(url))
                .toList();
    }
}
