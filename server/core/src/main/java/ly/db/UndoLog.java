package ly.db;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.IdentityHashMap;

/** 每个事务层独立记录首次写入，按对象身份区分尚未分配主键的实体。 */
final class UndoLog {
    private final ArrayList<Runnable> undoActions = new ArrayList<>(8);
    private IdentityHashMap<AbstractEntry, BitSet> changedFields;

    /** 同一层反复写同一个字段时，只保留第一次修改前的值。 */
    boolean markFirstWrite(AbstractEntry entry, int fieldIndex) {
        if (changedFields == null) changedFields = new IdentityHashMap<>();
        BitSet changed = changedFields.computeIfAbsent(entry, ignored -> new BitSet());
        if (changed.get(fieldIndex)) return false;
        changed.set(fieldIndex);
        return true;
    }

    void add(Runnable action) {
        undoActions.add(action);
    }

    void mergeInto(UndoLog parent) {
        parent.undoActions.addAll(undoActions);
    }

    boolean isEmpty() {
        return undoActions.isEmpty();
    }

    void rollback() {
        IllegalStateException failure = null;
        while (!undoActions.isEmpty()) {
            try {
                undoActions.removeLast().run();
            } catch (RuntimeException | Error error) {
                if (failure == null) failure = new IllegalStateException("玩家事务撤销失败");
                failure.addSuppressed(error);
            }
        }
        if (failure != null) throw failure;
    }
}
