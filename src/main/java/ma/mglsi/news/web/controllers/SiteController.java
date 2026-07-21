package ma.mglsi.news.web.controllers;

import ma.mglsi.news.entities.Article;
import ma.mglsi.news.entities.Categorie;
import ma.mglsi.news.services.ArticleService;
import ma.mglsi.news.services.CategorieService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SiteController {

    private final ArticleService articleService;
    private final CategorieService categorieService;

    public SiteController(ArticleService articleService, CategorieService categorieService) {
        this.articleService = articleService;
        this.categorieService = categorieService;
    }

    @GetMapping("/")
    public String accueil(@RequestParam(defaultValue = "0") int page, Model model) {
        int pageSize = 5;
        Page<Article> articlePage = articleService.getDerniersArticles(page, pageSize);
        List<Categorie> categories = categorieService.getAll();

        model.addAttribute("articlesPage", articlePage);
        model.addAttribute("articles", articlePage.getContent());
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        return "accueil";
    }

    @GetMapping("/articles/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Article article = articleService.getById(id);
        List<Categorie> categories = categorieService.getAll();
        model.addAttribute("article", article);
        model.addAttribute("categories", categories);
        return "detail";
    }

    @GetMapping("/categories/{id}")
    public String parCategorie(@PathVariable Long id, Model model) {
        Categorie categorie = categorieService.getById(id);
        List<Article> articles = articleService.getParCategorie(id);
        List<Categorie> categories = categorieService.getAll();

        model.addAttribute("selectedCategorie", categorie);
        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        return "parCategorie";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
