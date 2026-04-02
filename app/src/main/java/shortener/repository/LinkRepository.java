package shortener.repository;

import shortener.model.Link;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface LinkRepository extends JpaRepository<Link, Long> {
    @Query(nativeQuery = true,
           value = "SELECT * FROM links l WHERE l.user_id = :id and l.expires_at > CURRENT_TIMESTAMP")
    public List<Link> getUserLinks(String id);

    @Query(nativeQuery = true,
       value = "SELECT * FROM links l WHERE l.user_id = :id")
       public List<Link> getAllUserLinks(String id);

    @Modifying
    @Transactional
    @Query("DELETE FROM Link l WHERE l.expiresAt <= :now")
    public void deleteExpired(@Param("now") OffsetDateTime now);

    @Query(nativeQuery = true,
           value = "SELECT * FROM links WHERE shortened = :code ORDER BY created_at DESC LIMIT 1")
    public Optional<Link> findByShortCode(@Param("code") String code);
}
