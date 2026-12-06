package ly.db.entry;

import ly.db.AbstractEntry;
import ly.db.DbMeta;

/*
 * 自动生成风格的实体代码，业务扩展请放在自定义区。
 */
@DbMeta.DbTable(name = "security_event_log")
public class SecurityEventLogEntry extends AbstractEntry {
  private static final String[] DIRTY_FIELDS = {
      "id", "event_type", "server_id", "ip", "account", "account_id", "player_id", "cmd",
      "sid", "seq", "reason", "extra", "create_time"
  };

  /** 安全事件ID */
  @DbMeta.DbMasterKey(name = "id", autoIncrement = true)
  @DbMeta.DbField(name = "id")
  private Long id;

  /** 事件类型：1=封禁，2=解除封禁，3=拦截，4=频率异常 */
  @DbMeta.DbField(name = "event_type")
  private Integer event_type;

  /** 产生事件的服务器ID */
  @DbMeta.DbField(name = "server_id")
  private String server_id;

  /** 客户端IP */
  @DbMeta.DbField(name = "ip")
  private String ip;

  /** 账号名 */
  @DbMeta.DbField(name = "account")
  private String account;

  /** 账号ID */
  @DbMeta.DbField(name = "account_id")
  private Long account_id;

  /** 角色ID */
  @DbMeta.DbField(name = "player_id")
  private Long player_id;

  /** 协议号 */
  @DbMeta.DbField(name = "cmd")
  private Integer cmd;

  /** 客户端连接ID */
  @DbMeta.DbField(name = "sid")
  private Integer sid;

  /** 客户端序列号 */
  @DbMeta.DbField(name = "seq")
  private Integer seq;

  /** 事件原因 */
  @DbMeta.DbField(name = "reason")
  private String reason;

  /** 额外信息 */
  @DbMeta.DbField(name = "extra")
  private String extra;

  /** 创建时间 */
  @DbMeta.DbField(name = "create_time")
  private java.time.LocalDateTime create_time;

  public SecurityEventLogEntry() {
    initDirtyState(DIRTY_FIELDS.length);
  }

  @Override
  protected String[] allDirtyFieldNames() {
    return DIRTY_FIELDS;
  }

  public void save() {
    SecurityEventLogEntryHelper.save(this);
  }

  public void update() {
    SecurityEventLogEntryHelper.update(this);
  }

  public void delete() {
    SecurityEventLogEntryHelper.delete(this);
  }

  public void asyncSave() {
    SecurityEventLogEntryHelper.asyncSave(this);
  }

  public void asyncUpdate() {
    SecurityEventLogEntryHelper.asyncUpdate(this);
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    checkPrimaryKeyChange(this.id, id);
    if (java.util.Objects.deepEquals(this.id, id)) { return; }
    beforeChange(this, 0, this.id, (entry, old) -> entry.id = old);
    this.id = id;
    autoAddCurVersion();
    markFieldDirty(0);
  }

  public Integer getEventType() {
    return event_type;
  }

  public void setEventType(Integer eventType) {
    if (java.util.Objects.deepEquals(this.event_type, eventType)) { return; }
    beforeChange(this, 1, this.event_type, (entry, old) -> entry.event_type = old);
    this.event_type = eventType;
    autoAddCurVersion();
    markFieldDirty(1);
  }

  public String getServerId() {
    return server_id;
  }

  public void setServerId(String serverId) {
    if (java.util.Objects.deepEquals(this.server_id, serverId)) { return; }
    beforeChange(this, 2, this.server_id, (entry, old) -> entry.server_id = old);
    this.server_id = serverId;
    autoAddCurVersion();
    markFieldDirty(2);
  }

  public String getIp() {
    return ip;
  }

  public void setIp(String ip) {
    if (java.util.Objects.deepEquals(this.ip, ip)) { return; }
    beforeChange(this, 3, this.ip, (entry, old) -> entry.ip = old);
    this.ip = ip;
    autoAddCurVersion();
    markFieldDirty(3);
  }

  public String getAccount() {
    return account;
  }

  public void setAccount(String account) {
    if (java.util.Objects.deepEquals(this.account, account)) { return; }
    beforeChange(this, 4, this.account, (entry, old) -> entry.account = old);
    this.account = account;
    autoAddCurVersion();
    markFieldDirty(4);
  }

  public Long getAccountId() {
    return account_id;
  }

  public void setAccountId(Long accountId) {
    if (java.util.Objects.deepEquals(this.account_id, accountId)) { return; }
    beforeChange(this, 5, this.account_id, (entry, old) -> entry.account_id = old);
    this.account_id = accountId;
    autoAddCurVersion();
    markFieldDirty(5);
  }

  public Long getPlayerId() {
    return player_id;
  }

  public void setPlayerId(Long playerId) {
    if (java.util.Objects.deepEquals(this.player_id, playerId)) { return; }
    beforeChange(this, 6, this.player_id, (entry, old) -> entry.player_id = old);
    this.player_id = playerId;
    autoAddCurVersion();
    markFieldDirty(6);
  }

  public Integer getCmd() {
    return cmd;
  }

  public void setCmd(Integer cmd) {
    if (java.util.Objects.deepEquals(this.cmd, cmd)) { return; }
    beforeChange(this, 7, this.cmd, (entry, old) -> entry.cmd = old);
    this.cmd = cmd;
    autoAddCurVersion();
    markFieldDirty(7);
  }

  public Integer getSid() {
    return sid;
  }

  public void setSid(Integer sid) {
    if (java.util.Objects.deepEquals(this.sid, sid)) { return; }
    beforeChange(this, 8, this.sid, (entry, old) -> entry.sid = old);
    this.sid = sid;
    autoAddCurVersion();
    markFieldDirty(8);
  }

  public Integer getSeq() {
    return seq;
  }

  public void setSeq(Integer seq) {
    if (java.util.Objects.deepEquals(this.seq, seq)) { return; }
    beforeChange(this, 9, this.seq, (entry, old) -> entry.seq = old);
    this.seq = seq;
    autoAddCurVersion();
    markFieldDirty(9);
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    if (java.util.Objects.deepEquals(this.reason, reason)) { return; }
    beforeChange(this, 10, this.reason, (entry, old) -> entry.reason = old);
    this.reason = reason;
    autoAddCurVersion();
    markFieldDirty(10);
  }

  public String getExtra() {
    return extra;
  }

  public void setExtra(String extra) {
    if (java.util.Objects.deepEquals(this.extra, extra)) { return; }
    beforeChange(this, 11, this.extra, (entry, old) -> entry.extra = old);
    this.extra = extra;
    autoAddCurVersion();
    markFieldDirty(11);
  }

  public java.time.LocalDateTime getCreateTime() {
    return create_time;
  }

  public void setCreateTime(java.time.LocalDateTime createTime) {
    if (java.util.Objects.deepEquals(this.create_time, createTime)) { return; }
    beforeChange(this, 12, this.create_time, (entry, old) -> entry.create_time = old);
    this.create_time = createTime;
    autoAddCurVersion();
    markFieldDirty(12);
  }

  // @@@@@自定义方法开始区@@@@@

  // @@@@@自定义方法结束区@@@@@
}
