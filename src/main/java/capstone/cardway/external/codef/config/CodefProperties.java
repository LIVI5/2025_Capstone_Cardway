package capstone.cardway.external.codef.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.codef")
public class CodefProperties {

    private String clientId;
    private String clientSecret;
    private String publicKey;
    private String domain;
    private Map<String, String> path;

}
