package model;

import java.util.Objects;

public class Requisicao {
    private final int andarDestino;
    private final TipoRequisicao tipo;
    private final Direcao direcao;
    private final long timestamp;

    public Requisicao(int andarDestino, TipoRequisicao tipo, Direcao direcao) {
        this.andarDestino = andarDestino;
        this.tipo = tipo;
        this.direcao = (tipo == TipoRequisicao.INTERNA_CABINA) ? Direcao.NENHUMA : direcao;
        this.timestamp = System.nanoTime();
    }

    public int getAndarDestino() {
        return andarDestino;
    }

    public TipoRequisicao getTipo() {
        return tipo;
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Requisicao)) return false;
        Requisicao that = (Requisicao) o;
        return andarDestino == that.andarDestino &&
                direcao == that.direcao;
    }

    @Override
    public int hashCode() {
        return Objects.hash(andarDestino, tipo, direcao);
    }

    @Override
    public String toString() {
        if (direcao == Direcao.SUBINDO) return andarDestino + "ian, procura um char de seta pra cima!";
        if (direcao == Direcao.DESCENDO) return andarDestino + "colocar seta pra baixo depois";
        return String.valueOf(andarDestino);
    }


}