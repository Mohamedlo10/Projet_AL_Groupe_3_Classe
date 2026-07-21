package ma.mglsi.news.web.soap;

import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapConfig {

    private final Bus bus;
    private final UtilisateurSoapService utilisateurSoapService;

    public SoapConfig(Bus bus, UtilisateurSoapService utilisateurSoapService) {
        this.bus = bus;
        this.utilisateurSoapService = utilisateurSoapService;
    }

    @Bean
    public Endpoint endpoint() {
        EndpointImpl endpoint = new EndpointImpl(bus, utilisateurSoapService);
        endpoint.publish("/utilisateurs");
        return endpoint;
    }
}
