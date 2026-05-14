package lt.viko.eif.jguscia.newsScraper.entity;

import jakarta.persistence.*;
/**
 * Entity representing a scraped news article stored in the database.
 */
@Entity
@Table(name = "articles")
public class ArticleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 1000)
    private String link;

    @Column(nullable = false, length = 1000)
    private String title;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String text;

    @Column(nullable = false)
    private int upvotes = 0;

    protected ArticleEntity() {
    }
    /**
     * Creates an article entity with the given link, title, and text.
     *
     * @param link original article link
     * @param title article title
     * @param text article body text
     */
    public ArticleEntity(String link, String title, String text) {
        this.link = link;
        this.title = title;
        this.text = text;
        this.upvotes = 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getUpvotes() {
        return upvotes;
    }

    public void setUpvotes(int upvotes) {
        this.upvotes = upvotes;
    }
    /**
     * Increases the article upvote count by one.
     */
    public void upvote() {
        this.upvotes++;
    }
}
