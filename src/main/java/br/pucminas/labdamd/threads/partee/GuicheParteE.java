package br.pucminas.labdamd.threads.partee;

import br.pucminas.labdamd.threads.nucleo.Espera;
import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class GuicheParteE implements Guiche {

    private final Duration duracaoAtendimento;

    public GuicheParteE(Duration duracaoAtendimento) {
        this.duracaoAtendimento = duracaoAtendimento;
    }

    @Override
    public RegistroAtendimentos atender(int quantidadeDeClientes) {
        RegistroAtendimentos registro = new RegistroAtendimentos();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= quantidadeDeClientes; i++) {
                int idCliente = i;
                executor.submit(() -> {
                    registro.registrar(idCliente);
                    Espera.de(duracaoAtendimento);
                });
            }
        }

        return registro;
    }
}
