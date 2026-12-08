package state;

import model.Elevador;

public class DescendoState implements ElevadorState{

    @Override
    public void mover(Elevador elevador) {
        Integer alvo = elevador.consultarProximaParada();
        if (alvo == null){
            elevador.abrirPortaInterno();
            elevador.setEstado(new ParadoState());
            return;
        }

        elevador.definirAlvo(alvo);

        if (elevador.getAndarAtual() > alvo){
            elevador.fecharPortaInterno();
            elevador.decrementarAndar();
        }

        //verifica se chegou no alvo apos descer
        if (elevador.getAndarAtual() == alvo){
            if (elevador.existemRequisicoesNoAndar(alvo)){
                elevador.abrirPortaInterno(); //req. 8 e 10
                elevador.atenderRequisicoesDoAndarAtual();
            }

            if (elevador.getRequisicoes().isEmpty()){
                elevador.abrirPortaInterno();
                elevador.setEstado(new ParadoState()); //req. 15
            } else {
                Integer proximo = elevador.consultarProximaParada();
                if (proximo != null && proximo > elevador.getAndarAtual()){
                    elevador.fecharPortaInterno();
                    elevador.setEstado(new SubindoState());
                }
            }
        }
    }

    @Override
    public void abrirPorta(Elevador elevador){
        //regra de seguranca: ignora abertura de porta em movimento
    }

    @Override
    public void fecharPorta(Elevador elevador){
        elevador.fecharPortaInterno();
    }

    @Override
    public String getStatusNome(){
        return "Descendo";
    }
}
