package memento;

import java.util.Collections;
import java.util.List;

public class ElevadorMemento {
    private final int passo;
    private final int andarAtual;
    private final String status;
    private final boolean portaAberta;
    private final List<String> filaSnapshot;
    private final String evento;

    public ElevadorMemento(int passo, int andarAtual, String status, boolean portaAberta, List<String> filaSnapshot, String evento) {
        this.passo = passo;
        this.andarAtual = andarAtual;
        this.status = status;
        this.portaAberta = portaAberta;
        this.filaSnapshot = Collections.unmodifiableList(filaSnapshot);
        this.evento = evento;
    }

    public int getPasso() { return passo; }
    public int getAndarAtual() { return andarAtual; }
    public String getStatus() { return status; }
    public boolean isPortaAberta() { return portaAberta; }
    public List<String> getFilaSnapshot() { return filaSnapshot; }
    public String getEvento() { return evento; }

    public String getResumoFormatado() {
        String estadoPorta = portaAberta ? "ABERTA" : "FECHADA";
        return String.format("[Passo %02d] Evento: %-22s | Andar: %d | Status: %-8s | Porta: %-7s | Fila: %s",
                passo, evento, andarAtual, status, estadoPorta, filaSnapshot);
    }
}