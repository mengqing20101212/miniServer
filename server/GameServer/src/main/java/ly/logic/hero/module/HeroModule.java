package ly.logic.hero.module;

import com.baidu.bjf.remoting.protobuf.FieldType;
import com.baidu.bjf.remoting.protobuf.annotation.Ignore;
import com.baidu.bjf.remoting.protobuf.annotation.Protobuf;
import com.baidu.bjf.remoting.protobuf.annotation.ProtobufClass;

import ly.config.HeroInfoConfig;
import ly.config.HeroInfoConfigManager;
import ly.config.HeroExpConfig;
import ly.config.HeroExpConfigManager;
import ly.proto.Hero;
import ly.db.entry.PlayerHeroEntry;
import ly.logic.player.AbstractModule;
import ly.logic.player.event.PlayerEventParam;
import ly.logic.player.event.PlayerEventType;

import ly.db.TransactionList;
import java.util.Collections;
import java.util.List;

/** 英雄记录独立保存，模块 Blob 只保存容量等少量状态。 */
@ProtobufClass
public class HeroModule extends AbstractModule {
    @Ignore private final List<PlayerHeroEntry> heroes = new TransactionList<>();

    @Protobuf(fieldType = FieldType.INT32, order = 1, required = false)
    private int maxHeroCount = 100;

    public int getMaxHeroCount() {
        return maxHeroCount;
    }

    public void setMaxHeroCount(int value) {
        if (value < heroes.size()) {
            throw new IllegalArgumentException("capacity below hero count");
        }
        if (maxHeroCount == value) {
            return;
        }
        if (ly.db.PersistenceScope.isTransactionActive()) {
            int previous = maxHeroCount;
            ly.db.PersistenceScope.recordUndo(() -> maxHeroCount = previous);
        }
        maxHeroCount = value;
        markModuleDataDirty();
    }

    @Override
    public void onLoadData() {
        heroes.clear();
        heroes.addAll(player.getPlayerData().loadHeroEntries());
        for (PlayerHeroEntry entry : heroes) {
            player.getPlayerData().registerLoadedEntity(entry);
        }
    }

    @Override
    public void onOpenFunction() {}

    @Override
    public List<PlayerEventType> getRegisterEventTypes() {
        return Collections.emptyList();
    }

    @Override
    public void onEvent(PlayerEventParam event) {}

    public List<PlayerHeroEntry> getHeroList() {
        return Collections.unmodifiableList(heroes);
    }

    public Hero.SC_HeroList ownedHeroList() {
        Hero.SC_HeroList.Builder list = Hero.SC_HeroList.newBuilder();
        for (PlayerHeroEntry hero : heroes) list.addHeroList(buildHeroInfo(hero));
        return list.build();
    }

    /** 构建英雄信息 */
    public Hero.HeroInfo buildHeroInfo(PlayerHeroEntry entry) {
        Hero.HeroInfo.Builder builder = Hero.HeroInfo.newBuilder();
        builder.setHeroUid(entry.getId());
        builder.setHeroId(entry.getHeroId());
        builder.setLevel(entry.getLevel());
        builder.setStar(entry.getStar());
        builder.setAwaken(entry.getAwaken());
        builder.setExp(entry.getExp());

        // 计算升级所需经验
        long maxExp = calcMaxExp(entry.getHeroId(), entry.getLevel());
        builder.setMaxExp(maxExp);

        return builder.build();
    }

    /** 计算升级所需经验 */
    private long calcMaxExp(int heroId, int level) {
        HeroInfoConfig heroConfig = HeroInfoConfigManager.getInstance().getConfigMap().get(heroId);
        if (heroConfig == null) {
            return 0;
        }

        HeroExpConfig expConfig =
                HeroExpConfigManager.getInstance()
                        .getByModelIdAndLevel(heroConfig.expModelId, level + 1);
        if (expConfig == null) {
            return 0; // 已达最高等级
        }

        return expConfig.exp;
    }

    public PlayerHeroEntry getHero(long uid) {
        for (PlayerHeroEntry entry : heroes) {
            if (entry.getId() == uid) {
                return entry;
            }
        }
        return null;
    }

    public boolean hasHero(int heroId) {
        return getHeroByTemplate(heroId) != null;
    }

    public PlayerHeroEntry getHeroByTemplate(int heroId) {
        for (PlayerHeroEntry entry : heroes)
            if (entry.getHeroId() == heroId) return entry;
        return null;
    }

    public boolean canAddHeroes(java.util.Collection<Integer> ids) {
        if (heroes.size() + ids.size() > maxHeroCount) return false;
        for (int id : ids)
            if (hasHero(id) || !HeroInfoConfigManager.getInstance().getConfigMap().containsKey(id))
                return false;
        return true;
    }

    public PlayerHeroEntry addHero(int heroId) {
        if (heroes.size() >= maxHeroCount
                || HeroInfoConfigManager.getInstance().getConfigMap().get(heroId) == null) {
            return null;
        }
        for (PlayerHeroEntry entry : heroes) {
            if (entry.getHeroId() == heroId) {
                return null;
            }
        }
        PlayerHeroEntry entry = new PlayerHeroEntry();
        entry.setId(player.getPlayerData().generateEntityId());
        entry.setPlayerId(player.getPlayerId());
        entry.setHeroId(heroId);
        entry.setLevel(1);
        entry.setStar(1);
        entry.setAwaken(0);
        entry.setExp(0L);
        heroes.add(entry);
        player.getPlayerData().registerNewEntity(entry);
        return entry;
    }

    public boolean removeHero(long uid) {
        PlayerHeroEntry entry = getHero(uid);
        if (entry == null) {
            return false;
        }
        heroes.remove(entry);
        player.getPlayerData().registerDeletedEntity(entry);
        return true;
    }
}
