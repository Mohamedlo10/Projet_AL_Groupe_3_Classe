package ma.mglsi.news.config;

import ma.mglsi.news.entities.*;
import ma.mglsi.news.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ArticleRepository articleRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(CategorieRepository categorieRepository,
                          UtilisateurRepository utilisateurRepository,
                          ArticleRepository articleRepository,
                          TokenRepository tokenRepository,
                          PasswordEncoder passwordEncoder) {
        this.categorieRepository = categorieRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.articleRepository = articleRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Initialisation des catégories
        if (categorieRepository.count() == 0) {
            categorieRepository.saveAll(List.of(
                    new Categorie("Sport"),
                    new Categorie("Santé"),
                    new Categorie("Éducation"),
                    new Categorie("Politique")
            ));
        }

        // Initialisation de l'administrateur et de l'éditeur
        if (utilisateurRepository.count() == 0) {
            Utilisateur admin = new Utilisateur(
                    "Super", "Admin", "admin",
                    passwordEncoder.encode("admin123"), Role.ADMIN
            );
            Utilisateur editeur = new Utilisateur(
                    "Diop", "Moustapha", "editeur",
                    passwordEncoder.encode("editeur123"), Role.EDITEUR
            );
            utilisateurRepository.saveAll(List.of(admin, editeur));
        }

        // Initialisation d'un premier jeton d'accès SOAP
        if (tokenRepository.count() == 0) {
            Token defaultToken = new Token("Client Swing Admin Principal");
            defaultToken.setValeur("0f1e2d3c-4b5a-6789-8091-abcdef123456");
            tokenRepository.save(defaultToken);
        }

        // Initialisation d'articles de démonstration
        if (articleRepository.count() == 0) {
            Utilisateur admin = utilisateurRepository.findByLogin("admin").orElse(null);
            Utilisateur editeur = utilisateurRepository.findByLogin("editeur").orElse(null);

            Categorie sport = categorieRepository.findByLibelle("Sport").orElse(null);
            Categorie sante = categorieRepository.findByLibelle("Santé").orElse(null);
            Categorie education = categorieRepository.findByLibelle("Éducation").orElse(null);
            Categorie politique = categorieRepository.findByLibelle("Politique").orElse(null);

            if (admin != null && sport != null) {
                Article a1 = new Article(
                        "Finale de la coupe nationale : Un match d'exception sous haute tension",
                        "Les deux plus grands clubs du championnat se sont affrontés dans un stade comble. L'ambiance était électrique dès la première minute de jeu avec un pressing très haut imposé par les tacticiens. Après 90 minutes intenses marquées par des occasions spectaculaires et un soutien inconditionnel des supporters, l'équipe hôte s'est imposée par un score de 2 buts à 1 grâce à une frappe magistrale en pleine lucarne.",
                        sport, admin
                );
                Article a2 = new Article(
                        "Nouvelle avancée majeure dans la médecine préventive et le diagnostic précoce",
                        "Des chercheurs en biotechnologie ont annoncé la mise au point d'un nouveau protocole de dépistage permettant d'anticiper plusieurs maladies chroniques avant l'apparition des premiers symptômes. Cette découverte repose sur l'analyse automatisée de biomarqueurs sanguins et pourrait révolutionner la prise en charge médicale des patients dans les hôpitaux de référence.",
                        sante, admin
                );
                Article a3 = new Article(
                        "Réforme de la formation numérique dans les universités publiques",
                        "Le ministère de l'Enseignement Supérieur vient de dévoiler la stratégie nationale de modernisation des infrastructures numériques éducatives. Les établissements recevront de nouveaux équipements informatiques et des cursus axés sur l'intelligence artificielle, l'architecture logicielle et la cybersécurité seront introduits dès le semestre prochain.",
                        education, editeur != null ? editeur : admin
                );
                Article a4 = new Article(
                        "Sommet international sur la transition énergétique et les accords bilatéraux",
                        "Les chefs d'État réunis lors de la conférence annuelle ont signé un accord cadre engageant les pays participants à accélérer leurs investissements dans les énergies renouvelables. Les débats ont mis en avant la nécessité d'accompagner les économies en développement par des fonds de solidarité environnementale.",
                        politique, editeur != null ? editeur : admin
                );
                Article a5 = new Article(
                        "Marathon de la ville : Une participation record de plus de 15 000 coureurs",
                        "La 15e édition du marathon annuel s'est déroulée ce dimanche sous des conditions météo idéales. Professionnels et amateurs se sont élancés à travers les grandes artères de la capitale pour promouvoir la santé par le sport et la cohésion sociale.",
                        sport, admin
                );
                Article a6 = new Article(
                        "Campagne nationale de sensibilisation à l'alimentation équilibrée",
                        "Les autorités sanitaires ont lancé une vaste campagne visant à réduire l'impact des maladies cardiovasculaires en encourageant la consommation de produits locaux, frais et peu transformés.",
                        sante, editeur != null ? editeur : admin
                );

                articleRepository.saveAll(List.of(a1, a2, a3, a4, a5, a6));
            }
        }
    }
}
