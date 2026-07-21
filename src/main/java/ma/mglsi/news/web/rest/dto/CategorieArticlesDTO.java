package ma.mglsi.news.web.rest.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

@JacksonXmlRootElement(localName = "categorieArticles")
public class CategorieArticlesDTO {

    private String categorie;

    @JacksonXmlElementWrapper(localName = "articles")
    @JacksonXmlProperty(localName = "article")
    private List<ArticleDTO> articles = new ArrayList<>();

    public CategorieArticlesDTO() {
    }

    public CategorieArticlesDTO(String categorie, List<ArticleDTO> articles) {
        this.categorie = categorie;
        this.articles = articles;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public List<ArticleDTO> getArticles() {
        return articles;
    }

    public void setArticles(List<ArticleDTO> articles) {
        this.articles = articles;
    }
}
