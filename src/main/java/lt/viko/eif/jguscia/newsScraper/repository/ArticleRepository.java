package lt.viko.eif.jguscia.newsScraper.repository;

import lt.viko.eif.jguscia.newsScraper.entity.ArticleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleRepository extends JpaRepository<ArticleEntity, Long> {
    boolean existsByLink(String link);
}
