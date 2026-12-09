package command;

import model.Elevador;

public class AbrirPortaCommand implements BotaoCommand {
    private final Elevador elevador;

    public AbrirPortaCommand(Elevador elevador) {
        this.elevador = elevador;
    }

    @Override
    public void executar() {
        elevador.solicitarAberturaPorta();
    }
}