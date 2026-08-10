package br.pucminas.labdamd.threads.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RegistroAtendimentos")
class RegistroAtendimentosTest {

    @Test
    @DisplayName("guarda o atendimento feito pela thread corrente")
    void guardaAtendimentoDaThreadCorrente() {
        RegistroAtendimentos registro = new RegistroAtendimentos();

        registro.registrar(7);

        assertEquals(1, registro.total());
        assertEquals(7, registro.atendimentos().get(0).idCliente());
        assertEquals(Thread.currentThread().getName(), registro.atendimentos().get(0).nomeThread());
    }

    @Test
    @DisplayName("nao perde eventos com milhares de threads registrando ao mesmo tempo")
    void registroConcorrenteNaoPerdeEventos() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        int clientes = 2_000;
        CountDownLatch largada = new CountDownLatch(1);
        CountDownLatch chegada = new CountDownLatch(clientes);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < clientes; i++) {
                int idCliente = i;
                executor.submit(() -> {
                    largada.await();
                    registro.registrar(idCliente);
                    chegada.countDown();
                    return null;
                });
            }
            largada.countDown();
            assertTrue(chegada.await(30, TimeUnit.SECONDS));
        }

        assertEquals(clientes, registro.total());
        assertEquals(clientes, registro.clientesAtendidos().size());
    }

    @Test
    @DisplayName("conta as threads distintas que atenderam")
    void contaThreadsDistintas() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();

        Thread primeira = Thread.ofPlatform().name("Atendente-1").start(() -> registro.registrar(1));
        Thread segunda = Thread.ofPlatform().name("Atendente-2").start(() -> registro.registrar(2));
        primeira.join();
        segunda.join();

        assertEquals(2, registro.idsDeThreadsUtilizadas().size());
        assertEquals(Set.of("Atendente-1", "Atendente-2"), registro.nomesDeThreadsUtilizadas());
    }

    @Test
    @DisplayName("conta quantos atendimentos rodaram em virtual threads")
    void contaAtendimentosVirtuais() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();

        Thread virtual = Thread.ofVirtual().start(() -> registro.registrar(1));
        Thread plataforma = Thread.ofPlatform().start(() -> registro.registrar(2));
        virtual.join();
        plataforma.join();

        assertEquals(1, registro.quantidadeDeAtendimentosVirtuais());
    }

    @Test
    @DisplayName("expoe os atendimentos como lista imutavel")
    void atendimentosSaoImutaveis() {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        registro.registrar(1);

        assertThrows(UnsupportedOperationException.class, () -> registro.atendimentos().clear());
    }
}
