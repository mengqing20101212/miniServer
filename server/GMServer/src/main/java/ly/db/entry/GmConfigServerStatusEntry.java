package ly.db.entry;

import java.time.LocalDateTime;
import ly.db.AbstractEntry;
import ly.db.DbMeta;

/** 配表热更时单台服务器的准备/切换状态。 */
@DbMeta.DbTable(name = "gm_config_server_status")
public class GmConfigServerStatusEntry extends AbstractEntry {
  private static final String[] DIRTY_FIELDS = {
    "id", "publish_id", "version", "server_id", "server_type", "status", "error_msg", "create_time", "update_time"
  };

  @DbMeta.DbMasterKey(name = "id", autoIncrement = true)
  @DbMeta.DbField(name = "id")
  private Long id;

  @DbMeta.DbField(name = "publish_id")
  private String publish_id;

  @DbMeta.DbField(name = "version")
  private String version;

  @DbMeta.DbField(name = "server_id")
  private String server_id;

  @DbMeta.DbField(name = "server_type")
  private String server_type;

  @DbMeta.DbField(name = "status")
  private String status;

  @DbMeta.DbField(name = "error_msg", columnType = "TEXT")
  private String error_msg;

  @DbMeta.DbField(name = "create_time")
  private LocalDateTime create_time;

  @DbMeta.DbField(name = "update_time")
  private LocalDateTime update_time;

  public GmConfigServerStatusEntry() {
    initDirtyState(DIRTY_FIELDS.length);
  }

  @Override
  protected String[] allDirtyFieldNames() {
    return DIRTY_FIELDS;
  }

  public Long getId() { return id; }
  public void setId(Long id) {
    checkPrimaryKeyChange(this.id, id); if (java.util.Objects.deepEquals(this.id, id)) { return; }
    beforeChange(this, 0, this.id, (entry, old) -> entry.id = old);
    this.id = id; autoAddCurVersion(); markFieldDirty(0);
  }
  public String getPublishId() { return publish_id; }
  public void setPublishId(String publishId) { if (java.util.Objects.deepEquals(this.publish_id, publishId)) { return; }
    beforeChange(this, 1, this.publish_id, (entry, old) -> entry.publish_id = old);
    this.publish_id = publishId; autoAddCurVersion(); markFieldDirty(1);
  }
  public String getVersion() { return version; }
  public void setVersion(String version) { if (java.util.Objects.deepEquals(this.version, version)) { return; }
    beforeChange(this, 2, this.version, (entry, old) -> entry.version = old);
    this.version = version; autoAddCurVersion(); markFieldDirty(2);
  }
  public String getServerId() { return server_id; }
  public void setServerId(String serverId) { if (java.util.Objects.deepEquals(this.server_id, serverId)) { return; }
    beforeChange(this, 3, this.server_id, (entry, old) -> entry.server_id = old);
    this.server_id = serverId; autoAddCurVersion(); markFieldDirty(3);
  }
  public String getServerType() { return server_type; }
  public void setServerType(String serverType) { if (java.util.Objects.deepEquals(this.server_type, serverType)) { return; }
    beforeChange(this, 4, this.server_type, (entry, old) -> entry.server_type = old);
    this.server_type = serverType; autoAddCurVersion(); markFieldDirty(4);
  }
  public String getStatus() { return status; }
  public void setStatus(String status) { if (java.util.Objects.deepEquals(this.status, status)) { return; }
    beforeChange(this, 5, this.status, (entry, old) -> entry.status = old);
    this.status = status; autoAddCurVersion(); markFieldDirty(5);
  }
  public String getErrorMsg() { return error_msg; }
  public void setErrorMsg(String errorMsg) { if (java.util.Objects.deepEquals(this.error_msg, errorMsg)) { return; }
    beforeChange(this, 6, this.error_msg, (entry, old) -> entry.error_msg = old);
    this.error_msg = errorMsg; autoAddCurVersion(); markFieldDirty(6);
  }
  public LocalDateTime getCreateTime() { return create_time; }
  public void setCreateTime(LocalDateTime createTime) { if (java.util.Objects.deepEquals(this.create_time, createTime)) { return; }
    beforeChange(this, 7, this.create_time, (entry, old) -> entry.create_time = old);
    this.create_time = createTime; autoAddCurVersion(); markFieldDirty(7);
  }
  public LocalDateTime getUpdateTime() { return update_time; }
  public void setUpdateTime(LocalDateTime updateTime) { if (java.util.Objects.deepEquals(this.update_time, updateTime)) { return; }
    beforeChange(this, 8, this.update_time, (entry, old) -> entry.update_time = old);
    this.update_time = updateTime; autoAddCurVersion(); markFieldDirty(8);
  }
}
