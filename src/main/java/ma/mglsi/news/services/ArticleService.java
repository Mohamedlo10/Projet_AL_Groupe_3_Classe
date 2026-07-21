package ma.mglsi.news.services;

import ma.mglsi.news.entities.Article;
import ma.mglsi.news.repositories.ArticleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ArticleService {

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    public Page<Article> getDerniersArticles(int page, int taille) {
        return articleRepository.findAllByOrderByDateCreationDesc(PageRequest.of(page, taille));
    }

    public List<Article> getParCategorie(Long categorieId) {
        return articleRepository.findByCategorieIdOrderByDateCreationDesc(categorieId);
    }

    public List<Article> getAll() {
        return articleRepository.findAllByOrderByDateCreationDesc();
    }

    public Article getById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article non trouvé avec l'id: " + id));
    }

    public Article save(Article article) {
        return articleRepository.save(article);
    }

    public void delete(Long id) {
        articleRepository.deleteById(id);
    }
}
