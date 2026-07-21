package ma.mglsi.news.web.controllers;

import ma.mglsi.news.services.TokenService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/tokens")
public class TokenController {

    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("tokens", tokenService.lister());
        return "admin/tokens";
    }

    @PostMapping("/generer")
    public String generer(@RequestParam String description) {
        tokenService.generer(description);
        return "redirect:/admin/tokens";
    }

    @PostMapping("/{id}/revoquer")
    public String revoquer(@PathVariable Long id) {
        tokenService.revoquer(id);
        return "redirect:/admin/tokens";
    }
}
