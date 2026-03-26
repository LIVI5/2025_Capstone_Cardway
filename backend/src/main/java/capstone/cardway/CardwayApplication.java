package capstone.cardway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class CardwayApplication {

	public static void main(String[] args) {
		SpringApplication.run(CardwayApplication.class, args);
	}

}
