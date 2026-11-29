package com.pure.smile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmileApplication {

	public static void main(String[] args) {
		var dotenv = io.github.cdimascio.dotenv.Dotenv.configure().ignoreIfMissing().load();
		for (String key : new String[]{"DB_URL", "DB_USERNAME", "DB_PASSWORD", "BOOTSTRAP_ADMIN_EMAIL", "BOOTSTRAP_ADMIN_PASSWORD"}) {
			if (System.getenv(key) == null && System.getProperty(key) == null && dotenv.get(key) != null) {
				System.setProperty(key, normalizarConfiguracao(dotenv.get(key)));
			}
		}
		SpringApplication.run(SmileApplication.class, args);
	}

    static String normalizarConfiguracao(String value) {
        if (value != null && value.length() >= 2
                && ((value.startsWith("'") && value.endsWith("'"))
                || (value.startsWith("\"") && value.endsWith("\"")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

}
