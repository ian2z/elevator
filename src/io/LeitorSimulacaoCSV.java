package io;

import chain.ValidadorHandler;
import command.AbrirPortaCommand;
import command.BotaoCommand;
import command.ChamarAndarCommand;
import command.FecharPortaCommand;
import factory.SimulacaoFactory;
import memento.HistoricoAuditoria;
import model.Direcao;
import model.Elevador;
import model.Requisicao;
import model.TipoRequisicao;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LeitorSimulacaoCSV {

    public record CenarioSimulacao(Elevador elevador, List<BotaoCommand> comandos, HistoricoAuditoria historico) {}

    public static CenarioSimulacao carregar(String caminhoArquivo) throws IOException {
        Elevador elevador = null;
        HistoricoAuditoria historico = new HistoricoAuditoria();
        ValidadorHandler validador = SimulacaoFactory.criarCadeiaValidacao(historico);
        List<BotaoCommand> comandos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            int numLinha = 0;

            while ((linha = br.readLine()) != null) {
                numLinha++;
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) continue;

                String[] partes = linha.split(";");
                String tipoComando = partes[0].trim().toUpperCase();

                if (tipoComando.equals("CONFIG")) {
                    int totalPavimentos = Integer.parseInt(partes[1].trim());
                    int andarInicial = Integer.parseInt(partes[2].trim());
                    String estrategia = partes[3].trim();
                    elevador = SimulacaoFactory.criarElevador(totalPavimentos, andarInicial, estrategia);
                    continue;
                }

                if (elevador == null) {
                    throw new IllegalStateException("O arquivo CSV deve iniciar com uma linha CONFIG (linha " + numLinha + ").");
                }

                switch (tipoComando) {
                    case "INTERNA" -> {
                        int destino = Integer.parseInt(partes[1].trim());
                        Requisicao req = new Requisicao(destino, TipoRequisicao.INTERNA_CABINA, Direcao.NENHUMA);
                        comandos.add(new ChamarAndarCommand(elevador, validador, req));
                    }
                    case "EXTERNA" -> {
                        int destino = Integer.parseInt(partes[1].trim());
                        Direcao dir = Direcao.valueOf(partes[2].trim().toUpperCase());
                        Requisicao req = new Requisicao(destino, TipoRequisicao.EXTERNA_PAVIMENTO, dir);
                        comandos.add(new ChamarAndarCommand(elevador, validador, req));
                    }
                    case "PORTA" -> {
                        String acao = partes[1].trim().toUpperCase();
                        if (acao.equals("ABRIR")) {
                            comandos.add(new AbrirPortaCommand(elevador));
                        } else if (acao.equals("FECHAR")) {
                            comandos.add(new FecharPortaCommand(elevador));
                        }
                    }
                    case "ESTRATEGIA" -> {
                        final Elevador elRef = elevador;
                        final String novaEst = partes[1].trim();
                        comandos.add(() -> elRef.setEstrategia(SimulacaoFactory.criarEstrategia(novaEst)));
                    }
                    default -> throw new IllegalArgumentException("Comando inválido no CSV (linha " + numLinha + "): " + tipoComando);
                }
            }
        }

        if (elevador == null) {
            throw new IllegalStateException("Arquivo CSV vazio ou sem linha CONFIG.");
        }

        return new CenarioSimulacao(elevador, comandos, historico);
    }
}