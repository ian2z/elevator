package command;

import model.Elevador;

public class FecharPortaCommand implements BotaoCommand {
    private final Elevador elevador;

    public FecharPortaCommand(Elevador elevador) {
        this.elevador = elevador;
    }

    @Override
    public void executar() {
        elevador.solicitarFechamentoPorta();
    }
}