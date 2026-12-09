package state;

import model.Elevador;

public class SubindoState implements ElevadorState{

    @Override
    public void mover(Elevador elevador) {
        //recalcula alvo a cada pavimento para permitor paradas no caminho (SCAN/SSTF, por exemplo)
        Integer alvo = elevador.consultarProximaParada();
        if (alvo == null) {
            elevador.abrirPortaInterno();
            elevador.setEstado(new ParadoState());
            return;
        }

        elevador.definirAlvo(alvo);

        if (elevador.getAndarAtual() < alvo) {
            elevador.fecharPortaInterno();
            elevador.incrementarAndar();
        }

        //verifica se chegou ao alvo apos subir
        if (elevador.getAndarAtual() == alvo){
            if (elevador.existemRequisicoesNoAndar(alvo)){
                elevador.abrirPortaInterno(); //abre a porta ao chegar no alvo
                elevador.atenderRequisicoesDoAndarAtual();
            }

            if (elevador.getRequisicoes().isEmpty()){
                elevador.abrirPortaInterno();
                elevador.setEstado(new ParadoState()); //relebrando: req.15
            } else {
                Integer proximo = elevador.consultarProximaParada();
                if (proximo != null && proximo < elevador.getAndarAtual()){
                    elevador.fecharPortaInterno();
                    elevador.setEstado(new DescendoState());
                }
            }
        }
    }

    @Override
    //regra de seguranca: ignorar a abertura de porta em movimento
    public void abrirPorta(Elevador elevador){}

    @Override
    public  void fecharPorta(Elevador elevador){
        elevador.fecharPortaInterno();
    }

    @Override
    public String getStatusNome() {
        return "Subindo";
    }
}
