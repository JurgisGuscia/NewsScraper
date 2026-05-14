package lt.viko.eif.jguscia.newsScraper.repository;

import lt.viko.eif.jguscia.newsScraper.entity.ReadLaterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReadLaterRepository extends JpaRepository<ReadLaterEntity, Long> {
    boolean existsByIpAddressAndArticleId(String ipAddress, Long articleId);
    Optional<ReadLaterEntity> findByIpAddressAndArticleId(String ipAddress, Long articleId);
    List<ReadLaterEntity> findByIpAddress(String ipAddress);
}
