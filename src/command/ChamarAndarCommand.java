package command;

import chain.ValidadorHandler;
import exception.RequisicaoInvalidaException;
import model.Elevador;
import model.Requisicao;

public class ChamarAndarCommand implements BotaoCommand {
    private final Elevador elevador;
    private final ValidadorHandler validador;
    private final Requisicao requisicao;

    public ChamarAndarCommand(Elevador elevador, ValidadorHandler validador, Requisicao requisicao) {
        this.elevador = elevador;
        this.validador = validador;
        this.requisicao = requisicao;
    }

    @Override
    public void executar() throws RequisicaoInvalidaException {
        validador.validar(requisicao, elevador);
        elevador.adicionarRequisicao(requisicao);
    }
}