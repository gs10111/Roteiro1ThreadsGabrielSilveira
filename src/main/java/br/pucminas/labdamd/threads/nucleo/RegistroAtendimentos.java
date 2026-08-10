package br.pucminas.labdamd.threads.nucleo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class RegistroAtendimentos {

    private final ConcurrentLinkedQueue<Atendimento> atendimentos = new ConcurrentLinkedQueue<>();

    public void registrar(int idCliente) {
        atendimentos.add(Atendimento.daThreadCorrente(idCliente));
    }

    public List<Atendimento> atendimentos() {
        return Collections.unmodifiableList(new ArrayList<>(atendimentos));
    }

    public int total() {
        return atendimentos.size();
    }

    public Set<Integer> clientesAtendidos() {
        return distintos(Atendimento::idCliente);
    }

    public Set<Long> idsDeThreadsUtilizadas() {
        return distintos(Atendimento::idThread);
    }

    public Set<String> nomesDeThreadsUtilizadas() {
        return distintos(Atendimento::nomeThread);
    }

    public Set<String> carriersUtilizados() {
        return atendimentos.stream()
                .map(Atendimento::carrier)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public long quantidadeDeAtendimentosVirtuais() {
        return atendimentos.stream().filter(Atendimento::threadVirtual).count();
    }

    private <T> Set<T> distintos(Function<Atendimento, T> atributo) {
        return atendimentos.stream()
                .map(atributo)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
