package br.pucminas.labdamd.threads.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Demonstracao das cinco partes do roteiro")
class DemonstracaoTest {

    private static List<SecaoDaDemonstracao> secoes;

    @BeforeAll
    static void executarDemonstracao() throws InterruptedException {
        secoes = new Demonstracao(ConfiguracaoDaDemonstracao.rapida()).executar();
    }

    @Test
    @DisplayName("produz uma secao para cada uma das cinco partes")
    void produzUmaSecaoPorParte() {
        assertEquals(5, secoes.size());
        assertEquals(
                List.of("Parte A", "Parte B", "Parte C", "Parte D", "Parte E"),
                secoes.stream().map(SecaoDaDemonstracao::parte).toList());
    }

    @Test
    @DisplayName("toda parte atende todos os clientes que recebeu")
    void todaParteAtendeTodosOsClientes() {
        assertTrue(secoes.stream().allMatch(secao -> secao.clientesAtendidos() > 0));
        assertTrue(secoes.stream().allMatch(secao -> secao.clientesAtendidos() == secao.clientesEsperados()));
    }

    @Test
    @DisplayName("a Parte C cria muito mais threads de SO do que a Parte D")
    void parteCEstressaOSoMuitoMaisQueAParteD() {
        SecaoDaDemonstracao parteC = secaoDe("Parte C");
        SecaoDaDemonstracao parteD = secaoDe("Parte D");

        assertTrue(
                parteC.picoAdicionalDeThreadsDeSo() > parteD.picoAdicionalDeThreadsDeSo() * 10,
                "C: " + parteC.picoAdicionalDeThreadsDeSo()
                        + " x D: " + parteD.picoAdicionalDeThreadsDeSo());
    }

    @Test
    @DisplayName("a Parte E atende mais clientes que a Parte C com menos threads de SO")
    void parteEEscalaSemCustoDeThreadsDeSo() {
        SecaoDaDemonstracao parteC = secaoDe("Parte C");
        SecaoDaDemonstracao parteE = secaoDe("Parte E");

        assertTrue(parteE.clientesAtendidos() > parteC.clientesAtendidos());
        assertTrue(
                parteE.picoAdicionalDeThreadsDeSo() < parteC.picoAdicionalDeThreadsDeSo(),
                "E: " + parteE.picoAdicionalDeThreadsDeSo()
                        + " x C: " + parteC.picoAdicionalDeThreadsDeSo());
        assertTrue(parteE.carriersUtilizados() > 0);
    }

    @Test
    @DisplayName("a Parte D respeita o tamanho do pool")
    void parteDRespeitaOTamanhoDoPool() {
        SecaoDaDemonstracao parteD = secaoDe("Parte D");

        assertTrue(
                parteD.threadsUtilizadas() <= ConfiguracaoDaDemonstracao.rapida().tamanhoDoPool(),
                "threads usadas: " + parteD.threadsUtilizadas());
    }

    @Test
    @DisplayName("cada secao vira um bloco de texto legivel para o terminal")
    void cadaSecaoViraTextoLegivel() {
        SecaoDaDemonstracao parteA = secaoDe("Parte A");

        String texto = String.join("\n", parteA.linhas());

        assertTrue(texto.contains("Parte A"));
        assertTrue(texto.contains("clientes atendidos"));
        assertTrue(texto.contains("tempo total"));
    }

    private SecaoDaDemonstracao secaoDe(String parte) {
        return secoes.stream()
                .filter(secao -> secao.parte().equals(parte))
                .findFirst()
                .orElseThrow();
    }
}
