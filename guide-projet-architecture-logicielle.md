# Guide complet — Projet "Architecture Logicielle" (Site d'actualités + Web Services + Client)

Ce guide te permet de réaliser le projet **de bout en bout**, en respectant exactement le cahier des
charges : un site d'actualités avec 3 profils utilisateurs, un service web **SOAP** (gestion des
utilisateurs + authentification), un service web **REST** (consultation des articles), et une
**application cliente** qui consomme le SOAP pour gérer les utilisateurs.

> Stack proposée : **Spring Boot** (plus simple et plus rapide à mettre en œuvre que le Spring MVC
> "historique" du support de cours), **Spring Data JPA**, **MySQL**, **Thymeleaf** (site web),
> **Spring-WS ou JAX-WS** (SOAP), **Spring MVC REST Controllers** (REST JSON/XML), **Spring Security**
> (rôles + jetons), et un **client Java (Swing ou console)**. Tu peux bien sûr adapter avec les
> technologies vues en cours (JAX-WS pur, JAX-RS/Jersey) — les principes restent identiques.

---

## 0. Relecture du cahier des charges (ce qu'il faut livrer)

**1) Site Web**
- Page d'accueil : liste des derniers articles (résumé), pagination "suivant / précédent".
- Clic sur le titre → détail de l'article.
- Consultation des articles **par catégorie**.
- 3 profils :
  - **Visiteur** : consultation uniquement (pas d'authentification).
  - **Éditeur** : authentifié, en plus du visiteur → CRUD articles + CRUD catégories.
  - **Administrateur** : éditeur + CRUD utilisateurs + gestion des **jetons d'authentification**
    donnant accès aux services web à accès restreint.

**2) Services Web**
- **SOAP** :
  - CRUD utilisateurs (lister / ajouter / supprimer / modifier) — **protégé par jeton**.
  - Authentifier un utilisateur (login + mot de passe).
- **REST** :
  - Liste de tous les articles (XML **ou** JSON selon le client).
  - Liste des articles groupés par catégorie (XML/JSON).
  - Liste des articles d'une catégorie donnée (XML/JSON).

**3) Application Cliente** (Java ou Python)
- Demande login/mot de passe → appelle le service SOAP d'authentification.
- Si l'utilisateur est admin → donne accès complet à la gestion des utilisateurs via le SOAP.

---

## 1. Architecture générale

```
                         ┌───────────────────────────┐
                         │        Navigateur          │
                         └──────────────┬─────────────┘
                                        HTTP/HTML
                                         │
┌────────────────────────────────────────▼───────────────────────────────────┐
│                          Application Web (Spring Boot)                      │
│                                                                              │
│  Couche Web (Thymeleaf + Controllers MVC)   ← Spring Security (rôles)       │
│  Couche Web Services :  SOAP (Endpoint)  +  REST (@RestController)          │
│  Couche Métier (Services : ArticleService, UtilisateurService, TokenService)│
│  Couche DAO (Spring Data JPA Repositories)                                  │
└───────────────────────────────┬──────────────────────────────────────────────┘
                                 │ JDBC / Hibernate
                        ┌────────▼────────┐
                        │   MySQL (news)   │
                        └──────────────────┘

           ▲ SOAP (jeton)                         ▲ REST (JSON/XML)
           │                                       │
┌──────────┴───────────┐                 ┌─────────┴──────────┐
│ Client Java (Swing)   │                 │ Autres applications │
│ Auth + gestion users   │                 │ (consultent articles)│
└────────────────────────┘                └──────────────────────┘
```

Une seule application Spring Boot expose les trois entrées (site web, SOAP, REST) — c'est la
manière la plus simple de tout partager (même couche métier, même base).

---

## 2. Modèle de données

Ta base `mglsi_news.sql` a déjà `Article` et `Categorie`. Il manque **Utilisateur** et **Token**.
Voici le schéma complet à utiliser :

```sql
CREATE DATABASE IF NOT EXISTS mglsi_news;
USE mglsi_news;

DROP TABLE IF EXISTS Token, Article, Utilisateur, Categorie;

CREATE TABLE Categorie(
    id int primary key auto_increment,
    libelle varchar(20)
);

CREATE TABLE Utilisateur(
    id int primary key auto_increment,
    nom varchar(100),
    prenom varchar(100),
    login varchar(50) unique,
    motDePasse varchar(255),      -- stocké haché (BCrypt)
    role enum('VISITEUR','EDITEUR','ADMIN') default 'EDITEUR'
);
-- Remarque : les "visiteurs" ne sont pas authentifiés, donc en pratique
-- cette table ne contient que des EDITEUR et des ADMIN.

CREATE TABLE Article(
    id int primary key auto_increment,
    titre varchar(255),
    contenu text,
    dateCreation datetime DEFAULT NOW(),
    dateModification datetime DEFAULT NOW(),
    categorie int,
    auteur int,
    CONSTRAINT fk_categorie_article FOREIGN KEY(categorie) REFERENCES Categorie(id),
    CONSTRAINT fk_auteur_article FOREIGN KEY(auteur) REFERENCES Utilisateur(id)
);

CREATE TABLE Token(
    id int primary key auto_increment,
    valeur varchar(255) unique,      -- le jeton (UUID)
    dateCreation datetime DEFAULT NOW(),
    actif boolean DEFAULT true,
    description varchar(255)         -- ex: "Client gestion utilisateurs"
);

INSERT INTO Categorie(libelle) VALUES ('Sport'), ('Santé'), ('Education'), ('Politique');

-- Mot de passe "admin123" haché en BCrypt (à régénérer réellement au démarrage de l'appli)
INSERT INTO Utilisateur(nom, prenom, login, motDePasse, role)
VALUES ('Admin','Super','admin','$2a$10$replaceWithRealBcryptHash','ADMIN');
```

> Le hash BCrypt doit être généré par ton application (ne mets jamais un mot de passe en clair).
> On verra plus bas un `CommandLineRunner` qui crée l'admin au premier démarrage si besoin.

---

## 3. Squelette du projet (Spring Boot)

### 3.1 Génération du projet

Sur [start.spring.io](https://start.spring.io), génère un projet Maven avec les dépendances :
- Spring Web
- Spring Data JPA
- Thymeleaf
- MySQL Driver
- Spring Security
- Spring Web Services (pour le SOAP) *ou* garde JAX-WS si tu préfères le style du cours

Ajoute dans `pom.xml` (si non présent) :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web-services</artifactId>
</dependency>
<dependency>
    <groupId>wsdl4j</groupId>
    <artifactId>wsdl4j</artifactId>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.dataformat</groupId>
    <artifactId>jackson-dataformat-xml</artifactId>
</dependency>
```

La dernière dépendance permet à Spring de produire aussi bien du **JSON** que du **XML** pour le
REST, simplement selon l'en-tête `Accept` envoyé par le client (`application/json` ou
`application/xml`) — exactement ce que demande le cahier des charges ("au choix de l'utilisateur").

### 3.2 `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mglsi_news
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=8080
```

### 3.3 Arborescence cible

```
src/main/java/ma/mglsi/news/
 ├─ entities/        (Article, Categorie, Utilisateur, Token)
 ├─ repositories/     (interfaces Spring Data JPA)
 ├─ services/         (ArticleService, CategorieService, UtilisateurService, TokenService)
 ├─ web/controllers/  (contrôleurs MVC pour le site : Thymeleaf)
 ├─ web/rest/         (contrôleurs REST @RestController)
 ├─ web/soap/         (endpoint SOAP)
 ├─ security/         (config Spring Security)
 └─ NewsApplication.java
src/main/resources/
 ├─ templates/        (pages .html Thymeleaf)
 └─ application.properties
```

---

## 4. Couche entités (JPA)

```java
// entities/Categorie.java
@Entity
public class Categorie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String libelle;
    // getters/setters
}
```

```java
// entities/Utilisateur.java
@Entity
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    @Column(unique = true)
    private String login;
    private String motDePasse;   // hashé
    @Enumerated(EnumType.STRING)
    private Role role;           // VISITEUR / EDITEUR / ADMIN
    // getters/setters
}
public enum Role { VISITEUR, EDITEUR, ADMIN }
```

```java
// entities/Article.java
@Entity
public class Article {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titre;
    @Lob
    private String contenu;
    private LocalDateTime dateCreation = LocalDateTime.now();
    private LocalDateTime dateModification = LocalDateTime.now();
    @ManyToOne
    @JoinColumn(name = "categorie")
    private Categorie categorie;
    @ManyToOne
    @JoinColumn(name = "auteur")
    private Utilisateur auteur;
    // getters/setters
}
```

```java
// entities/Token.java
@Entity
public class Token {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String valeur = UUID.randomUUID().toString();
    private LocalDateTime dateCreation = LocalDateTime.now();
    private boolean actif = true;
    private String description;
    // getters/setters
}
```

---

## 5. Couche DAO (Repositories)

```java
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findAllByOrderByDateCreationDesc(Pageable pageable);
    List<Article> findByCategorieIdOrderByDateCreationDesc(Long categorieId);
}

public interface CategorieRepository extends JpaRepository<Categorie, Long> {}

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByLogin(String login);
}

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByValeurAndActifTrue(String valeur);
}
```

Grâce à `Page<Article>` et `Pageable`, la pagination "suivant / précédent" de la page d'accueil est
gérée automatiquement par Spring Data (pas besoin de coder le LIMIT/OFFSET toi-même).

---

## 6. Couche métier (Services)

```java
@Service
public class ArticleService {
    @Autowired private ArticleRepository articleRepo;

    public Page<Article> getDerniersArticles(int page, int taille) {
        return articleRepo.findAllByOrderByDateCreationDesc(PageRequest.of(page, taille));
    }
    public List<Article> getParCategorie(Long categorieId) {
        return articleRepo.findByCategorieIdOrderByDateCreationDesc(categorieId);
    }
    public Article getById(Long id) { return articleRepo.findById(id).orElseThrow(); }
    public Article save(Article a) { return articleRepo.save(a); }
    public void delete(Long id) { articleRepo.deleteById(id); }
    public List<Article> getAll() { return articleRepo.findAll(); }
}
```

```java
@Service
public class UtilisateurService {
    @Autowired private UtilisateurRepository repo;
    @Autowired private PasswordEncoder encoder;

    public List<Utilisateur> lister() { return repo.findAll(); }

    public Utilisateur ajouter(Utilisateur u) {
        u.setMotDePasse(encoder.encode(u.getMotDePasse()));
        return repo.save(u);
    }
    public Utilisateur modifier(Utilisateur u) {
        if (u.getMotDePasse() != null && !u.getMotDePasse().isBlank())
            u.setMotDePasse(encoder.encode(u.getMotDePasse()));
        return repo.save(u);
    }
    public void supprimer(Long id) { repo.deleteById(id); }

    /** Authentification utilisée par le SOAP */
    public Optional<Utilisateur> authentifier(String login, String motDePasse) {
        return repo.findByLogin(login)
                .filter(u -> encoder.matches(motDePasse, u.getMotDePasse()));
    }
}
```

```java
@Service
public class TokenService {
    @Autowired private TokenRepository repo;
    public Token generer(String description) {
        Token t = new Token();
        t.setDescription(description);
        return repo.save(t);
    }
    public boolean estValide(String valeur) {
        return repo.findByValeurAndActifTrue(valeur).isPresent();
    }
    public void revoquer(Long id) {
        Token t = repo.findById(id).orElseThrow();
        t.setActif(false);
        repo.save(t);
    }
    public List<Token> lister() { return repo.findAll(); }
}
```

---

## 7. Sécurité : les 3 profils

Utilise **Spring Security** pour gérer l'authentification et les rôles côté site web.

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/articles/**", "/categories/**", "/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/editeur/**").hasAnyRole("EDITEUR", "ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(UtilisateurRepository repo) {
        return login -> repo.findByLogin(login)
                .map(u -> User.withUsername(u.getLogin())
                        .password(u.getMotDePasse())
                        .roles(u.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }
}
```

- **Visiteur** = non connecté → accès aux URLs `permitAll()`.
- **Éditeur** = rôle `EDITEUR` → accès à `/editeur/**` (CRUD articles/catégories).
- **Admin** = rôle `ADMIN` → accès à `/admin/**` (CRUD utilisateurs + jetons), et hérite des droits
  éditeur si tu ajoutes `hasAnyRole("EDITEUR","ADMIN")` sur ses routes, ou en donnant à l'admin les
  deux rôles.

---

## 8. Site Web (contrôleurs + vues Thymeleaf)

### 8.1 Page d'accueil avec pagination

```java
@Controller
public class SiteController {
    @Autowired private ArticleService articleService;
    @Autowired private CategorieService categorieService;

    @GetMapping("/")
    public String accueil(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Article> articles = articleService.getDerniersArticles(page, 5);
        model.addAttribute("articles", articles);
        model.addAttribute("categories", categorieService.getAll());
        return "accueil";
    }

    @GetMapping("/articles/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("article", articleService.getById(id));
        return "detail";
    }

    @GetMapping("/categories/{id}")
    public String parCategorie(@PathVariable Long id, Model model) {
        model.addAttribute("articles", articleService.getParCategorie(id));
        model.addAttribute("categorie", categorieService.getById(id));
        return "parCategorie";
    }
}
```

### 8.2 Extrait `templates/accueil.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<body>
  <nav>
    <a th:each="c : ${categories}" th:href="@{/categories/{id}(id=${c.id})}" th:text="${c.libelle}"></a>
  </nav>

  <div th:each="a : ${articles.content}">
    <h2><a th:href="@{/articles/{id}(id=${a.id})}" th:text="${a.titre}"></a></h2>
    <p th:text="${#strings.abbreviate(a.contenu, 200)}"></p>
  </div>

  <a th:if="${articles.hasPrevious()}"
     th:href="@{/(page=${articles.number - 1})}">Précédent</a>
  <a th:if="${articles.hasNext()}"
     th:href="@{/(page=${articles.number + 1})}">Suivant</a>
</body>
</html>
```

### 8.3 Pages éditeur / admin

Crée `/editeur/articles` (liste + formulaire ajout/modif/suppression d'articles et catégories) et
`/admin/utilisateurs` (CRUD utilisateurs) et `/admin/tokens` (génération/révocation des jetons)
sur le même modèle MVC (`@Controller` + formulaire Thymeleaf + appel au service).

---

## 9. Service Web SOAP (utilisateurs + authentification, protégé par jeton)

### 9.1 Contrat du service (approche Spring-WS, contract-first avec XSD) — ou plus simple : JAX-WS

Pour aller vite et rester proche du cours, utilise **JAX-WS via Spring** (`SimpleJaxWsServiceExporter`),
ou encore plus simple avec Spring Boot : expose directement un endpoint JAX-WS.

```java
// web/soap/UtilisateurSoapService.java
@WebService(serviceName = "UtilisateurWS")
public class UtilisateurSoapService {

    @Autowired private UtilisateurService utilisateurService;
    @Autowired private TokenService tokenService;

    /** Authentification : PAS besoin de jeton (c'est l'étape avant d'en obtenir un usage) */
    @WebMethod
    public UtilisateurDTO authentifier(@WebParam(name="login") String login,
                                        @WebParam(name="motDePasse") String motDePasse) {
        return utilisateurService.authentifier(login, motDePasse)
                .map(UtilisateurDTO::from)
                .orElse(null); // ou lever une SOAP Fault
    }

    @WebMethod
    public List<UtilisateurDTO> lister(@WebParam(name="token") String token) {
        verifierToken(token);
        return utilisateurService.lister().stream().map(UtilisateurDTO::from).toList();
    }

    @WebMethod
    public UtilisateurDTO ajouter(@WebParam(name="token") String token,
                                   @WebParam(name="utilisateur") UtilisateurDTO dto) {
        verifierToken(token);
        return UtilisateurDTO.from(utilisateurService.ajouter(dto.toEntity()));
    }

    @WebMethod
    public UtilisateurDTO modifier(@WebParam(name="token") String token,
                                    @WebParam(name="utilisateur") UtilisateurDTO dto) {
        verifierToken(token);
        return UtilisateurDTO.from(utilisateurService.modifier(dto.toEntity()));
    }

    @WebMethod
    public void supprimer(@WebParam(name="token") String token,
                           @WebParam(name="id") Long id) {
        verifierToken(token);
        utilisateurService.supprimer(id);
    }

    private void verifierToken(String token) {
        if (!tokenService.estValide(token))
            throw new RuntimeException("Jeton invalide ou expiré");
    }
}
```

> `UtilisateurDTO` est une classe simple (sans le mot de passe haché en sortie !) qui sert à
> ne jamais exposer directement l'entité JPA (bonnes pratiques + évite les soucis de sérialisation
> JAXB liés aux collections/proxys Hibernate).

### 9.2 Déploiement de l'endpoint (Spring Boot + JAX-WS)

```java
@Configuration
public class SoapConfig {
    @Bean
    public ServletRegistrationBean<CXFServlet> cxfServlet() {
        return new ServletRegistrationBean<>(new CXFServlet(), "/ws/*");
    }
    @Bean
    public Endpoint endpoint(Bus bus, UtilisateurSoapService service) {
        EndpointImpl endpoint = new EndpointImpl(bus, service);
        endpoint.publish("/utilisateurs");
        return endpoint;
    }
}
```

(ajoute la dépendance `cxf-spring-boot-starter-jaxws` dans le `pom.xml` pour ce mode — c'est
l'équivalent moderne du `SimpleJaxWsServiceExporter` vu dans le support de cours).

Le WSDL sera visible sur : `http://localhost:8080/ws/utilisateurs?wsdl`.

### 9.3 Tester avec SoapUI / Oxygen (comme dans le cours)

Requête pour s'authentifier :

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ws="http://soap.web.news.mglsi.ma/">
  <soapenv:Body>
    <ws:authentifier>
      <login>admin</login>
      <motDePasse>admin123</motDePasse>
    </ws:authentifier>
  </soapenv:Body>
</soapenv:Envelope>
```

Requête pour lister les utilisateurs (avec jeton) :

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ws="http://soap.web.news.mglsi.ma/">
  <soapenv:Body>
    <ws:lister>
      <token>0f1e2d3c-....-uuid</token>
    </ws:lister>
  </soapenv:Body>
</soapenv:Envelope>
```

---

## 10. Service Web REST (articles, JSON ou XML au choix)

Grâce à `jackson-dataformat-xml`, un simple `@RestController` produit du JSON **ou** du XML selon
l'en-tête `Accept` envoyé par le client — exactement ce que demande le sujet.

```java
// web/rest/ArticleRestController.java
@RestController
@RequestMapping("/api/articles")
public class ArticleRestController {

    @Autowired private ArticleService articleService;
    @Autowired private CategorieService categorieService;

    // GET /api/articles  (Accept: application/json ou application/xml)
    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public List<ArticleDTO> tousLesArticles() {
        return articleService.getAll().stream().map(ArticleDTO::from).toList();
    }

    // GET /api/articles/parCategorie  -> regroupés par catégorie
    @GetMapping(value = "/parCategorie",
                produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public List<CategorieArticlesDTO> parCategorie() {
        return categorieService.getAll().stream()
                .map(c -> new CategorieArticlesDTO(
                        c.getLibelle(),
                        articleService.getParCategorie(c.getId()).stream().map(ArticleDTO::from).toList()))
                .toList();
    }

    // GET /api/articles/categorie/{id}  -> articles d'une catégorie donnée
    @GetMapping(value = "/categorie/{id}",
                produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public List<ArticleDTO> parCategorieId(@PathVariable Long id) {
        return articleService.getParCategorie(id).stream().map(ArticleDTO::from).toList();
    }
}
```

DTOs annotés pour supporter à la fois JSON et XML :

```java
@JacksonXmlRootElement(localName = "article")
public class ArticleDTO {
    public Long id;
    public String titre;
    public String contenu;
    public String categorie;
    public LocalDateTime dateCreation;

    public static ArticleDTO from(Article a) {
        ArticleDTO dto = new ArticleDTO();
        dto.id = a.getId();
        dto.titre = a.getTitre();
        dto.contenu = a.getContenu();
        dto.categorie = a.getCategorie().getLibelle();
        dto.dateCreation = a.getDateCreation();
        return dto;
    }
}
```

### Test rapide (curl)

```bash
curl -H "Accept: application/json" http://localhost:8080/api/articles
curl -H "Accept: application/xml"  http://localhost:8080/api/articles
curl -H "Accept: application/json" http://localhost:8080/api/articles/categorie/1
curl -H "Accept: application/json" http://localhost:8080/api/articles/parCategorie
```

> Remarque : ce service REST est de la **consultation publique** (comme demandé), donc pas besoin de
> jeton ici — contrairement au SOAP.

---

## 11. Application cliente (gestion des utilisateurs via SOAP)

### Option A — Client Java (Swing) avec un stub généré par `wsimport`

1. Génère le stub à partir du WSDL :
   ```bash
   wsimport -keep -p client.stub http://localhost:8080/ws/utilisateurs?wsdl
   ```
2. Écris un petit programme (console ou Swing) :

```java
public class ClientGestionUtilisateurs {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Login: "); String login = sc.nextLine();
        System.out.print("Mot de passe: "); String mdp = sc.nextLine();

        UtilisateurWS service = new UtilisateurWS_Service().getUtilisateurWSPort();
        UtilisateurDTO utilisateur = service.authentifier(login, mdp);

        if (utilisateur == null) {
            System.out.println("Identifiants invalides.");
            return;
        }
        if (!"ADMIN".equals(utilisateur.getRole())) {
            System.out.println("Accès refusé : réservé aux administrateurs.");
            return;
        }

        // L'admin doit fournir un jeton valide (généré depuis la page d'admin du site)
        System.out.print("Jeton d'accès aux services: "); String token = sc.nextLine();

        boolean quitter = false;
        while (!quitter) {
            System.out.println("""
                1. Lister les utilisateurs
                2. Ajouter un utilisateur
                3. Modifier un utilisateur
                4. Supprimer un utilisateur
                5. Quitter""");
            switch (sc.nextLine()) {
                case "1" -> service.lister(token).forEach(u ->
                        System.out.println(u.getId() + " - " + u.getLogin() + " - " + u.getRole()));
                case "2" -> ajouter(service, token, sc);
                case "3" -> modifier(service, token, sc);
                case "4" -> {
                    System.out.print("Id à supprimer: ");
                    service.supprimer(token, Long.parseLong(sc.nextLine()));
                }
                case "5" -> quitter = true;
            }
        }
    }
    // méthodes ajouter()/modifier() similaires, saisissant les champs puis appelant le stub
}
```

### Option B — Client Python (avec `zeep`)

```python
from zeep import Client

client = Client("http://localhost:8080/ws/utilisateurs?wsdl")

login = input("Login: ")
mdp = input("Mot de passe: ")
utilisateur = client.service.authentifier(login=login, motDePasse=mdp)

if utilisateur is None:
    print("Identifiants invalides")
elif utilisateur.role != "ADMIN":
    print("Accès réservé aux administrateurs")
else:
    token = input("Jeton d'accès: ")
    while True:
        choix = input("1-Lister 2-Ajouter 3-Modifier 4-Supprimer 5-Quitter : ")
        if choix == "1":
            for u in client.service.lister(token=token):
                print(u.id, u.login, u.role)
        elif choix == "5":
            break
        # etc. pour ajouter / modifier / supprimer
```

Les deux options respectent le cahier des charges : **login/mdp → authentification SOAP → si admin,
accès complet à la gestion des utilisateurs via le SOAP** (jeton requis pour les opérations CRUD).

---

## 12. Génération et gestion des jetons (côté admin)

Dans la page `/admin/tokens`, l'admin doit pouvoir :
- Générer un nouveau jeton (bouton → appelle `TokenService.generer(description)`).
- Voir la liste des jetons actifs et leur description.
- Révoquer un jeton (désactive `actif=false`).

```java
@Controller
@RequestMapping("/admin/tokens")
public class TokenController {
    @Autowired private TokenService tokenService;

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
```

---

## 13. Plan de tests

| Élément | Comment tester |
|---|---|
| Pagination accueil | Naviguer avec "suivant/précédent", vérifier les bornes |
| Filtre par catégorie | Cliquer sur chaque catégorie, vérifier le contenu affiché |
| Rôles | Se connecter en visiteur (non connecté), éditeur, admin → vérifier les accès refusés/autorisés |
| SOAP authentification | SoapUI/Postman : login/mdp valides et invalides |
| SOAP CRUD utilisateurs | Avec jeton valide, invalide, expiré/révoqué |
| REST articles | `curl` avec `Accept: application/json` puis `application/xml` |
| REST par catégorie | Vérifier chaque catégorie et le regroupement complet |
| Client Java/Python | Connexion admin réussie → CRUD complet ; connexion non-admin → accès refusé |

---

## 14. Qualité du code (mentionnée explicitement dans l'énoncé)

- Respecter les couches (Controller → Service → Repository), ne jamais requêter la base directement
  depuis un contrôleur.
- Ne jamais exposer les entités JPA brutes dans le REST/SOAP → toujours passer par des DTO.
- Ne jamais stocker de mot de passe en clair (BCrypt).
- Noms de packages/classes cohérents en français ou anglais, mais **homogènes**.
- Javadoc/commentaires sur les méthodes de service.
- `.gitignore` propre (pas de `target/`, pas de mots de passe en dur dans le repo).

---

## 15. Git et livraison

```bash
git init
git add .
git commit -m "Projet Architecture Logicielle - site + SOAP + REST + client"
git remote add origin <url_de_ton_repo_public>
git push -u origin main
```

Envoie le lien du repo (public) à l'adresse indiquée dans l'énoncé, avec l'objet
`Projet_AL_Groupe_X_Classe` avant la date limite.

---

## 16. Récapitulatif des étapes dans l'ordre

1. Créer la base MySQL avec le script SQL étendu (§2).
2. Générer le projet Spring Boot et configurer `application.properties` (§3).
3. Créer entités + repositories (§4-5).
4. Créer les services métier (§6).
5. Configurer Spring Security et créer le compte admin initial (§7).
6. Développer le site web (pages, pagination, catégories, CRUD éditeur/admin) (§8).
7. Développer et déployer le service SOAP utilisateurs (§9), tester avec SoapUI.
8. Développer le service REST articles (§10), tester avec curl/Postman.
9. Développer le client (Java ou Python) de gestion des utilisateurs (§11).
10. Ajouter la gestion des jetons côté admin (§12).
11. Tester l'ensemble (§13), nettoyer le code (§14).
12. Pousser sur Git et envoyer le lien (§15).
