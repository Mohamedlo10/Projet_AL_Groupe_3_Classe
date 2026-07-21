package ma.mglsi.news.services;

import ma.mglsi.news.entities.Utilisateur;
import ma.mglsi.news.repositories.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> lister() {
        return utilisateurRepository.findAll();
    }

    public Optional<Utilisateur> getById(Long id) {
        return utilisateurRepository.findById(id);
    }

    public Optional<Utilisateur> getByLogin(String login) {
        return utilisateurRepository.findByLogin(login);
    }

    public Utilisateur ajouter(Utilisateur utilisateur) {
        if (utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().isBlank()) {
            utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        }
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur modifier(Utilisateur utilisateur) {
        Utilisateur existing = utilisateurRepository.findById(utilisateur.getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'id: " + utilisateur.getId()));

        existing.setNom(utilisateur.getNom());
        existing.setPrenom(utilisateur.getPrenom());
        existing.setLogin(utilisateur.getLogin());
        if (utilisateur.getRole() != null) {
            existing.setRole(utilisateur.getRole());
        }

        if (utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().isBlank()) {
            existing.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        }

        return utilisateurRepository.save(existing);
    }

    public void supprimer(Long id) {
        utilisateurRepository.deleteById(id);
    }

    public Optional<Utilisateur> authentifier(String login, String motDePasse) {
        return utilisateurRepository.findByLogin(login)
                .filter(u -> passwordEncoder.matches(motDePasse, u.getMotDePasse()));
    }
}
