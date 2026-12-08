package chain;

import exception.RequisicaoInvalidaException;
import model.Elevador;
import model.Requisicao;

public abstract class ValidadorHandler {
    protected ValidadorHandler proximo;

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
}