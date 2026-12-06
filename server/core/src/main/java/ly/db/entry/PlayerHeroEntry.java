package ly.db.entry;

import ly.db.AbstractEntry;
import ly.db.DbMeta;

/** 玩家独立记录；setter 自动登记变化，由玩家保存边界提交。 */
@DbMeta.DbTable(
        name = "player_hero",
        uniqueKeys = {"player_id,hero_id"})
public final class PlayerHeroEntry extends AbstractEntry {
    @DbMeta.DbMasterKey(name = "id")
    @DbMeta.DbField(name = "id")
    private Long id;

    @DbMeta.DbField(name = "player_id", nullable = false)
    private Long playerId;

    @DbMeta.DbField(name = "hero_id", nullable = false)
    private Integer heroId;

    @DbMeta.DbField(name = "level", nullable = false)
    private Integer level;

    @DbMeta.DbField(name = "star", nullable = false)
    private Integer star;

    @DbMeta.DbField(name = "awaken", nullable = false)
    private Integer awaken;

    @DbMeta.DbField(name = "exp", nullable = false)
    private Long exp;

    @Override
    protected String[] allDirtyFieldNames() {
        return new String[] {"player_id", "hero_id", "level", "star", "awaken", "exp"};
    }

    public Long getId() {
        return id;
    }

    public void setId(Long value) {
        checkPrimaryKeyChange(id, value);
        beforeChange(this, 0, this.id, (entry, old) -> entry.id = old);
        id = value;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long value) {
        checkPrimaryKeyChange(playerId, value);
        if (java.util.Objects.equals(playerId, value)) {
            return;
        }
        beforeChange(this, 1, this.playerId, (entry, old) -> entry.playerId = old);
        autoAddCurVersion();
        playerId = value;
        markFieldDirty(0);
    }

    public Integer getHeroId() {
        return heroId;
    }

    public void setHeroId(Integer value) {
        checkPrimaryKeyChange(heroId, value);
        if (java.util.Objects.equals(heroId, value)) {
            return;
        }
        beforeChange(this, 2, this.heroId, (entry, old) -> entry.heroId = old);
        autoAddCurVersion();
        heroId = value;
        markFieldDirty(1);
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer value) {
        if (java.util.Objects.equals(level, value)) {
            return;
        }
        beforeChange(this, 3, this.level, (entry, old) -> entry.level = old);
        autoAddCurVersion();
        level = value;
        markFieldDirty(2);
    }

    public Integer getStar() {
        return star;
    }

    public void setStar(Integer value) {
        if (java.util.Objects.equals(star, value)) {
            return;
        }
        beforeChange(this, 4, this.star, (entry, old) -> entry.star = old);
        autoAddCurVersion();
        star = value;
        markFieldDirty(3);
    }

    public Integer getAwaken() {
        return awaken;
    }

    public void setAwaken(Integer value) {
        if (java.util.Objects.equals(awaken, value)) {
            return;
        }
        beforeChange(this, 5, this.awaken, (entry, old) -> entry.awaken = old);
        autoAddCurVersion();
        awaken = value;
        markFieldDirty(4);
    }

    public Long getExp() {
        return exp;
    }

    public void setExp(Long value) {
        if (java.util.Objects.equals(exp, value)) {
            return;
        }
        beforeChange(this, 6, this.exp, (entry, old) -> entry.exp = old);
        autoAddCurVersion();
        exp = value;
        markFieldDirty(5);
    }
}
