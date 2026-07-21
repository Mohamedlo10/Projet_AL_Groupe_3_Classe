package ma.mglsi.news.web.controllers;

import ma.mglsi.news.entities.Role;
import ma.mglsi.news.entities.Utilisateur;
import ma.mglsi.news.services.ArticleService;
import ma.mglsi.news.services.TokenService;
import ma.mglsi.news.services.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UtilisateurService utilisateurService;
    private final ArticleService articleService;
    private final TokenService tokenService;

    public AdminController(UtilisateurService utilisateurService,
                           ArticleService articleService,
                           TokenService tokenService) {
        this.utilisateurService = utilisateurService;
        this.articleService = articleService;
        this.tokenService = tokenService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", utilisateurService.lister().size());
        model.addAttribute("totalArticles", articleService.getAll().size());
        model.addAttribute("totalTokens", tokenService.lister().size());
        return "admin/dashboard";
    }

    @GetMapping("/utilisateurs")
    public String listeUtilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.lister());
        model.addAttribute("roles", Role.values());
        model.addAttribute("nouvelUtilisateur", new Utilisateur());
        return "admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/sauvegarder")
    public String sauvegarderUtilisateur(@ModelAttribute Utilisateur utilisateur) {
        if (utilisateur.getId() == null) {
            utilisateurService.ajouter(utilisateur);
        } else {
            utilisateurService.modifier(utilisateur);
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/supprimer")
    public String supprimerUtilisateur(@PathVariable Long id) {
        utilisateurService.supprimer(id);
        return "redirect:/admin/utilisateurs";
    }
}
