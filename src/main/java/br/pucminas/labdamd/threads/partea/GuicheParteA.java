package br.pucminas.labdamd.threads.partea;

import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class GuicheParteA implements Guiche {

    private final Duration duracaoAtendimento;

    public GuicheParteA(Duration duracaoAtendimento) {
        this.duracaoAtendimento = duracaoAtendimento;
    }

    @Override
    public RegistroAtendimentos atender(int quantidadeDeClientes) throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        List<AtendimentoThread> atendimentos = new ArrayList<>();

        for (int idCliente = 1; idCliente <= quantidadeDeClientes; idCliente++) {
            AtendimentoThread atendimento =
                    new AtendimentoThread(idCliente, registro, duracaoAtendimento);
            atendimento.setName("Atendente-" + idCliente);
            atendimentos.add(atendimento);
            atendimento.start();
        }

        for (AtendimentoThread atendimento : atendimentos) {
            atendimento.join();
        }

        return registro;
    }
}
