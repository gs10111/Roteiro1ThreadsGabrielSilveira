package br.pucminas.labdamd.threads.exercicios;

import br.pucminas.labdamd.threads.nucleo.Atendimento;

public final class InspetorDeThreads {

    private InspetorDeThreads() {
    }

    public static boolean ehVirtual(Atendimento atendimento) {
        return atendimento.threadVirtual();
    }

    public static String resumo(Atendimento atendimento) {
        if (ehVirtual(atendimento)) {
            return "cliente " + atendimento.idCliente() + " | virtual | carrier "
                    + atendimento.carrier().orElse("desconhecida");
        }
        return "cliente " + atendimento.idCliente() + " | plataforma | thread "
                + atendimento.nomeThread();
    }
}
