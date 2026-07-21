package ma.mglsi.news.repositories;

import ma.mglsi.news.entities.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByValeurAndActifTrue(String valeur);
}
