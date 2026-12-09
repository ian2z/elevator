package factory;

import chain.DuplicidadeHandler;
import chain.LimiteAndarHandler;
import chain.MesmoAndarHandler;
import chain.ValidadorHandler;
import memento.HistoricoAuditoria;
import model.Elevador;
import strategy.EscalonamentoStrategy;
import strategy.FCFSStrategy;
import strategy.SCANStrategy;
import strategy.SSTFStrategy;

public class SimulacaoFactory {

    public static Elevador criarElevador(int totalPavimentos, int andarInicial, String tipoEstrategia) {
        EscalonamentoStrategy estrategia = criarEstrategia(tipoEstrategia);
        return new Elevador(totalPavimentos, andarInicial, estrategia);
    }

    public static EscalonamentoStrategy criarEstrategia(String tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de estratégia não pode ser nulo.");
        }
        return switch (tipo.trim().toUpperCase()) {
            case "FCFS" -> new FCFSStrategy();
            case "SSTF" -> new SSTFStrategy();
            case "SCAN" -> new SCANStrategy();
            default -> throw new IllegalArgumentException("Estratégia desconhecida: " + tipo);
        };
    }

    public static ValidadorHandler criarCadeiaValidacao(HistoricoAuditoria historico) {
        ValidadorHandler limite = new LimiteAndarHandler(historico);
        ValidadorHandler mesmoAndar = new MesmoAndarHandler(historico);
        ValidadorHandler duplicidade = new DuplicidadeHandler(historico);

        limite.setProximo(mesmoAndar).setProximo(duplicidade);
        return limite;
    }
}