package model;

import memento.ElevadorMemento;
import observer.ElevadorObserver;
import state.DescendoState;
import state.ElevadorState;
import state.ParadoState;
import state.SubindoState;
import strategy.EscalonamentoStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Elevador {
    private final int totalPavimentos; //pavimentos de 0 até totalPavimentos - 1
    private int andarAtual;
    private boolean portaAberta;
    private Direcao ultimaDirecao;
    private Integer alvoAtual;
    private int passoAtual;
    private int pavimentosPercorridos;

    private final List<Requisicao> requisicoes;
    private ElevadorState estadoAtual;
    private EscalonamentoStrategy estrategia;
    private final List<ElevadorObserver> observers;

    public Elevador(int totalPavimentos, EscalonamentoStrategy estrategia) {
        this(totalPavimentos, 0, estrategia);
    }

    public Elevador(int totalPavimentos, int andarInicial, EscalonamentoStrategy estrategia) {
        if (totalPavimentos < 2) {
            throw new IllegalArgumentException("O edifício deve ter pelo menos 2 pavimentos (térreo e 1º andar).");
        }
        if (andarInicial < 0 || andarInicial >= totalPavimentos) {
            throw new IllegalArgumentException("Andar inicial fora dos limites do edifício.");
        }
        this.totalPavimentos = totalPavimentos;
        this.andarAtual = andarInicial;
        this.portaAberta = true; //quando parado, a porta dica aberta
        this.ultimaDirecao = Direcao.NENHUMA;
        this.alvoAtual = null;
        this.passoAtual = 0;
        this.pavimentosPercorridos = 0;

        this.requisicoes = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.estrategia = estrategia;
        this.estadoAtual = new ParadoState();
    }

    public void adicionarRequisicao(Requisicao requisicao) {
        this.requisicoes.add(requisicao);
        notificarObservers("NOVA_REQUISICAO (" + requisicao + ")");
    }

    public void executarProximoPasso() {
        estadoAtual.mover(this);
    }

    public void solicitarAberturaPorta() {
        estadoAtual.abrirPorta(this);
    }

    public void solicitarFechamentoPorta() {
        estadoAtual.fecharPorta(this);
    }

    // Métodos internos acionados pelos States
    public void abrirPortaInterno() {
        if (!this.portaAberta) {
            this.portaAberta = true;
            notificarObservers("PORTA_ABERTA");
        }
    }

    public void fecharPortaInterno() {
        if (this.portaAberta) {
            this.portaAberta = false;
            notificarObservers("PORTA_FECHADA");
        }
    }

    public void incrementarAndar() {
        this.andarAtual++;
        this.pavimentosPercorridos++;
        this.ultimaDirecao = Direcao.SUBINDO;
        notificarObservers("DESLOCAMENTO_SUBIDA");
    }

    public void decrementarAndar() {
        this.andarAtual--;
        this.pavimentosPercorridos++;
        this.ultimaDirecao = Direcao.DESCENDO;
        notificarObservers("DESLOCAMENTO_DESCIDA");
    }

    public void definirAlvo(Integer novoAlvo) {
        this.alvoAtual = novoAlvo;
    }

    public boolean existemRequisicoesNoAndar(int andar) {
        return requisicoes.stream().anyMatch(r -> r.getAndarDestino() == andar);
    }

    public void atenderRequisicoesDoAndarAtual() {
        boolean atendeu = requisicoes.removeIf(r -> r.getAndarDestino() == this.andarAtual);
        if (atendeu) {
            notificarObservers("CHEGADA_DESTINO");
        }
    }

    public Integer consultarProximaParada() {
        return estrategia.escolherProximaParada(andarAtual, ultimaDirecao, totalPavimentos, getRequisicoes());
    }

    public void setEstado(ElevadorState novoEstado) {
        this.estadoAtual = novoEstado;
        notificarObservers("MUDANCA_STATUS (" + novoEstado.getStatusNome() + ")");
    }

    public void setEstrategia(EscalonamentoStrategy novaEstrategia) {
        this.estrategia = novaEstrategia;
        this.alvoAtual = null;
        notificarObservers("TROCA_ESTRATEGIA (" + novaEstrategia.getNomeAlgoritmo() + ")");
    }

    public void registrarObserver(ElevadorObserver observer) {
        this.observers.add(observer);
    }

    public void notificarObservers(String evento) {
        this.passoAtual++;
        for (ElevadorObserver observer : observers) {
            observer.atualizar(this, evento);
        }
    }

    //Memento:  vai criar uma snapshot sob demanda, quando o chain relatar uma pane no elevador
    public ElevadorMemento criarSnapshot(String evento) {
        List<String> filaFormatada = requisicoes.stream()
                .map(Requisicao::toString)
                .collect(Collectors.toList());
        return new ElevadorMemento(
                passoAtual,
                andarAtual,
                estadoAtual.getStatusNome(),
                portaAberta,
                filaFormatada,
                evento
        );
    }

    //Memento: vai restaurar o estado antigo do elevador a partir de um snapshot seguro
    public void restaurar(ElevadorMemento memento) {
        this.andarAtual = memento.getAndarAtual();
        this.portaAberta = memento.isPortaAberta();
        switch (memento.getStatus()) {
            case "Subindo" -> this.estadoAtual = new SubindoState();
            case "Descendo" -> this.estadoAtual = new DescendoState();
            default -> this.estadoAtual = new ParadoState();
        }
        notificarObservers("ESTADO_RESTAURADO_MEMENTO");
    }

    //getters
    public int getTotalPavimentos() { return totalPavimentos; }
    public int getAndarAtual() { return andarAtual; }
    public boolean isPortaAberta() { return portaAberta; }
    public Direcao getUltimaDirecao() { return ultimaDirecao; }
    public void setUltimaDirecao(Direcao direcao) { this.ultimaDirecao = direcao; }
    public Integer getAlvoAtual() { return alvoAtual; }
    public int getPavimentosPercorridos() { return pavimentosPercorridos; }
    public ElevadorState getEstadoAtual() { return estadoAtual; }
    public EscalonamentoStrategy getEstrategia() { return estrategia; }
    public List<Requisicao> getRequisicoes() { return Collections.unmodifiableList(requisicoes); }
}