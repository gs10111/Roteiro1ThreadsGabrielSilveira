package br.pucminas.labdamd.threads.exercicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Exercicio 1 - newFixedThreadPool x newCachedThreadPool")
class ComparadorDePoolsTest {

    private static final Duration DURACAO = Duration.ofMillis(200);
    private static final int CLIENTES = 10;
    private static final int POOL_FIXO = 4;

    @Test
    @DisplayName("os dois pools atendem todos os clientes")
    void ambosAtendemTodosOsClientes() throws InterruptedException {
        ComparacaoDePools comparacao =
                new ComparadorDePools(DURACAO).comparar(CLIENTES, POOL_FIXO);

        assertEquals(CLIENTES, comparacao.poolFixo().clientesAtendidos());
        assertEquals(CLIENTES, comparacao.poolElastico().clientesAtendidos());
    }

    @Test
    @DisplayName("o pool elastico cria uma thread por tarefa concorrente; o fixo nao passa do limite")
    void poolElasticoCriaMaisThreadsQueOFixo() throws InterruptedException {
        ComparacaoDePools comparacao =
                new ComparadorDePools(DURACAO).comparar(CLIENTES, POOL_FIXO);

        assertTrue(
                comparacao.poolFixo().threadsUtilizadas() <= POOL_FIXO,
                "pool fixo usou " + comparacao.poolFixo().threadsUtilizadas());
        assertTrue(
                comparacao.poolElastico().threadsUtilizadas() > comparacao.poolFixo().threadsUtilizadas(),
                "pool elastico usou " + comparacao.poolElastico().threadsUtilizadas());
    }

    @Test
    @DisplayName("o pool elastico termina em uma rodada; o fixo precisa de tres")
    void poolElasticoTerminaAntes() throws InterruptedException {
        ComparacaoDePools comparacao =
                new ComparadorDePools(DURACAO).comparar(CLIENTES, POOL_FIXO);

        assertTrue(
                comparacao.poolElastico().duracao().compareTo(comparacao.poolFixo().duracao()) < 0,
                "elastico " + comparacao.poolElastico().duracao().toMillis()
                        + "ms x fixo " + comparacao.poolFixo().duracao().toMillis() + "ms");
        assertTrue(comparacao.poolFixo().duracao().compareTo(DURACAO.multipliedBy(3)) >= 0);
    }

    @Test
    @DisplayName("a resposta do exercicio: sim, o comportamento muda")
    void oComportamentoMuda() throws InterruptedException {
        ComparacaoDePools comparacao =
                new ComparadorDePools(DURACAO).comparar(CLIENTES, POOL_FIXO);

        assertTrue(comparacao.comportamentoMuda());
    }
}
