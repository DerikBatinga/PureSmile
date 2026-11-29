// TRILHA DE PACIENTES 1 — ponto de entrada do servidor.
// Leia este arquivo, application.properties e depois os models/DTOs de paciente.
// package informa o endereço lógico; import permite usar tipos sem repetir seus pacotes.
package com.pure.smile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Habilita a configuração automática do Spring e a descoberta dos componentes deste pacote.
@SpringBootApplication
public class SmileApplication {

	public static void main(String[] args) {
		// main é o ponto de entrada Java; static dispensa criar uma SmileApplication com new.
		// var infere o tipo em tempo de compilação. load lê o .env; sua ausência é permitida.
		var dotenv = io.github.cdimascio.dotenv.Dotenv.configure().ignoreIfMissing().load();
		// Percorre apenas as chaves de configuração que esta inicialização precisa fornecer.
		for (String key : new String[]{"DB_URL", "DB_USERNAME", "DB_PASSWORD", "BOOTSTRAP_ADMIN_EMAIL", "BOOTSTRAP_ADMIN_PASSWORD"}) {
			// && exige as três condições: preservar ambiente, preservar propriedade Java e ter valor no .env.
			if (System.getenv(key) == null && System.getProperty(key) == null && dotenv.get(key) != null) {
				// Copia o valor normalizado para as propriedades que o Spring consegue resolver.
				System.setProperty(key, normalizarConfiguracao(dotenv.get(key)));
			}
		}
		// Cria o contexto de componentes e inicia o servidor HTTP; .class referencia o tipo da classe.
		SpringApplication.run(SmileApplication.class, args);
	}

    static String normalizarConfiguracao(String value) {
        // Evita olhar as pontas de um valor ausente ou pequeno demais.
        // || aceita aspas simples OU duplas, mas elas precisam estar nas duas pontas.
        if (value != null && value.length() >= 2
                && ((value.startsWith("'") && value.endsWith("'"))
                || (value.startsWith("\"") && value.endsWith("\"")))) {
            // substring usa início inclusivo e fim exclusivo: remove só as aspas externas.
            return value.substring(1, value.length() - 1);
        }
        // Sem aspas correspondentes, devolve o texto original, inclusive null.
        return value;
    }

}
