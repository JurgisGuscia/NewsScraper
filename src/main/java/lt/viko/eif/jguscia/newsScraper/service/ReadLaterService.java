package lt.viko.eif.jguscia.newsScraper.service;

import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import lt.viko.eif.jguscia.newsScraper.entity.ReadLaterEntity;
import lt.viko.eif.jguscia.newsScraper.repository.ArticleRepository;
import lt.viko.eif.jguscia.newsScraper.repository.ReadLaterRepository;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * Service for managing articles saved to read-later lists.
 */
@Service
public class ReadLaterService {

    private final ReadLaterRepository readLaterRepository;
    private final ArticleRepository articleRepository;
    /**
     * Creates a read-later service with the required repositories.
     *
     * @param readLaterRepository repository used to access read-later records
     * @param articleRepository repository used to access article data
     */
    public ReadLaterService(
            ReadLaterRepository readLaterRepository,
            ArticleRepository articleRepository
    ) {
        this.readLaterRepository = readLaterRepository;
        this.articleRepository = articleRepository;
    }
    /**
     * Adds an article to the read-later list for the given IP address.
     *
     * @param articleId article ID
     * @param ipAddress IP address used to identify the read-later list
     * @return created read-later entity
     * @throws RuntimeException if the article does not exist or is already saved
     */
    public ReadLaterEntity addToReadLater(Long articleId, String ipAddress) {
        ArticleEntity article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + articleId));
        if (readLaterRepository.existsByIpAddressAndArticleId(ipAddress, articleId)) {
            throw new RuntimeException("Article already exists in read later list.");
        }
        ReadLaterEntity readLater = new ReadLaterEntity(ipAddress, article);
        return readLaterRepository.save(readLater);
    }
    /**
     * Returns articles saved to the read-later list for the given IP address.
     *
     * @param ipAddress IP address used to identify the read-later list
     * @return list of articles saved for later reading
     */
    public List<ArticleEntity> getReadLaterArticles(String ipAddress) {
        return readLaterRepository.findByIpAddress(ipAddress)
                .stream()
                .map(ReadLaterEntity::getArticle)
                .toList();
    }
    /**
     * Removes an article from the read-later list for the given IP address.
     *
     * @param articleId article ID
     * @param ipAddress IP address used to identify the read-later list
     * @throws RuntimeException if the article is not in the read-later list
     */
    public void removeFromReadLater(Long articleId, String ipAddress) {
        ReadLaterEntity readLater = readLaterRepository
                .findByIpAddressAndArticleId(ipAddress, articleId)
                .orElseThrow(() -> new RuntimeException("Article is not in read later list."));

        readLaterRepository.delete(readLater);
    }
}
