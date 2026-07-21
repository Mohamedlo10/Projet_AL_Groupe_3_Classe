package ma.mglsi.news.web.rest.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import ma.mglsi.news.entities.Article;

import java.time.LocalDateTime;

@JacksonXmlRootElement(localName = "article")
public class ArticleDTO {

    private Long id;
    private String titre;
    private String contenu;
    private String categorie;
    private String auteur;
    private LocalDateTime dateCreation;

    public ArticleDTO() {
    }

    public static ArticleDTO from(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.id = article.getId();
        dto.titre = article.getTitre();
        dto.contenu = article.getContenu();
        if (article.getCategorie() != null) {
            dto.categorie = article.getCategorie().getLibelle();
        }
        if (article.getAuteur() != null) {
            dto.auteur = article.getAuteur().getPrenom() + " " + article.getAuteur().getNom();
        }
        dto.dateCreation = article.getDateCreation();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
