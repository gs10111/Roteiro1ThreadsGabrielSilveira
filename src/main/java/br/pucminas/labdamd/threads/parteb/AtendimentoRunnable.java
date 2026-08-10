package br.pucminas.labdamd.threads.parteb;

import br.pucminas.labdamd.threads.nucleo.Espera;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;

public class AtendimentoRunnable extends Funcionario implements Runnable {

    private final int idCliente;
    private final RegistroAtendimentos registro;
    private final Duration duracaoAtendimento;

    public AtendimentoRunnable(
            int idCliente, RegistroAtendimentos registro, Duration duracaoAtendimento) {
        super("Atendente do cliente " + idCliente);
        this.idCliente = idCliente;
        this.registro = registro;
        this.duracaoAtendimento = duracaoAtendimento;
    }

    public int idCliente() {
        return idCliente;
    }

    @Override
    public void run() {
        registro.registrar(idCliente);
        Espera.de(duracaoAtendimento);
    }
}
