package ly.db.entry;

import java.time.LocalDateTime;
import java.util.Arrays;

import ly.db.AbstractEntry;
import ly.db.DbMeta;

/**
 * 玩家场景投影数据库记录。
 *
 * <p>它只保存 SceneServer 重建地图所需的数据，不承载英雄、背包等 GameServer 养成模块。
 */
@DbMeta.DbTable(name = "player_scene", uniqueKeys = {"scene_id,player_id"})
public final class PlayerSceneEntry extends AbstractEntry {
  private static final String[] DIRTY_FIELDS = {
      "player_id", "scene_id", "city_object_id", "alliance_id", "city_x", "city_y",
      "city_level", "city_state_version", "fog_data", "data_version", "revision", "deleted",
      "update_time"
  };

  @DbMeta.DbMasterKey(name = "id", autoIncrement = true)
  @DbMeta.DbField(name = "id")
  /** 数据库自增主键；业务分页和幂等使用 scene_id + player_id。 */
  private Long id;

  /** 玩家唯一 ID。 */
  @DbMeta.DbField(name = "player_id", nullable = false)
  private Long playerId;

  /** 逻辑场景 ID，本服世界与跨服世界分别保存。 */
  @DbMeta.DbField(name = "scene_id", nullable = false)
  private String sceneId;

  /** 玩家主城在场景中的全局对象 ID。 */
  @DbMeta.DbField(name = "city_object_id", nullable = false)
  private Long cityObjectId;

  /** 地图敌我显示需要的联盟摘要，不包含完整联盟数据。 */
  @DbMeta.DbField(name = "alliance_id", nullable = false)
  private Long allianceId;

  /** 主城当前 X 格坐标。 */
  @DbMeta.DbField(name = "city_x", nullable = false)
  private Integer cityX;

  /** 主城当前 Y 格坐标。 */
  @DbMeta.DbField(name = "city_y", nullable = false)
  private Integer cityY;

  /** 地图展示需要的主城等级摘要。 */
  @DbMeta.DbField(name = "city_level", nullable = false)
  private Integer cityLevel;

  /** 主城地图状态版本，用于客户端增量同步和异步结果校验。 */
  @DbMeta.DbField(name = "city_state_version", nullable = false)
  private Integer cityStateVersion;

  /** 每个玩家独立的永久探索 BitSet 压缩字节。 */
  @DbMeta.DbField(name = "fog_data", columnType = "MEDIUMBLOB", nullable = false)
  private byte[] fogData;

  /** fog_data 与玩家场景投影的结构版本。 */
  @DbMeta.DbField(name = "data_version", nullable = false)
  private Integer dataVersion;

  /** 整条玩家场景投影的单调递增落库版本。 */
  @DbMeta.DbField(name = "revision", nullable = false)
  private Long revision;

  /** 迁服或删除角色时的逻辑删除标记。 */
  @DbMeta.DbField(name = "deleted", nullable = false)
  private Integer deleted;

  /** 投影生成时间。 */
  @DbMeta.DbField(name = "update_time", columnType = "DATETIME(6)", nullable = false)
  private LocalDateTime updateTime;

  public PlayerSceneEntry() {
    initDirtyState(DIRTY_FIELDS.length);
  }

  @Override
  protected String[] allDirtyFieldNames() {
    return DIRTY_FIELDS;
  }

  /** 按场景与玩家复合唯一键保存，并只允许更大的 revision 覆盖旧快照。 */
  public boolean upsertIfNewer() {
    return PlayerSceneEntryHelper.upsertIfNewer(this);
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    checkPrimaryKeyChange(this.id, id);
    if (java.util.Objects.deepEquals(this.id, id)) { return; }
    beforeChange(this, 0, this.id, (entry, old) -> entry.id = old);
    this.id = id;
  }

  public Long getPlayerId() {
    return playerId;
  }

  public void setPlayerId(Long playerId) {
    if (java.util.Objects.deepEquals(this.playerId, playerId)) { return; }
    beforeChange(this, 1, this.playerId, (entry, old) -> entry.playerId = old);
    this.playerId = playerId;
    changed(0);
  }

  public String getSceneId() {
    return sceneId;
  }

  public void setSceneId(String sceneId) {
    if (java.util.Objects.deepEquals(this.sceneId, sceneId)) { return; }
    beforeChange(this, 2, this.sceneId, (entry, old) -> entry.sceneId = old);
    this.sceneId = sceneId;
    changed(1);
  }

  public Long getCityObjectId() {
    return cityObjectId;
  }

  public void setCityObjectId(Long cityObjectId) {
    if (java.util.Objects.deepEquals(this.cityObjectId, cityObjectId)) { return; }
    beforeChange(this, 3, this.cityObjectId, (entry, old) -> entry.cityObjectId = old);
    this.cityObjectId = cityObjectId;
    changed(2);
  }

  public Long getAllianceId() {
    return allianceId;
  }

  public void setAllianceId(Long allianceId) {
    if (java.util.Objects.deepEquals(this.allianceId, allianceId)) { return; }
    beforeChange(this, 4, this.allianceId, (entry, old) -> entry.allianceId = old);
    this.allianceId = allianceId;
    changed(3);
  }

  public Integer getCityX() {
    return cityX;
  }

  public void setCityX(Integer cityX) {
    if (java.util.Objects.deepEquals(this.cityX, cityX)) { return; }
    beforeChange(this, 5, this.cityX, (entry, old) -> entry.cityX = old);
    this.cityX = cityX;
    changed(4);
  }

  public Integer getCityY() {
    return cityY;
  }

  public void setCityY(Integer cityY) {
    if (java.util.Objects.deepEquals(this.cityY, cityY)) { return; }
    beforeChange(this, 6, this.cityY, (entry, old) -> entry.cityY = old);
    this.cityY = cityY;
    changed(5);
  }

  public Integer getCityLevel() {
    return cityLevel;
  }

  public void setCityLevel(Integer cityLevel) {
    if (java.util.Objects.deepEquals(this.cityLevel, cityLevel)) { return; }
    beforeChange(this, 7, this.cityLevel, (entry, old) -> entry.cityLevel = old);
    this.cityLevel = cityLevel;
    changed(6);
  }

  public Integer getCityStateVersion() {
    return cityStateVersion;
  }

  public void setCityStateVersion(Integer cityStateVersion) {
    if (java.util.Objects.deepEquals(this.cityStateVersion, cityStateVersion)) { return; }
    beforeChange(this, 8, this.cityStateVersion, (entry, old) -> entry.cityStateVersion = old);
    this.cityStateVersion = cityStateVersion;
    changed(7);
  }

  public byte[] getFogData() {
    return fogData == null ? new byte[0] : Arrays.copyOf(fogData, fogData.length);
  }

  public void setFogData(byte[] fogData) {
    beforeChange(this, 9, this.fogData, (entry, old) -> entry.fogData = old);
    this.fogData = fogData == null ? new byte[0] : Arrays.copyOf(fogData, fogData.length);
    changed(8);
  }

  public Integer getDataVersion() {
    return dataVersion;
  }

  public void setDataVersion(Integer dataVersion) {
    if (java.util.Objects.deepEquals(this.dataVersion, dataVersion)) { return; }
    beforeChange(this, 10, this.dataVersion, (entry, old) -> entry.dataVersion = old);
    this.dataVersion = dataVersion;
    changed(9);
  }

  public Long getRevision() {
    return revision;
  }

  public void setRevision(Long revision) {
    if (java.util.Objects.deepEquals(this.revision, revision)) { return; }
    beforeChange(this, 11, this.revision, (entry, old) -> entry.revision = old);
    this.revision = revision;
    changed(10);
  }

  public Integer getDeleted() {
    return deleted;
  }

  public void setDeleted(Integer deleted) {
    if (java.util.Objects.deepEquals(this.deleted, deleted)) { return; }
    beforeChange(this, 12, this.deleted, (entry, old) -> entry.deleted = old);
    this.deleted = deleted;
    changed(11);
  }

  public LocalDateTime getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(LocalDateTime updateTime) {
    if (java.util.Objects.deepEquals(this.updateTime, updateTime)) { return; }
    beforeChange(this, 13, this.updateTime, (entry, old) -> entry.updateTime = old);
    this.updateTime = updateTime;
    changed(12);
  }

  private void changed(int fieldIndex) {
    autoAddCurVersion();
    markFieldDirty(fieldIndex);
  }
}
