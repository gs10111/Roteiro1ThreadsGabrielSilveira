package br.pucminas.labdamd.threads.partec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Parte C - DetectorDeLimiteDeThreads")
class DetectorDeLimiteDeThreadsTest {

    @Test
    @DisplayName("para no teto de seguranca quando o SO ainda aguenta criar threads")
    void paraNoTetoDeSeguranca() {
        LimiteDeThreads limite = new DetectorDeLimiteDeThreads(200).detectar();

        assertEquals(200, limite.threadsCriadas());
        assertFalse(limite.limiteAtingido());
    }

    @Test
    @DisplayName("libera e encerra todas as threads sonda antes de retornar")
    void encerraTodasAsThreadsSonda() {
        new DetectorDeLimiteDeThreads(200).detectar();

        Set<Thread> vivas = Thread.getAllStackTraces().keySet();
        assertFalse(vivas.stream().anyMatch(thread -> thread.getName().startsWith("sonda-")));
    }
}
