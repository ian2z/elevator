package chain;

import exception.RequisicaoInvalidaException;
import memento.HistoricoAuditoria;
import model.Elevador;
import model.Requisicao;

public abstract class ValidadorHandler {
    protected ValidadorHandler proximo;
    protected final HistoricoAuditoria historico;

    protected ValidadorHandler(HistoricoAuditoria historico) {
        this.historico = historico;
    }

    public ValidadorHandler setProximo(ValidadorHandler proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public abstract void validar(Requisicao requisicao, Elevador elevador) throws RequisicaoInvalidaException;

    protected void passarAdiante(Requisicao requisicao, Elevador elevador) throws RequisicaoInvalidaException {
        if (proximo != null) {
            proximo.validar(requisicao, elevador);
        }
    }

    protected void registrarPane(Elevador elevador, String motivo) {
        if (historico != null) {
            historico.salvar(elevador.criarSnapshot("PANE: " + motivo));
        }
    }
}