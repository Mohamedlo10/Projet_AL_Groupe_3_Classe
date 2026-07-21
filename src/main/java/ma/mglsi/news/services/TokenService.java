package ma.mglsi.news.services;

import ma.mglsi.news.entities.Token;
import ma.mglsi.news.repositories.TokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TokenService {

    private final TokenRepository tokenRepository;

    public TokenService(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    public Token generer(String description) {
        Token token = new Token(description);
        return tokenRepository.save(token);
    }

    public boolean estValide(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return false;
        }
        return tokenRepository.findByValeurAndActifTrue(valeur).isPresent();
    }

    public void revoquer(Long id) {
        Token token = tokenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jeton non trouvé avec l'id: " + id));
        token.setActif(false);
        tokenRepository.save(token);
    }

    public List<Token> lister() {
        return tokenRepository.findAll();
    }
}
