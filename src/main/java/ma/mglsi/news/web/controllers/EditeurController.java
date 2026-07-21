package ma.mglsi.news.web.controllers;

import ma.mglsi.news.entities.Article;
import ma.mglsi.news.entities.Categorie;
import ma.mglsi.news.entities.Utilisateur;
import ma.mglsi.news.services.ArticleService;
import ma.mglsi.news.services.CategorieService;
import ma.mglsi.news.services.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/editeur")
public class EditeurController {

    private final ArticleService articleService;
    private final CategorieService categorieService;
    private final UtilisateurService utilisateurService;

    public EditeurController(ArticleService articleService,
                            CategorieService categorieService,
                            UtilisateurService utilisateurService) {
        this.articleService = articleService;
        this.categorieService = categorieService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/articles")
    public String listeArticles(Model model) {
        model.addAttribute("articles", articleService.getAll());
        model.addAttribute("categories", categorieService.getAll());
        model.addAttribute("nouvelArticle", new Article());
        model.addAttribute("nouvelleCategorie", new Categorie());
        return "editeur/articles";
    }

    @PostMapping("/articles/sauvegarder")
    public String sauvegarderArticle(@ModelAttribute Article article,
                                     @RequestParam Long categorieId,
                                     Authentication authentication) {
        Categorie categorie = categorieService.getById(categorieId);
        article.setCategorie(categorie);

        if (authentication != null) {
            Utilisateur auteur = utilisateurService.getByLogin(authentication.getName()).orElse(null);
            article.setAuteur(auteur);
        }

        articleService.save(article);
        return "redirect:/editeur/articles";
    }

    @PostMapping("/articles/{id}/supprimer")
    public String supprimerArticle(@PathVariable Long id) {
        articleService.delete(id);
        return "redirect:/editeur/articles";
    }

    @PostMapping("/categories/sauvegarder")
    public String sauvegarderCategorie(@ModelAttribute Categorie categorie) {
        if (categorie.getLibelle() != null && !categorie.getLibelle().isBlank()) {
            categorieService.save(categorie);
        }
        return "redirect:/editeur/articles";
    }
}
