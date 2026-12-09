package observer;

import model.Elevador;
import model.Requisicao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class PainelDisplayObserver implements ElevadorObserver {
    private final List<String> registrosDisplay = new ArrayList<>();

    @Override
    public void atualizar(Elevador elevador, String evento) {
        String filaTexto = elevador.getRequisicoes().isEmpty()
                ? "Vazia"
                : elevador.getRequisicoes().stream()
                .map(Requisicao::toString)
                .collect(Collectors.joining("  "));

        String statusTexto = elevador.getEstadoAtual().getStatusNome().equals("Parado")
                ? "Atual"
                : elevador.getEstadoAtual().getStatusNome().toLowerCase();

        String quadro = String.format(
                "[Evento: %s]\n" +
                        "+-----------------------+\n" +
                        "| %-21s |\n" +
                        "+-----------------------+\n" +
                        "| %-10s [ %2d ]      |\n" +
                        "+-----------------------+",
                evento, filaTexto, statusTexto, elevador.getAndarAtual()
        );

        registrosDisplay.add(quadro);
    }

    public List<String> getRegistros() {
        return Collections.unmodifiableList(registrosDisplay);
    }
}