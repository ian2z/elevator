package state;

import model.Direcao;
import model.Elevador;

public class ParadoState implements ElevadorState{

    @Override
    public void mover(Elevador elevador){
        if (elevador.getRequisicoes().isEmpty()) {
            elevador.setUltimaDirecao(Direcao.NENHUMA);
            return; //permanece parado onde está
        }

        //se houver requisicoes no proprio andar atual, ele atende imediatamente
        if (elevador.existemRequisicoesNoAndar(elevador.getAndarAtual())) {
            elevador.abrirPortaInterno();
            elevador.atenderRequisicoesDoAndarAtual();
            return;
        }

        Integer proximoAlvo = elevador.consultarProximaParada();
        if (proximoAlvo == null) return;

        elevador.definirAlvo(proximoAlvo);
        // linha de baixo: fecha a porta antes de iniciar o movimento
        elevador.fecharPortaInterno();

        if (proximoAlvo > elevador.getAndarAtual()) {
            elevador.setEstado(new SubindoState());
        } else if (proximoAlvo < elevador.getAndarAtual()) {
            elevador.setEstado(new DescendoState());
        }
    }

    @Override
    public void abrirPorta(Elevador elevador){
        elevador.abrirPortaInterno();
    }

    @Override
    public void fecharPorta(Elevador elevador){
        elevador.fecharPortaInterno();
    }

    @Override
    public String getStatusNome(){
        return "Parado";
    }

}
