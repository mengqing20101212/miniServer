package ly.db;

import java.io.Serializable;

/** Entity versions describe RocksDB acceptance, not MySQL commit. */
public abstract class AbstractEntry implements Serializable {
  private static final long serialVersionUID = 1L;
  private long curVersion;
  private long saveVersion;
  private transient boolean managed;
  private transient boolean deleted;
  private transient Runnable changeListener;
  /** 玩家聚合由所属玩家收集变化，保持与 Blob 相同的保存边界。 */
  public final void bindPersistenceChangeListener(Runnable listener) { changeListener = listener; }
  boolean canSave() { return curVersion != saveVersion; }
  protected void autoAddCurVersion() {
    if (deleted) { throw new IllegalStateException("Deleted entity cannot be modified"); }
    curVersion++;
  }
  protected final void checkPrimaryKeyChange(Object oldValue, Object newValue) {
    if (managed && !java.util.Objects.equals(oldValue, newValue)) {
      throw new IllegalStateException("Managed entity primary key is immutable");
    }
  }
  protected final void initDirtyState(int ignored) {}
  protected abstract String[] allDirtyFieldNames();
  protected final void markFieldDirty(int ignored) {
    if (changeListener != null) { changeListener.run(); }
    else if (managed && MysqlService.getInstance().isRocksEnabled()) { PersistenceScope.changed(this); }
  }
  /** Compatibility for callers; persistence always snapshots every mapped column. */
  public final String[] getDirtyFieldNames() {
    if (canSave()) { return allDirtyFieldNames().clone(); }
    return new String[0];
  }
  /** 生成的 setter 在赋值前调用。直接恢复字段，避免再次触发监听器和脏标记。 */
  protected static <E extends AbstractEntry, V> void beforeChange(
      E entry, int field, V previous, java.util.function.BiConsumer<E, V> restore) {
    UndoLog log = PersistenceScope.currentUndoLog();
    if (log == null || !log.markFirstWrite(entry, field)) return;
    long version = entry.changeVersion();
    log.add(() -> {
      restore.accept(entry, previous);
      ((AbstractEntry) entry).curVersion = version;
    });
  }
  final long changeVersion() { return curVersion; }
  final void markAccepted(long version) {
    saveVersion = version;
    managed = true;
    if (!canSave()) { PersistenceScope.accepted(this); }
  }
  final void markDeleted() { deleted = true; managed = false; PersistenceScope.accepted(this); }
  public final void markPersisted() { markAccepted(curVersion); }
}
