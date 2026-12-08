package memento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoricoAuditoria {
    private final List<ElevadorMemento> snapshots = new ArrayList<>();

    public void salvar(ElevadorMemento memento) {
        snapshots.add(memento);
    }

    public ElevadorMemento getUltimoSnapshot() {
        if (snapshots.isEmpty()) return null;
        return snapshots.get(snapshots.size() - 1);
    }

    public List<ElevadorMemento> getHistorico() {
        return Collections.unmodifiableList(snapshots);
    }
}