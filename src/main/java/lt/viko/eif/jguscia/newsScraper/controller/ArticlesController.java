package lt.viko.eif.jguscia.newsScraper.controller;

import jakarta.servlet.http.HttpServletRequest;
import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import lt.viko.eif.jguscia.newsScraper.entity.ReadLaterEntity;
import lt.viko.eif.jguscia.newsScraper.service.ArticleService;
import lt.viko.eif.jguscia.newsScraper.service.ReadLaterService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import java.util.List;
/**
 * Controller responsible for article retrieval, voting, and read-later actions.
 */
@RestController
@RequestMapping("/articles")
public class ArticlesController {
    private final ArticleService articleService;
    private final ReadLaterService readLaterService;
    /**
     * Creates a new articles controller with article and read-later services.
     *
     * @param articleService service used to manage articles
     * @param readLaterService service used to manage read-later articles
     */
    public ArticlesController(
            ArticleService articleService,
            ReadLaterService readLaterService
    ) {
        this.articleService = articleService;
        this.readLaterService = readLaterService;
    }
    /**
     * Returns all saved articles with related HATEOAS links.
     *
     * @return collection model containing all articles
     */
    @GetMapping
    public CollectionModel<EntityModel<ArticleEntity>> getAllArticles() {
        List<EntityModel<ArticleEntity>> articles = articleService.getAllArticles()
                .stream()
                .map(article -> EntityModel.of(
                        article,
                        linkTo(methodOn(ArticlesController.class)
                                .getArticleById(article.getId()))
                                .withSelfRel(),
                        linkTo(methodOn(ArticlesController.class)
                                .upvoteArticle(article.getId()))
                                .withRel("upvote"),
                        linkTo(methodOn(ArticlesController.class)
                                .addToReadLater(article.getId(), null))
                                .withRel("readLater")
                ))
                .toList();
        return CollectionModel.of(
                articles,
                linkTo(methodOn(ArticlesController.class).getAllArticles()).withSelfRel(),
                linkTo(methodOn(ScrapeController.class).scrape()).withRel("refresh"),
                linkTo(methodOn(ArticlesController.class).getReadLater(null)).withRel("readLater")
        );
    }
    /**
     * Returns a single article by its ID.
     *
     * @param id article ID
     * @return entity model containing the requested article
     */
    @GetMapping("/{id}")
    public EntityModel<ArticleEntity> getArticleById(@PathVariable Long id) {
        ArticleEntity article = articleService.getArticleById(id);
        return EntityModel.of(
                article,
                linkTo(methodOn(ArticlesController.class).getArticleById(id)).withSelfRel(),
                linkTo(methodOn(ArticlesController.class).getAllArticles()).withRel("articles"),
                linkTo(methodOn(ArticlesController.class).upvoteArticle(id)).withRel("upvote"),
                linkTo(methodOn(ArticlesController.class)
                        .addToReadLater(article.getId(), null))
                        .withRel("readLater")
        );
    }
    /**
     * Increases the vote count for an article.
     *
     * @param id article ID
     * @return entity model containing the updated article
     */
    @PatchMapping("/{id}/upvote")
    public EntityModel<ArticleEntity> upvoteArticle(@PathVariable Long id) {
        ArticleEntity article = articleService.upvoteArticle(id);
        return EntityModel.of(
                article,
                linkTo(methodOn(ArticlesController.class).getArticleById(id)).withSelfRel(),
                linkTo(methodOn(ArticlesController.class).getAllArticles()).withRel("articles"),
                linkTo(methodOn(ArticlesController.class).upvoteArticle(id)).withRel("upvote")
        );
    }
    /**
     * Adds an article to the read-later list for the current user IP address.
     *
     * @param id article ID
     * @param request HTTP request used to get the user IP address
     * @return entity model containing the created read-later record
     */
    @PostMapping("/{id}/read-later")
    public EntityModel<ReadLaterEntity> addToReadLater(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        String ipAddress = request.getRemoteAddr();
        ReadLaterEntity readLater = readLaterService.addToReadLater(id, ipAddress);
        return EntityModel.of(
                readLater,
                linkTo(methodOn(ArticlesController.class).getArticleById(id)).withRel("article"),
                linkTo(methodOn(ArticlesController.class).getReadLater(request)).withRel("readLater")
        );
    }
    /**
     * Returns articles saved in the read-later list for the current user IP address.
     *
     * @param request HTTP request used to get the user IP address
     * @return collection model containing read-later articles
     */
    @GetMapping("/read-later")
    public CollectionModel<EntityModel<ArticleEntity>> getReadLater(HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        List<EntityModel<ArticleEntity>> articles = readLaterService.getReadLaterArticles(ipAddress)
                .stream()
                .map(article -> EntityModel.of(
                        article,
                        linkTo(methodOn(ArticlesController.class)
                                .getArticleById(article.getId()))
                                .withSelfRel(),
                        linkTo(methodOn(ArticlesController.class)
                                .upvoteArticle(article.getId()))
                                .withRel("upvote"),
                        linkTo(methodOn(ArticlesController.class)
                                .removeFromReadLater(article.getId(), null))
                                .withRel("removeFromReadLater")

                ))
                .toList();
        return CollectionModel.of(
                articles,
                linkTo(methodOn(ArticlesController.class).getReadLater(request)).withSelfRel(),
                linkTo(methodOn(ArticlesController.class).getAllArticles()).withRel("articles")
        );
    }
    /**
     * Removes an article from the read-later list for the current user IP address.
     *
     * @param id article ID
     * @param request HTTP request used to get the user IP address
     * @return collection model containing the updated read-later articles
     */
    @DeleteMapping("/{id}/read-later")
    public CollectionModel<EntityModel<ArticleEntity>> removeFromReadLater(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        String ipAddress = request.getRemoteAddr();
        readLaterService.removeFromReadLater(id, ipAddress);
        List<EntityModel<ArticleEntity>> articles = readLaterService.getReadLaterArticles(ipAddress)
                .stream()
                .map(article -> EntityModel.of(
                        article,
                        linkTo(methodOn(ArticlesController.class)
                                .getArticleById(article.getId()))
                                .withSelfRel(),
                        linkTo(methodOn(ArticlesController.class)
                                .upvoteArticle(article.getId()))
                                .withRel("upvote")

                ))
                .toList();
        return CollectionModel.of(
                articles,
                linkTo(methodOn(ArticlesController.class).getReadLater(request)).withRel("readLater"),
                linkTo(methodOn(ArticlesController.class).getAllArticles()).withRel("articles")
        );
    }
}
