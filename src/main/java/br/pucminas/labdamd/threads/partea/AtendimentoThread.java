package br.pucminas.labdamd.threads.partea;

import br.pucminas.labdamd.threads.nucleo.Espera;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;

public class AtendimentoThread extends Thread {

    private final int idCliente;
    private final RegistroAtendimentos registro;
    private final Duration duracaoAtendimento;

    public AtendimentoThread(int idCliente, RegistroAtendimentos registro, Duration duracaoAtendimento) {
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
