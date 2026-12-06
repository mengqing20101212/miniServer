package ly.net;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;
import ly.db.AbstractEntry;
import ly.db.entry.PlayerEntry;
import ly.db.entry.PlayerHeroEntry;
import ly.db.entry.PlayerResourceEntry;
import ly.proto.ErrorMsg;
import ly.proto.Server;
import ly.logic.player.Player;
import ly.logic.player.PlayerData;
import ly.logic.player.PlayerDataTestFactory;
import ly.logic.player.event.IPlayerEvent;
import ly.logic.player.event.PlayerEventManager;
import ly.logic.player.event.PlayerEventParam;
import ly.logic.player.event.PlayerEventSource;
import ly.logic.player.event.PlayerEventType;
import ly.net.packet.MessagePacket;
import ly.net.packet.MessagePacketFactory;
import ly.proto.Cmd;
import ly.proto.Hero;
import org.junit.Test;

public class GamePlayerUnifiedQueueTest {

    @Test
    public void shouldProcessEventAndPacketByEnqueueOrder() throws Exception {
        List<String> order = new ArrayList<>();
        GamePlayer gamePlayer = newBoundGamePlayer(order, "packet");

        gamePlayer.addEvent(PlayerEventParam.of(
                gamePlayerPlayer(gamePlayer), PlayerEventType.PASS_ONE_SECOND, PlayerEventSource.MODULE, 0L));
        gamePlayer.addPacket(heroListPacket(1));

        gamePlayer.tickWorkItem();
        gamePlayer.tickWorkItem();

        assertEquals(List.of("event", "packet"), order);
    }

    @Test
    public void shouldProcessPacketAndEventByEnqueueOrder() throws Exception {
        List<String> order = new ArrayList<>();
        GamePlayer gamePlayer = newBoundGamePlayer(order, "packet");

        gamePlayer.addPacket(heroListPacket(2));
        gamePlayer.addEvent(PlayerEventParam.of(
                gamePlayerPlayer(gamePlayer), PlayerEventType.PASS_ONE_SECOND, PlayerEventSource.MODULE, 0L));

        gamePlayer.tickWorkItem();
        gamePlayer.tickWorkItem();

        assertEquals(List.of("packet", "event"), order);
    }

    @Test
    public void packetFailureRestoresDirectSettersAndDiscardsSuccessReply() throws Exception {
        List<MessagePacket> sent = new ArrayList<>();
        List<String> order = new ArrayList<>();
        GamePlayer game = new GamePlayer(new GameConnectSession(1L) {
            @Override public boolean addSendPacket(MessagePacket packet) {
                order.add("发送");
                return sent.add(packet);
            }
        });
        Player player = new Player();
        PlayerEntry entry = new PlayerEntry();
        entry.setId(1L);
        entry.setLevel(1);
        entry.markPersisted();
        PlayerData data = new PlayerData(entry, new PlayerDataTestFactory.MemoryStore() {
            @Override public boolean acceptBatch(List<AbstractEntry> saves, List<AbstractEntry> deletes) {
                order.add("保存" + saves.size());
                return true;
            }
        });
        player.setPlayerData(data);
        player.setGamePlayer(game);
        PlayerHeroEntry hero = new PlayerHeroEntry();
        hero.setLevel(2);
        data.registerLoadedEntity(hero);
        PlayerResourceEntry resource = new PlayerResourceEntry();
        resource.setAmount(20L);
        data.registerLoadedEntity(resource);
        GameHandlerRouteManager.getInstance().register(Cmd.CMD.CS_HeroList, (context, request) -> {
            entry.setLevel(3);
            entry.setLevel(4);
            hero.setLevel(5);
            resource.setAmount(10L);
            player.sendMsg(Cmd.CMD.SC_HeroList, Hero.SC_HeroList.getDefaultInstance());
            switch (context.packet().getSeq()) {
                case 1 -> throw new IllegalStateException("模拟业务异常");
                case 2 -> player.sendErrorCode(Cmd.CMD.CS_HeroList, ErrorMsg.ErrorCode.PARAM_ERROR);
                case 3 -> player.sendMsg(Cmd.CMD.SC_HeroUnlock, Hero.SC_HeroUnlock.newBuilder()
                        .setResult(ErrorMsg.ErrorCode.RESOURCE_NOT_ENOUGH).build());
            }
        });

        for (int seq = 1; seq <= 3; seq++) {
            game.setLastCallId(99L);
            game.addPacket(heroListPacket(seq));
            game.tickWorkItem();
            assertEquals(Integer.valueOf(1), entry.getLevel());
            assertEquals(Integer.valueOf(2), hero.getLevel());
            assertEquals(Long.valueOf(20), resource.getAmount());
            assertEquals(0, entry.getDirtyFieldNames().length);
            assertEquals(seq - 1, sent.size());
        }
        assertEquals(List.of("发送", "发送"), order);
        assertEquals(Cmd.CMD.SC_ErrorCode_VALUE, Server.scGate2GameRpcGameCall.parseFrom(
                sent.getFirst().getData()).getClientCmd());
        assertEquals(Cmd.CMD.SC_HeroUnlock_VALUE, Server.scGate2GameRpcGameCall.parseFrom(
                sent.getLast().getData()).getClientCmd());

        game.setLastCallId(101L);
        game.addPacket(heroListPacket(4));
        game.tickWorkItem();
        assertEquals(List.of("发送", "发送", "保存3", "发送"), order);
        Server.scGate2GameRpcGameCall reply = Server.scGate2GameRpcGameCall.parseFrom(sent.getLast().getData());
        assertEquals(101L, reply.getCallId());
        assertEquals(100, reply.getClientSid());
        assertEquals(Cmd.CMD.SC_HeroList_VALUE, reply.getClientCmd());
        assertEquals(Integer.valueOf(4), entry.getLevel());
        assertEquals(Integer.valueOf(5), hero.getLevel());
        assertEquals(Long.valueOf(10), resource.getAmount());
    }

    private GamePlayer newBoundGamePlayer(List<String> order, String packetMark) {
        GamePlayer gamePlayer = new GamePlayer(null);
        Player player = new Player();
        player.setPlayerData(testPlayerData());
        player.setGamePlayer(gamePlayer);

        PlayerEventManager eventManager = player.getEventManager();
        eventManager.register(PlayerEventType.PASS_ONE_SECOND, new IPlayerEvent() {
            @Override
            public void onEvent(PlayerEventParam param) {
                order.add("event");
            }

            @Override
            public List<PlayerEventType> getRegisterEventTypes() {
                return List.of(PlayerEventType.PASS_ONE_SECOND);
            }
        });

        GameHandlerRouteManager.getInstance()
                .register(Cmd.CMD.CS_HeroList, (context, request) -> order.add(packetMark));
        return gamePlayer;
    }

    private Player gamePlayerPlayer(GamePlayer gamePlayer) {
        try {
            var field = GamePlayer.class.getDeclaredField("player");
            field.setAccessible(true);
            return (Player) field.get(gamePlayer);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private MessagePacket heroListPacket(int seq) {
        Hero.CS_HeroList request = Hero.CS_HeroList.newBuilder().build();
        return MessagePacketFactory.createMessagePacket(
                1L, Cmd.CMD.CS_HeroList_VALUE, request, seq, 100);
    }

    private PlayerData testPlayerData() {
        PlayerEntry entry = new PlayerEntry();
        entry.setId(1L);
        entry.setAccount("queue-test");
        entry.setName("QueueTest");
        return PlayerDataTestFactory.create(entry);
    }
}
