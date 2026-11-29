package com.pure.smile;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConfiguracaoTests {
    @Test void aceitaValoresComAspasDeArquivoEnv() {
        assertEquals("jdbc:sqlserver://localhost:1433;databaseName=puresmile", SmileApplication.normalizarConfiguracao("'jdbc:sqlserver://localhost:1433;databaseName=puresmile'"));
        assertEquals("exemplo", SmileApplication.normalizarConfiguracao("\"exemplo\""));
        assertEquals("", SmileApplication.normalizarConfiguracao("''"));
    }
    @Test void preservaValoresSemAspasExternasECaracteresInternos() {
        assertEquals("exem'plo", SmileApplication.normalizarConfiguracao("exem'plo"));
        assertEquals("valor", SmileApplication.normalizarConfiguracao("valor"));
        assertNull(SmileApplication.normalizarConfiguracao(null));
    }
}
