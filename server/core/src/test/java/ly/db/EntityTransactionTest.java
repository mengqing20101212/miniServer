package ly.db;

import static org.junit.Assert.*;

import ly.db.entry.PlayerEntry;
import ly.db.entry.PlayerModuleEntry;
import org.junit.Test;

public class EntityTransactionTest {
    @Test
    public void nestedWritesRestoreEachLayersValueAndVersion() {
        PlayerEntry entry = new PlayerEntry();
        entry.setLevel(1);
        long version = ((AbstractEntry) entry).changeVersion();
        assertFalse(PersistenceScope.runTransaction(() -> {
            entry.setLevel(2);
            try (PersistenceScope nested = PersistenceScope.open()) {
                entry.setLevel(3);
            }
            assertFalse(PersistenceScope.runTransaction(() -> {
                entry.setLevel(4);
                return false;
            }));
            assertEquals(Integer.valueOf(3), entry.getLevel());
            assertTrue(PersistenceScope.runTransaction(() -> {
                entry.setLevel(5);
                entry.setName("新名字");
                return true;
            }));
            assertEquals(Integer.valueOf(5), entry.getLevel());
            return false;
        }));
        assertEquals(Integer.valueOf(1), entry.getLevel());
        assertNull(entry.getName());
        assertEquals(version, ((AbstractEntry) entry).changeVersion());
    }

    @Test
    public void readOnlyRpcBoundaryIsAllowedButCannotExposePendingWrites() {
        PlayerModuleEntry entry = new PlayerModuleEntry();
        entry.setModuleData(new byte[] {1, 2});
        assertFalse(PersistenceScope.runTransaction(() -> {
            PersistenceScope.flushCurrent();
            entry.setModuleData(new byte[] {3});
            assertThrows(IllegalStateException.class, PersistenceScope::flushCurrent);
            return false;
        }));
        assertArrayEquals(new byte[] {1, 2}, entry.getModuleData());
    }

    @Test
    public void collectionChangesRestoreOriginalPositionsAndValues() {
        TransactionList<Integer> list = new TransactionList<>(java.util.List.of(1, 2, 3));
        TransactionMap<Integer, Long> balances = new TransactionMap<>();
        balances.put(1, 10L);
        assertFalse(PersistenceScope.runTransaction(() -> {
            list.remove(1);
            list.set(0, 9);
            list.add(5);
            balances.merge(1, 2L, Math::addExact);
            balances.put(2, 3L);
            balances.remove(1);
            balances.clear();
            return false;
        }));
        assertEquals(java.util.List.of(1, 2, 3), list);
        assertEquals(java.util.Map.of(1, 10L), balances);
    }
}
