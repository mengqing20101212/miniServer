package ly.db;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** 玩家按键读写的集合。只读视图避免通过 Entry.setValue 绕过日志。 */
public final class TransactionMap<K, V> extends AbstractMap<K, V> {
    private final Map<K, V> values = new LinkedHashMap<>();

    @Override
    public Set<Entry<K, V>> entrySet() {
        return Collections.unmodifiableMap(values).entrySet();
    }

    @Override
    public V get(Object key) {
        return values.get(key);
    }

    @Override
    public boolean containsKey(Object key) {
        return values.containsKey(key);
    }

    @Override
    public V put(K key, V value) {
        UndoLog log = PersistenceScope.currentUndoLog();
        boolean existed = log != null && values.containsKey(key);
        V previous = values.put(key, value);
        if (log != null) {
            if (existed) log.add(() -> values.put(key, previous));
            else log.add(() -> values.remove(key));
        }
        return previous;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(Object key) {
        UndoLog log = PersistenceScope.currentUndoLog();
        if (log != null && values.containsKey(key)) {
            V previous = values.get(key);
            log.add(() -> values.put((K) key, previous));
        }
        return values.remove(key);
    }

    @Override
    public void clear() {
        UndoLog log = PersistenceScope.currentUndoLog();
        if (log != null && !values.isEmpty()) {
            Map<K, V> previous = new LinkedHashMap<>(values);
            log.add(() -> values.putAll(previous));
        }
        values.clear();
    }
}
