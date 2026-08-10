# Roteiro 1 — Threads em Java

Laboratório da disciplina **LabDAMD · Unidade 0 — Revisão de SO e Concorrência**
Curso de Engenharia de Software · PUC Minas · 2º Semestre de 2026

Implementação das Partes A a E do roteiro e dos exercícios de fixação, usando o problema do
**guichê de atendimento**. Todo o código foi escrito com **TDD**: os testes vêm primeiro, falham
(RED), e só então a implementação os faz passar (GREEN).

O relatório com as respostas de todas as perguntas do roteiro está em **[RELATORIO.pdf](RELATORIO.pdf)**.

## Pré-requisitos

- JDK 21 ou superior (`java -version`) — a Parte E não compila sem ele
- Maven 3.9+

## Como executar

```bash
# testes rápidos (exclui os cenários de 10 mil e 100 mil threads)
mvn test

# suíte completa, incluindo os testes marcados como lentos
mvn test -DtestesExcluidos=

# demonstração com os parâmetros do roteiro (atendimentos de 1s)
mvn package -DskipTests
java -jar target/roteiro1-threads-1.0.0.jar

# demonstração rápida, para conferir a saída sem esperar
java -jar target/roteiro1-threads-1.0.0.jar rapido
```

## Resultados medidos

Execução com os parâmetros do roteiro em uma máquina de 16 núcleos, JDK 21.0.12, Windows 11:

| Parte | Técnica | Clientes | Threads distintas | Pico de threads de SO | Tempo |
|-------|---------|---------:|------------------:|----------------------:|------:|
| A | `extends Thread` | 5 | 5 | +5 | 1 016 ms |
| B | `implements Runnable` | 5 | 5 | +5 | 1 007 ms |
| C | 1 thread de SO por cliente | 10 000 | 10 000 | +5 825 | 3 230 ms |
| D | `ExecutorService`, pool fixo de 4 | 10 | 4 | +4 | 3 039 ms |
| E | Virtual Threads | 100 000 | 100 000 | +17 | 4 581 ms |

A Parte E atendeu 10 vezes mais clientes que a Parte C usando 343 vezes menos threads de sistema
operacional, sustentadas por 16 carrier threads.

## Estrutura

```
src/main/java/br/pucminas/labdamd/threads/
├── nucleo/        registro de atendimentos, medição de threads e utilitários compartilhados
├── partea/        AtendimentoThread (extends Thread) + GuicheParteA
├── parteb/        AtendimentoRunnable (extends Funcionario implements Runnable) + GuicheParteB
├── partec/        GuicheParteC (uma thread de SO por cliente) + DetectorDeLimiteDeThreads
├── parted/        GuicheParteD (ExecutorService com pool fixo)
├── partee/        GuicheParteE (Virtual Threads)
├── exercicios/    comparação de pools, inspeção de threads e recomendação de abordagem
├── demo/          orquestração das cinco partes com medição
└── Main.java      executa as cinco partes e os exercícios
```

Os testes espelham essa estrutura em `src/test/java`. São **71 testes**, todos passando.

## Observação de segurança

`DetectorDeLimiteDeThreads` sobe threads em rampa até receber `OutOfMemoryError`, mas sempre sob
um teto explícito informado no construtor. Os testes o exercitam com teto de 200 threads. Forçar o
esgotamento real de threads do sistema (na casa das dezenas de milhares) pode travar a máquina e
**não** é executado automaticamente.
