package chain;

import exception.RequisicaoInvalidaException;
import memento.HistoricoAuditoria;
import model.Elevador;
import model.Requisicao;

public class LimiteAndarHandler extends ValidadorHandler {

    public LimiteAndarHandler(HistoricoAuditoria historico) {
        super(historico);
    }

    @Override
    public void validar(Requisicao requisicao, Elevador elevador) throws RequisicaoInvalidaException {
        int destino = requisicao.getAndarDestino();
        int maxAndar = elevador.getTotalPavimentos() - 1;

        if (destino < 0 || destino > maxAndar) {
            String motivo = "Pavimento " + destino + " fora dos limites [0.." + maxAndar + "]";
            registrarPane(elevador, motivo);
            throw new RequisicaoInvalidaException(motivo);
        }
        passarAdiante(requisicao, elevador);
    }
}