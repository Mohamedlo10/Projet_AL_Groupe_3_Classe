package ma.mglsi.news.web.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import ma.mglsi.news.entities.Role;
import ma.mglsi.news.entities.Utilisateur;

@XmlRootElement(name = "Utilisateur")
@XmlAccessorType(XmlAccessType.FIELD)
public class UtilisateurDTO {

    private Long id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasse;
    private String role;

    public UtilisateurDTO() {
    }

    public static UtilisateurDTO from(Utilisateur u) {
        if (u == null) return null;
        UtilisateurDTO dto = new UtilisateurDTO();
        dto.id = u.getId();
        dto.nom = u.getNom();
        dto.prenom = u.getPrenom();
        dto.login = u.getLogin();
        dto.role = u.getRole() != null ? u.getRole().name() : Role.EDITEUR.name();
        // Le mot de passe haché n'est JAMAIS renvoyé dans le DTO de réponse SOAP
        dto.motDePasse = null;
        return dto;
    }

    public Utilisateur toEntity() {
        Utilisateur u = new Utilisateur();
        u.setId(this.id);
        u.setNom(this.nom);
        u.setPrenom(this.prenom);
        u.setLogin(this.login);
        u.setMotDePasse(this.motDePasse);
        if (this.role != null && !this.role.isBlank()) {
            try {
                u.setRole(Role.valueOf(this.role.toUpperCase()));
            } catch (Exception e) {
                u.setRole(Role.EDITEUR);
            }
        }
        return u;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
