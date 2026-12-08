package state;

import model.Elevador;

public interface ElevadorState {
    void mover(Elevador elevador);
    void abrirPorta(Elevador elevador);
    void fecharPorta(Elevador elevador);
    String getStatusNome();
}