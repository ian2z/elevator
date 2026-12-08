package chain;

import exception.RequisicaoInvalidaException;
import memento.HistoricoAuditoria;
import model.Elevador;
import model.Requisicao;

public class DuplicidadeHandler extends ValidadorHandler {

    public DuplicidadeHandler(HistoricoAuditoria historico) {
        super(historico);
    }

    @Override
    public void validar(Requisicao requisicao, Elevador elevador) throws RequisicaoInvalidaException {
        if (elevador.getRequisicoes().contains(requisicao)) {
            String motivo = "Requisição duplicada ignorada: " + requisicao;
            registrarPane(elevador, motivo);
            throw new RequisicaoInvalidaException(motivo);
        }
        passarAdiante(requisicao, elevador);
    }
}