package ma.mglsi.news.client;

import ma.mglsi.news.web.soap.dto.UtilisateurDTO;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;

import javax.xml.namespace.QName;
import java.util.List;
import java.util.Scanner;

/**
 * Application cliente Java autonome pour la gestion des utilisateurs via le service Web SOAP.
 */
public class JavaSoapClient {

    private static final String WSDL_URL = "http://localhost:8080/ws/utilisateurs";

    public static void main(String[] args) {
        System.out.println("=========================================================");
        System.out.println(" LA DÉPÊCHE — CLIENT JAVA DE GESTION DES UTILISATEURS");
        System.out.println("=========================================================");

        Scanner scanner = new Scanner(System.in);

        System.out.print("Login: ");
        String login = scanner.nextLine().trim();
        System.out.print("Mot de passe: ");
        String password = scanner.nextLine().trim();

        // Service Web Proxy SOAP CXF
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(SoapUserServiceClientInterface.class);
        factory.setAddress(WSDL_URL);
        SoapUserServiceClientInterface client = (SoapUserServiceClientInterface) factory.create();

        try {
            System.out.println("\n[1/2] Authentification auprès du service SOAP en cours...");
            UtilisateurDTO utilisateur = client.authentifier(login, password);

            if (utilisateur == null) {
                System.err.println("❌ ÉCHEC : Identifiant ou mot de passe incorrect.");
                return;
            }

            System.out.println("✔ Authentification réussie ! Utilisateur : " 
                    + utilisateur.getPrenom() + " " + utilisateur.getNom() 
                    + " (Rôle : " + utilisateur.getRole() + ")");

            if (!"ADMIN".equalsIgnoreCase(utilisateur.getRole())) {
                System.err.println("❌ ACCÈS REFUSÉ : La gestion des utilisateurs est réservée aux administrateurs.");
                return;
            }

            System.out.println("\n[2/2] Saisie du jeton d'accès aux Web Services SOAP.");
            System.out.print("Jeton d'accès (appuyez sur Entrée pour utiliser le jeton par défaut) : ");
            String tokenInput = scanner.nextLine().trim();
            String token = tokenInput.isEmpty() ? "0f1e2d3c-4b5a-6789-8091-abcdef123456" : tokenInput;

            System.out.println("🔑 Jeton d'accès sélectionné : " + token);

            boolean quitter = false;
            while (!quitter) {
                System.out.println("\n---------------------------------------------------------");
                System.out.println(" MENU ADMINISTRATION DES UTILISATEURS (SOAP)");
                System.out.println("---------------------------------------------------------");
                System.out.println(" 1. Lister tous les utilisateurs");
                System.out.println(" 2. Ajouter un utilisateur");
                System.out.println(" 3. Modifier un utilisateur");
                System.out.println(" 4. Supprimer un utilisateur");
                System.out.println(" 5. Quitter");
                System.out.print("Choix > ");

                String choix = scanner.nextLine().trim();
                switch (choix) {
                    case "1" -> {
                        System.out.println("\n--- Liste des utilisateurs ---");
                        try {
                            List<UtilisateurDTO> liste = client.lister(token);
                            for (UtilisateurDTO u : liste) {
                                System.out.printf("• ID: %d | Login: %s | Nom: %s %s | Rôle: %s%n",
                                        u.getId(), u.getLogin(), u.getPrenom(), u.getNom(), u.getRole());
                            }
                        } catch (Exception e) {
                            System.err.println("Erreur SOAP : " + e.getMessage());
                        }
                    }
                    case "2" -> {
                        System.out.println("\n--- Ajouter un utilisateur ---");
                        UtilisateurDTO newDto = new UtilisateurDTO();
                        System.out.print("Prénom: "); newDto.setPrenom(scanner.nextLine().trim());
                        System.out.print("Nom: "); newDto.setNom(scanner.nextLine().trim());
                        System.out.print("Login: "); newDto.setLogin(scanner.nextLine().trim());
                        System.out.print("Mot de passe: "); newDto.setMotDePasse(scanner.nextLine().trim());
                        System.out.print("Rôle (EDITEUR/ADMIN): "); newDto.setRole(scanner.nextLine().trim().toUpperCase());

                        try {
                            UtilisateurDTO cree = client.ajouter(token, newDto);
                            System.out.println("✔ Utilisateur créé avec succès (ID: " + cree.getId() + ")");
                        } catch (Exception e) {
                            System.err.println("Erreur d'ajout : " + e.getMessage());
                        }
                    }
                    case "3" -> {
                        System.out.println("\n--- Modifier un utilisateur ---");
                        System.out.print("ID de l'utilisateur à modifier : ");
                        Long id = Long.parseLong(scanner.nextLine().trim());

                        UtilisateurDTO modDto = new UtilisateurDTO();
                        modDto.setId(id);
                        System.out.print("Nouveau Prénom : "); modDto.setPrenom(scanner.nextLine().trim());
                        System.out.print("Nouveau Nom : "); modDto.setNom(scanner.nextLine().trim());
                        System.out.print("Nouveau Login : "); modDto.setLogin(scanner.nextLine().trim());
                        System.out.print("Nouveau Mot de passe (laisser vide pour ne pas changer) : ");
                        modDto.setMotDePasse(scanner.nextLine().trim());
                        System.out.print("Nouveau Rôle (EDITEUR/ADMIN) : "); modDto.setRole(scanner.nextLine().trim().toUpperCase());

                        try {
                            UtilisateurDTO modifie = client.modifier(token, modDto);
                            System.out.println("✔ Utilisateur ID " + modifie.getId() + " mis à jour avec succès.");
                        } catch (Exception e) {
                            System.err.println("Erreur de modification : " + e.getMessage());
                        }
                    }
                    case "4" -> {
                        System.out.println("\n--- Supprimer un utilisateur ---");
                        System.out.print("ID de l'utilisateur à supprimer : ");
                        Long id = Long.parseLong(scanner.nextLine().trim());

                        try {
                            client.supprimer(token, id);
                            System.out.println("✔ Utilisateur ID " + id + " supprimé.");
                        } catch (Exception e) {
                            System.err.println("Erreur de suppression : " + e.getMessage());
                        }
                    }
                    case "5" -> {
                        quitter = true;
                        System.out.println("Fermeture du client Java SOAP. Au revoir !");
                    }
                    default -> System.out.println("Choix invalide. Veuillez réessayer.");
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur de connexion au Web Service SOAP : " + e.getMessage());
        }
    }

    /**
     * Interface Client matching the SOAP Web Service contract.
     */
    @jakarta.jws.WebService(targetNamespace = "http://soap.web.news.mglsi.ma/", name = "UtilisateurSoapService")
    public interface SoapUserServiceClientInterface {
        @jakarta.jws.WebMethod
        UtilisateurDTO authentifier(@jakarta.jws.WebParam(name = "login") String login,
                                    @jakarta.jws.WebParam(name = "motDePasse") String motDePasse);

        @jakarta.jws.WebMethod
        List<UtilisateurDTO> lister(@jakarta.jws.WebParam(name = "token") String token);

        @jakarta.jws.WebMethod
        UtilisateurDTO ajouter(@jakarta.jws.WebParam(name = "token") String token,
                               @jakarta.jws.WebParam(name = "utilisateur") UtilisateurDTO dto);

        @jakarta.jws.WebMethod
        UtilisateurDTO modifier(@jakarta.jws.WebParam(name = "token") String token,
                                @jakarta.jws.WebParam(name = "utilisateur") UtilisateurDTO dto);

        @jakarta.jws.WebMethod
        void supprimer(@jakarta.jws.WebParam(name = "token") String token,
                       @jakarta.jws.WebParam(name = "id") Long id);
    }
}
