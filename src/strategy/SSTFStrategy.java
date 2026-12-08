package strategy;

import model.Direcao;
import model.Requisicao;
import java.util.Comparator;
import java.util.List;

public class SSTFStrategy implements EscalonamentoStrategy {

    @Override
    public Integer escolherProximaParada(int andarAtual, Direcao direcaoAtual, int totalPavimentos, List<Requisicao> fila) {
        if (fila.isEmpty()) return null;

        return fila.stream()
                .min(Comparator.comparingInt(r -> Math.abs(r.getAndarDestino() - andarAtual)))
                .map(Requisicao::getAndarDestino)
                .orElse(null);
    }

    @Override
    public String getNomeAlgoritmo() {
        return "SSTF";
    }
}