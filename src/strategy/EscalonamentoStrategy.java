package strategy;

import model.Direcao;
import model.Requisicao;
import java.util.List;

public interface EscalonamentoStrategy {
    Integer escolherProximaParada(int andarAtual, Direcao direcaoAtual, int totalPavimentos, List<Requisicao> fila);
    String getNomeAlgoritmo();
}