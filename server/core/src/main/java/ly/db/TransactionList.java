package ly.db;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.RandomAccess;

/** 列表结构随当前事务撤销，元素自身的字段由实体 setter 管理。 */
public final class TransactionList<E> extends AbstractList<E> implements RandomAccess {
    private final ArrayList<E> values;

    public TransactionList() {
        values = new ArrayList<>();
    }

    public TransactionList(Collection<? extends E> loaded) {
        values = new ArrayList<>(loaded);
    }

    @Override
    public E get(int index) {
        return values.get(index);
    }

    @Override
    public int size() {
        return values.size();
    }

    @Override
    public void add(int index, E value) {
        values.add(index, value);
        modCount++;
        UndoLog log = PersistenceScope.currentUndoLog();
        if (log != null) log.add(() -> values.remove(index));
    }

    @Override
    public E remove(int index) {
        E previous = values.remove(index);
        modCount++;
        UndoLog log = PersistenceScope.currentUndoLog();
        if (log != null) log.add(() -> values.add(index, previous));
        return previous;
    }

    @Override
    public E set(int index, E value) {
        E previous = values.set(index, value);
        UndoLog log = PersistenceScope.currentUndoLog();
        if (log != null) log.add(() -> values.set(index, previous));
        return previous;
    }
}
