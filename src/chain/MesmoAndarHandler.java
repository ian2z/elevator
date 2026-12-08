package chain;

import exception.RequisicaoInvalidaException;
import memento.HistoricoAuditoria;
import model.Elevador;
import model.Requisicao;

public class MesmoAndarHandler extends ValidadorHandler {

    public MesmoAndarHandler(HistoricoAuditoria historico) {
        super(historico);
    }

    @Override
    public void validar(Requisicao requisicao, Elevador elevador) throws RequisicaoInvalidaException {
        if (requisicao.getAndarDestino() == elevador.getAndarAtual()
                && elevador.getEstadoAtual().getStatusNome().equals("Parado")
                && elevador.isPortaAberta()) {
            String motivo = "Elevador já está parado no pavimento " + requisicao.getAndarDestino() + " com porta aberta";
            registrarPane(elevador, motivo);
            throw new RequisicaoInvalidaException(motivo);
        }
        passarAdiante(requisicao, elevador);
    }
}