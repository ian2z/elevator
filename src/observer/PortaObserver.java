package observer;

import model.Elevador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PortaObserver implements ElevadorObserver {
    private final List<String> registrosPorta = new ArrayList<>();

    @Override
    public void atualizar(Elevador elevador, String evento) {
        if (evento.equals("PORTA_ABERTA") || evento.equals("PORTA_FECHADA")) {
            String estado = elevador.isPortaAberta() ? "ABERTA" : "FECHADA";
            registrosPorta.add("Pavimento " + elevador.getAndarAtual() + " -> Porta " + estado);
        }
    }

    public List<String> getRegistros() {
        return Collections.unmodifiableList(registrosPorta);
    }
}