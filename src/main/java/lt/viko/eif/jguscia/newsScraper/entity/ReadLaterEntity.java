package lt.viko.eif.jguscia.newsScraper.entity;

import jakarta.persistence.*;
/**
 * Entity representing an article saved to a read-later list by IP address.
 */
@Entity
@Table(
        name = "read_later",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ip_address", "article_id"})
)
public class ReadLaterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @ManyToOne(optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private ArticleEntity article;

    protected ReadLaterEntity() {
    }
    /**
     * Creates a read-later record for the given IP address and article.
     *
     * @param ipAddress IP address used to identify the read-later list
     * @param article article saved to the read-later list
     */
    public ReadLaterEntity(String ipAddress, ArticleEntity article) {
        this.ipAddress = ipAddress;
        this.article = article;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public ArticleEntity getArticle() {
        return article;
    }

    public void setArticle(ArticleEntity article) {
        this.article = article;
    }
}
