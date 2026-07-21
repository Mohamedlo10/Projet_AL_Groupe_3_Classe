package ma.mglsi.news.web.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import ma.mglsi.news.services.TokenService;
import ma.mglsi.news.services.UtilisateurService;
import ma.mglsi.news.web.soap.dto.UtilisateurDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@WebService(targetNamespace = "http://soap.web.news.mglsi.ma/", serviceName = "UtilisateurWS")
@Service
public class UtilisateurSoapService {

    private final UtilisateurService utilisateurService;
    private final TokenService tokenService;

    public UtilisateurSoapService(UtilisateurService utilisateurService, TokenService tokenService) {
        this.utilisateurService = utilisateurService;
        this.tokenService = tokenService;
    }

    /**
     * Authentification de l'utilisateur (pas de jeton requis à cette étape)
     */
    @WebMethod
    public UtilisateurDTO authentifier(@WebParam(name = "login") String login,
                                       @WebParam(name = "motDePasse") String motDePasse) {
        return utilisateurService.authentifier(login, motDePasse)
                .map(UtilisateurDTO::from)
                .orElse(null);
    }

    /**
     * Liste des utilisateurs (protégé par jeton)
     */
    @WebMethod
    public List<UtilisateurDTO> lister(@WebParam(name = "token") String token) {
        verifierToken(token);
        return utilisateurService.lister().stream()
                .map(UtilisateurDTO::from)
                .toList();
    }

    /**
     * Ajout d'un utilisateur (protégé par jeton)
     */
    @WebMethod
    public UtilisateurDTO ajouter(@WebParam(name = "token") String token,
                                  @WebParam(name = "utilisateur") UtilisateurDTO dto) {
        verifierToken(token);
        if (dto == null) {
            throw new IllegalArgumentException("Les données utilisateur ne peuvent pas être nulles.");
        }
        return UtilisateurDTO.from(utilisateurService.ajouter(dto.toEntity()));
    }

    /**
     * Modification d'un utilisateur (protégé par jeton)
     */
    @WebMethod
    public UtilisateurDTO modifier(@WebParam(name = "token") String token,
                                   @WebParam(name = "utilisateur") UtilisateurDTO dto) {
        verifierToken(token);
        if (dto == null || dto.getId() == null) {
            throw new IllegalArgumentException("L'ID de l'utilisateur est requis pour la modification.");
        }
        return UtilisateurDTO.from(utilisateurService.modifier(dto.toEntity()));
    }

    /**
     * Suppression d'un utilisateur (protégé par jeton)
     */
    @WebMethod
    public void supprimer(@WebParam(name = "token") String token,
                          @WebParam(name = "id") Long id) {
        verifierToken(token);
        if (id == null) {
            throw new IllegalArgumentException("L'ID de l'utilisateur est requis.");
        }
        utilisateurService.supprimer(id);
    }

    private void verifierToken(String token) {
        if (!tokenService.estValide(token)) {
            throw new SecurityException("Jeton d'accès invalide ou révoqué.");
        }
    }
}
