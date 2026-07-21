package ma.mglsi.news.web.rest;

import ma.mglsi.news.services.ArticleService;
import ma.mglsi.news.services.CategorieService;
import ma.mglsi.news.web.rest.dto.ArticleDTO;
import ma.mglsi.news.web.rest.dto.CategorieArticlesDTO;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleRestController {

    private final ArticleService articleService;
    private final CategorieService categorieService;

    public ArticleRestController(ArticleService articleService, CategorieService categorieService) {
        this.articleService = articleService;
        this.categorieService = categorieService;
    }

    /**
     * Liste de tous les articles (JSON ou XML selon l'en-tête Accept)
     */
    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public List<ArticleDTO> tousLesArticles() {
        return articleService.getAll().stream()
                .map(ArticleDTO::from)
                .toList();
    }

    /**
     * Liste des articles groupés par catégorie (JSON ou XML)
     */
    @GetMapping(value = "/parCategorie", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public List<CategorieArticlesDTO> parCategorie() {
        return categorieService.getAll().stream()
                .map(c -> new CategorieArticlesDTO(
                        c.getLibelle(),
                        articleService.getParCategorie(c.getId()).stream().map(ArticleDTO::from).toList()
                ))
                .toList();
    }

    /**
     * Liste des articles d'une catégorie donnée (JSON ou XML)
     */
    @GetMapping(value = "/categorie/{id}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public List<ArticleDTO> parCategorieId(@PathVariable Long id) {
        return articleService.getParCategorie(id).stream()
                .map(ArticleDTO::from)
                .toList();
    }
}
