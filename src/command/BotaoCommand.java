package command;

import exception.RequisicaoInvalidaException;

public interface BotaoCommand {
    void executar() throws RequisicaoInvalidaException;
}