package ma.mglsi.news.repositories;

import ma.mglsi.news.entities.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findAllByOrderByDateCreationDesc(Pageable pageable);
    List<Article> findByCategorieIdOrderByDateCreationDesc(Long categorieId);
    List<Article> findAllByOrderByDateCreationDesc();
}
