import command.BotaoCommand;
import exception.RequisicaoInvalidaException;
import io.LeitorSimulacaoCSV;
import io.LeitorSimulacaoCSV.CenarioSimulacao;
import memento.ElevadorMemento;
import model.Elevador;
import observer.PainelDisplayObserver;
import observer.PortaObserver;

public class Main {
    public static void main(String[] args) {
        String caminhoCsv = (args.length > 0) ? args[0] : "dados/cenario_base.csv";

        try {
            System.out.println("=== INICIANDO CENTRAL DE COMANDO DE ELEVADOR ===");
            System.out.println("Carregando cenário: " + caminhoCsv + "\n");

            CenarioSimulacao cenario = LeitorSimulacaoCSV.carregar(caminhoCsv);
            Elevador elevador = cenario.elevador();

            PainelDisplayObserver painelObserver = new PainelDisplayObserver();
            PortaObserver portaObserver = new PortaObserver();
            elevador.registrarObserver(painelObserver);
            elevador.registrarObserver(portaObserver);

            /*
            Dispara os comandos carregados dentro do arquivo CSV com o command
            Verifica com o chain um caso de pane, caso positivo, ativa o memento
            */
            for (BotaoCommand cmd : cenario.comandos()) {
                try {
                    cmd.executar();
                } catch (RequisicaoInvalidaException e) {
                    System.out.println("[ALERTA DE PANE/VALIDAÇÃO] " + e.getMessage());
                }
            }
            /*
            Executa o loop de deslocamento até atender toda a fila
            Funcionalidade referente ao Req. 15
            */
            int limiteSeguranca = 1000;
            int ciclos = 0;
            while (!elevador.getRequisicoes().isEmpty() && ciclos < limiteSeguranca) {
                elevador.executarProximoPasso();
                ciclos++;
            }
            /*
            Exibição dos logs capturados pelos observers
            Funcionalidade referente aos req. 9, 10 e RNF
            */
            System.out.println("\n=== HISTÓRICO DO PAINEL DO ELEVADOR ===");
            for (String quadro : painelObserver.getRegistros()) {
                System.out.println(quadro);
            }

            System.out.println("\n=== HISTÓRICO DE OPERAÇÃO DA PORTA ===");
            for (String logPorta : portaObserver.getRegistros()) {
                System.out.println(" - " + logPorta);
            }
            /*
            Registra o ralatório de Auditoria de Panes
            O memento é acionado APENAS nas falhas relatadas pelochain
            */
            System.out.println("\n=== AUDITORIA DE PANES ===");
            if (cenario.historico().getHistorico().isEmpty()) {
                System.out.println("Nenhuma pane ou chamada inválida registrada.");
            } else {
                for (ElevadorMemento m : cenario.historico().getHistorico()) {
                    System.out.println(m.getResumoFormatado());
                }
            }
            /*
            Méttricas finais do algoritmo
            Funcionalidade referente ao req. 13
            */
            System.out.println("\n=== RESUMO DA SIMULAÇÃO ===");
            System.out.println("Algoritmo utilizado   : " + elevador.getEstrategia().getNomeAlgoritmo());
            System.out.println("Pavimento final       : " + elevador.getAndarAtual() + " (" + elevador.getEstadoAtual().getStatusNome() + ")");
            System.out.println("Total percorrido      : " + elevador.getPavimentosPercorridos() + " pavimentos");

        } catch (Exception e) {
            System.err.println("Erro crítico ao executar simulação: " + e.getMessage());
        }
    }
}
