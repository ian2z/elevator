package observer;

import model.Elevador;

public interface ElevadorObserver {
    void atualizar(Elevador elevador, String evento);
}