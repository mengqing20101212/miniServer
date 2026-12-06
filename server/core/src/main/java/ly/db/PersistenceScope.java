package ly.db;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** 普通作用域合并批次。事务作用域额外收集撤销日志，在处理器返回后决定是否提交。 */
public final class PersistenceScope implements AutoCloseable {
    private static final ThreadLocal<PersistenceScope> CURRENT = new ThreadLocal<>();
    private final PersistenceScope parent;
    private final Set<AbstractEntry> dirty = Collections.newSetFromMap(new IdentityHashMap<>());
    private final java.util.Map<Object, Runnable> preparations = new IdentityHashMap<>();
    private final java.util.Map<Object, Runnable> afterFlush = new java.util.LinkedHashMap<>();
    private boolean closed;
    private PersistenceScope transaction;
    private UndoLog undoLog;
    private Runnable errorReply;
    private boolean committed;

    /** 正常返回 true 且没有错误响应时提交，否则撤销本层修改。 */
    public static boolean runTransaction(java.util.function.BooleanSupplier operation) {
        try (PersistenceScope scope = open()) {
            scope.transaction = scope;
            scope.committed = operation.getAsBoolean() && scope.errorReply == null;
            return scope.committed;
        }
    }

    /** 资产工具可独立调用，进入上行包后共用包级事务。 */
    public static boolean joinOrStartTransaction(java.util.function.BooleanSupplier operation) {
        return isTransactionActive() ? operation.getAsBoolean() : runTransaction(operation);
    }

    public static boolean isTransactionActive() {
        PersistenceScope scope = CURRENT.get();
        return scope != null && scope.transaction != null;
    }

    private UndoLog getOrCreateUndoLog() {
        if (undoLog == null) undoLog = new UndoLog();
        return undoLog;
    }

    static UndoLog currentUndoLog() {
        PersistenceScope scope = CURRENT.get();
        return scope == null || scope.transaction == null ? null : scope.transaction.getOrCreateUndoLog();
    }

    public static void recordUndo(Runnable undo) {
        UndoLog log = currentUndoLog();
        if (log != null) log.add(undo);
    }

    /** 错误响应在回滚结束后发出，成功响应和推送只在保存成功后发出。 */
    public static void sendAfterTransaction(boolean failed, Runnable send) {
        PersistenceScope scope = CURRENT.get();
        if (scope == null || scope.transaction == null) send.run();
        else if (failed) scope.transaction.errorReply = send;
        else afterFlush(send);
    }

    private final ly.ConfigScope configScope = ly.ConfigScope.open();

    /** 同一保存区间按对象合并快照准备；无作用域时立即提交。 */
    public static void registerSnapshotPreparation(Object owner, Runnable preparation) {
        PersistenceScope scope = CURRENT.get();
        if (scope == null) {
            preparation.run();
        } else {
            scope.preparations.put(owner, preparation);
        }
    }

    public static void afterFlush(Runnable action) {
        afterFlush(new Object(), action);
    }

    public static void afterFlush(Object owner, Runnable action) {
        PersistenceScope scope = CURRENT.get();
        if (scope == null) action.run();
        else scope.afterFlush.put(owner, action);
    }

    private PersistenceScope() {
        parent = CURRENT.get();
        transaction = parent == null ? null : parent.transaction;
        CURRENT.set(this);
    }

    public static PersistenceScope open() {
        return new PersistenceScope();
    }

    static void changed(AbstractEntry entry) {
        PersistenceScope scope = CURRENT.get();
        if (scope == null) {
            // Outside framework task boundaries durability takes precedence over coalescing.
            MysqlService.getInstance().update(entry);
        } else {
            scope.dirty.add(entry);
        }
    }

    static void accepted(AbstractEntry entry) {
        for (PersistenceScope scope = CURRENT.get(); scope != null; scope = scope.parent) {
            scope.dirty.remove(entry);
        }
    }

    public static void flushCurrent() {
        PersistenceScope scope = CURRENT.get();
        if (scope == null) {
            return;
        }
        if (scope.transaction != null) {
            // 场景查询会在改动玩家之前请求 RPC，不能让它提前发布本包的响应。
            for (PersistenceScope current = scope; current != null; current = current.parent) {
                if (current.undoLog != null && !current.undoLog.isEmpty()) {
                    throw new IllegalStateException("玩家事务写入后禁止提前保存");
                }
            }
            return;
        }
        flushParents(scope);
    }

    private static void flushParents(PersistenceScope scope) {
        if (scope.parent != null) {
            flushParents(scope.parent);
        }
        scope.flush();
    }

    private void flush() {
        for (Object owner : preparations.keySet().toArray()) {
            Runnable preparation = preparations.get(owner);
            preparation.run();
            preparations.remove(owner);
        }
        for (AbstractEntry entry : dirty.toArray(new AbstractEntry[0])) {
            if (entry.canSave()) {
                MysqlService.getInstance().update(entry);
            }
            dirty.remove(entry);
        }
        runAfterFlush();
    }

    private void runAfterFlush() {
        java.util.List<Runnable> actions = new java.util.ArrayList<>(afterFlush.values());
        afterFlush.clear();
        for (Runnable action : actions) action.run();
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        try {
            if (transaction == this) {
                transaction = null;
                if (!committed) {
                    if (undoLog != null) undoLog.rollback();
                    return;
                }
                if (parent != null && parent.transaction != null && undoLog != null) {
                    undoLog.mergeInto(parent.transaction.getOrCreateUndoLog());
                }
            }
            if (parent == null) flush();
            else {
                parent.dirty.addAll(dirty);
                parent.preparations.putAll(preparations);
                parent.afterFlush.putAll(afterFlush);
            }
        } finally {
            closed = true;
            configScope.close();
            CURRENT.set(parent);
            if (parent == null) {
                CURRENT.remove();
            }
            if (errorReply != null) afterFlush(errorReply);
        }
    }
}
