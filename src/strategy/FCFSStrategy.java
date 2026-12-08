package strategy;

import model.Direcao;
import model.Requisicao;

import java.util.List;

public class FCFSStrategy implements EscalonamentoStrategy{
    @Override
    public Integer escolherProximaParada(int andarAtual, Direcao direcaoAtual, int totalPavimentos, List<Requisicao> fila){
        if (fila.isEmpty()) return null;
        return fila.get(0).getAndarDestino();
    }

    @Override
    public String getNomeAlgoritmo(){
        return "FCFS";
    }
}
