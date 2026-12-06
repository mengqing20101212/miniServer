package ly.logic.asset;

import static org.junit.Assert.*;

import ly.db.*;
import ly.db.entry.*;
import ly.logic.player.*;
import ly.logic.resource.module.ResourceModule;

import org.junit.Test;

import java.util.*;

public class AwardConsumeTest {
    private static final class Store extends PlayerDataTestFactory.MemoryStore {
        int batches;
        boolean reject;

        public boolean acceptBatch(List<AbstractEntry> saves, List<AbstractEntry> deletes) {
            if (reject) return false;
            batches++;
            return true;
        }
    }

    private Player player(Store store) {
        PlayerEntry entry = new PlayerEntry();
        entry.setId(123L);
        Player player = new Player();
        player.setPlayerData(new PlayerData(entry, store));
        ResourceModule module = new ResourceModule();
        module.init(player);
        return player;
    }

    private ResourceModule resource(Player player) {
        return (ResourceModule) player.getPlayerData().getModule(ModuleEnum.RESOURCE_MODULE);
    }

    @Test
    public void mergedCostIsCheckedBeforeAnyResourceIsDeducted() {
        Store store = new Store();
        Player player = player(store);
        resource(player).addResource(1, 10);
        resource(player).addResource(2, 5);
        int previous = store.batches;
        Consume cost = Consume.create(1, 6).addThing(1, 5).addThing(2, 1);
        assertFalse(cost.isEnoughAndCost(player, ChangeReason.HERO_LEVEL_UP));
        assertEquals(10, resource(player).getResource(1));
        assertEquals(5, resource(player).getResource(2));
        assertEquals(previous, store.batches);
        assertTrue(
                Consume.create(1, 6)
                        .addThing(2, 5)
                        .isEnoughAndCost(player, ChangeReason.HERO_LEVEL_UP));
        assertEquals(previous + 1, store.batches);
        assertEquals(4, resource(player).getResource(1));
        assertEquals(0, resource(player).getResource(2));
    }

    @Test
    public void nestedConsumeAndBusinessMutationShareOuterPersistenceBoundary() {
        Store store = new Store();
        Player player = player(store);
        resource(player).addResource(1, 10);
        int previous = store.batches;
        try (PersistenceScope scope = PersistenceScope.open()) {
            assertTrue(Consume.create(1, 3).isEnoughAndCost(player, ChangeReason.HERO_LEVEL_UP));
            player.getPlayerData().getPlayerEntry().setLevel(2);
            assertEquals(previous, store.batches);
        }
        assertEquals(previous + 1, store.batches);
    }

    @Test
    public void awardPrechecksEveryOverflowAndPreventsReusingExecutedObject() {
        Store store = new Store();
        Player player = player(store);
        resource(player).addResource(2, Long.MAX_VALUE);
        assertThrows(
                ArithmeticException.class,
                () -> Award.create(1, 1).addThing(2, 1).award(player, ChangeReason.QUEST_REWARD));
        assertEquals(0, resource(player).getResource(1));
        Award award = Award.create(1, 2).addThing(1, 3);
        award.award(player, ChangeReason.QUEST_REWARD);
        assertEquals(5, resource(player).getResource(1));
        assertThrows(
                IllegalStateException.class, () -> award.award(player, ChangeReason.QUEST_REWARD));
    }

    @Test
    public void rejectedBatchDoesNotRunSuccessCallbacksAndCanBeRetried() {
        Store store = new Store();
        Player player = player(store);
        boolean[] notified = {false};
        store.reject = true;
        assertThrows(
                IllegalStateException.class,
                () -> {
                    try (PersistenceScope scope = PersistenceScope.open()) {
                        resource(player).addResource(1, 3);
                        PersistenceScope.afterFlush(() -> notified[0] = true);
                    }
                });
        assertFalse(notified[0]);
        store.reject = false;
        player.getPlayerData().flushPendingChanges();
        assertEquals(1, store.batches);
    }

    @Test
    public void exceptionUndoesNestedCostAwardAndCallbacks() {
        Store store = new Store();
        Player player = player(store);
        PlayerData data = player.getPlayerData();
        ResourceModule resources = resource(player);
        resources.addResource(1, 10);
        Award award = Award.create(2, 5);
        List<String> callbacks = new ArrayList<>();
        IllegalStateException failure = new IllegalStateException("模拟结算失败");
        assertSame(failure, assertThrows(IllegalStateException.class, () ->
                PersistenceScope.runTransaction(() -> {
                    assertTrue(Consume.create(1, 4).isEnoughAndCost(player, ChangeReason.HERO_UNLOCK));
                    award.award(player, ChangeReason.QUEST_REWARD);
                    PersistenceScope.afterFlush(() -> callbacks.add("失败通知"));
                    throw failure;
                })));
        assertEquals(10, resources.getResource(1));
        assertEquals(0, resources.getResource(2));
        data.flushPendingChanges();
        assertEquals(1, store.batches);
        assertTrue(callbacks.isEmpty());
        award.award(player, ChangeReason.QUEST_REWARD);
        assertEquals(5, resources.getResource(2));
        assertEquals(2, store.batches);
    }

    @Test
    public void innerFailurePreservesOuterDirtyValueAndCallback() {
        Store store = new Store();
        Player player = player(store);
        ResourceModule resources = resource(player);
        List<Integer> callbacks = new ArrayList<>();
        assertTrue(PersistenceScope.runTransaction(() -> {
            resources.addResource(1, 10);
            PersistenceScope.afterFlush(player, () -> callbacks.add(1));
            assertFalse(PersistenceScope.runTransaction(() -> {
                resources.addResource(1, 2);
                resources.deductResource(1, 5);
                PersistenceScope.afterFlush(player, () -> callbacks.add(2));
                return false;
            }));
            assertEquals(10, resources.getResource(1));
            assertEquals(0, store.batches);
            return true;
        }));
        assertEquals(List.of(1), callbacks);
        assertEquals(1, store.batches);
    }

    @Test
    public void earlyFlushCannotPublishUncommittedChanges() {
        Store store = new Store();
        Player player = player(store);
        PlayerData data = player.getPlayerData();
        assertFalse(PersistenceScope.runTransaction(() -> {
            resource(player).addResource(1, 10);
            assertThrows(IllegalStateException.class, data::flushPendingChanges);
            assertThrows(IllegalStateException.class, PersistenceScope::flushCurrent);
            return false;
        }));
        assertEquals(0, store.batches);
        assertEquals(0, resource(player).getResource(1));
    }

    @Test
    public void brokenUndoDoesNotPreventRemainingRestores() {
        Player player = player(new Store());
        IllegalArgumentException failure = new IllegalArgumentException("业务失败");
        assertSame(failure, assertThrows(IllegalArgumentException.class, () ->
                PersistenceScope.runTransaction(() -> {
                    resource(player).addResource(1, 10);
                    PersistenceScope.recordUndo(() -> { throw new IllegalStateException("撤销失败"); });
                    throw failure;
                })));
        assertEquals(1, failure.getSuppressed().length);
        assertEquals(0, resource(player).getResource(1));
        assertFalse(PersistenceScope.isTransactionActive());
    }
}
