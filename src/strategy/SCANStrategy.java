package strategy;

import model.Direcao;
import model.Requisicao;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SCANStrategy implements EscalonamentoStrategy {

    @Override
    public Integer escolherProximaParada(int andarAtual, Direcao direcaoAtual, int totalPavimentos, List<Requisicao> fila) {
        if (fila.isEmpty()) return null;

        int extremoSuperior = totalPavimentos - 1;
        int extremoInferior = 0;

        //req. 12, relembrando: se parado/neutro, prioriza subida se houver requisições acima
        Direcao sentido = direcaoAtual;
        if (sentido == Direcao.NENHUMA) {
            boolean temAcima = fila.stream().anyMatch(r -> r.getAndarDestino() >= andarAtual);
            sentido = temAcima ? Direcao.SUBINDO : Direcao.DESCENDO;
        }

        if (sentido == Direcao.SUBINDO) {
            Optional<Integer> proximaAcima = fila.stream()
                    .map(Requisicao::getAndarDestino)
                    .filter(andar -> andar >= andarAtual)
                    .min(Comparator.naturalOrder());

            if (proximaAcima.isPresent()) {
                return proximaAcima.get();
            }
            //req. 13: se nao há mais chamadas acima mas ainda não atingiu o extremo, vai ao topo para inverter
            if (andarAtual < extremoSuperior) {
                return extremoSuperior;
            }
            //ja está no extremo superior: inicia descida
            return fila.stream()
                    .map(Requisicao::getAndarDestino)
                    .max(Comparator.naturalOrder())
                    .orElse(null);
        } else {
            Optional<Integer> proximaAbaixo = fila.stream()
                    .map(Requisicao::getAndarDestino)
                    .filter(andar -> andar <= andarAtual)
                    .max(Comparator.naturalOrder());

            if (proximaAbaixo.isPresent()) {
                return proximaAbaixo.get();
            }
            if (andarAtual > extremoInferior) {
                return extremoInferior;
            }
            return fila.stream()
                    .map(Requisicao::getAndarDestino)
                    .min(Comparator.naturalOrder())
                    .orElse(null);
        }
    }

    @Override
    public String getNomeAlgoritmo() {
        return "SCAN";
    }
}