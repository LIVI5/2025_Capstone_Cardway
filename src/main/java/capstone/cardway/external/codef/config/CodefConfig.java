package capstone.cardway.external.codef.config;

import io.codef.api.EasyCodef;
import io.codef.api.EasyCodefUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class CodefConfig {

    private final CodefProperties codefProperties;

    @Bean
    public EasyCodef easyCodef() {
        EasyCodef easyCodef = new EasyCodef();

        easyCodef.setClientInfoForDemo(
                codefProperties.getClientId(),
                codefProperties.getClientSecret()
        );

        easyCodef.setPublicKey(codefProperties.getPublicKey());

        return easyCodef;
    }

    @Bean
    public EasyCodefUtil easyCodefUtil() {
        return new EasyCodefUtil();
    }
}

