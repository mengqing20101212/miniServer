package ly.db.entry;

import ly.db.AbstractEntry;
import ly.db.DbMeta;

/*
 * 自动生成的代码, 如需改动需要在 @@@@@自定义区修改@@@@@
 */
@DbMeta.DbTable(name = "game_item")
public class GameItemEntry extends AbstractEntry {
  private static final String[] DIRTY_FIELDS = {
      "id", "item_type", "item_name", "item_desc", "quantity", "owner_id", "acquire_time", "expire_time", "item_level", "enhance_count"
  };

  /**item id */
  @DbMeta.DbMasterKey(name="id", autoIncrement=true)
  @DbMeta.DbField(name="id")
  private Long id;

  /**物品类型*/
  @DbMeta.DbField(name="item_type")
  private Integer itemType;

  /**物品名称*/
  @DbMeta.DbField(name="item_name")
  private String itemName;

  /**物品描述*/
  @DbMeta.DbField(name="item_desc")
  private String itemDesc;

  /**物品数量*/
  @DbMeta.DbField(name="quantity")
  private Integer quantity;

  /**拥有者ID*/
  @DbMeta.DbField(name="owner_id")
  private Long ownerId;

  /**获取时间*/
  @DbMeta.DbField(name="acquire_time")
  private java.time.LocalDateTime acquireTime;

  /**过期时间*/
  @DbMeta.DbField(name="expire_time")
  private java.time.LocalDateTime expireTime;

  /**物品等级*/
  @DbMeta.DbField(name="item_level")
  private Integer itemLevel;

  /**强化次数*/
  @DbMeta.DbField(name="enhance_count")
  private Integer enhanceCount;
  public GameItemEntry() {
    initDirtyState(DIRTY_FIELDS.length);
  }

  @Override
  protected String[] allDirtyFieldNames() {
    return DIRTY_FIELDS;
  }

  public void save() {
    GameItemEntryHelper.save(this);
  }

  public void update() {
    GameItemEntryHelper.update(this);
  }

  public void delete() {
    GameItemEntryHelper.delete(this);
  }

  public void asyncSave() {
    GameItemEntryHelper.asyncSave(this);
  }

  public void asyncUpdate() {
    GameItemEntryHelper.asyncUpdate(this);
  }

 public void setId(Long Id) {
    checkPrimaryKeyChange(this.id, Id);
    if (java.util.Objects.deepEquals(this.id, Id)) { return; }
    beforeChange(this, 0, this.id, (entry, old) -> entry.id = old);
    this.id = Id;
    autoAddCurVersion();
    markFieldDirty(0);
  }
  public Long getId() {
    return id;
  }
 public void setItemtype(Integer Itemtype) {
    if (java.util.Objects.deepEquals(this.itemType, Itemtype)) { return; }
    beforeChange(this, 1, this.itemType, (entry, old) -> entry.itemType = old);
    this.itemType = Itemtype;
    autoAddCurVersion();
    markFieldDirty(1);
  }
  public Integer getItemtype() {
    return itemType;
  }
 public void setItemname(String Itemname) {
    if (java.util.Objects.deepEquals(this.itemName, Itemname)) { return; }
    beforeChange(this, 2, this.itemName, (entry, old) -> entry.itemName = old);
    this.itemName = Itemname;
    autoAddCurVersion();
    markFieldDirty(2);
  }
  public String getItemname() {
    return itemName;
  }
 public void setItemdesc(String Itemdesc) {
    if (java.util.Objects.deepEquals(this.itemDesc, Itemdesc)) { return; }
    beforeChange(this, 3, this.itemDesc, (entry, old) -> entry.itemDesc = old);
    this.itemDesc = Itemdesc;
    autoAddCurVersion();
    markFieldDirty(3);
  }
  public String getItemdesc() {
    return itemDesc;
  }
 public void setQuantity(Integer Quantity) {
    if (java.util.Objects.deepEquals(this.quantity, Quantity)) { return; }
    beforeChange(this, 4, this.quantity, (entry, old) -> entry.quantity = old);
    this.quantity = Quantity;
    autoAddCurVersion();
    markFieldDirty(4);
  }
  public Integer getQuantity() {
    return quantity;
  }
 public void setOwnerid(Long Ownerid) {
    if (java.util.Objects.deepEquals(this.ownerId, Ownerid)) { return; }
    beforeChange(this, 5, this.ownerId, (entry, old) -> entry.ownerId = old);
    this.ownerId = Ownerid;
    autoAddCurVersion();
    markFieldDirty(5);
  }
  public Long getOwnerid() {
    return ownerId;
  }
 public void setAcquiretime(java.time.LocalDateTime Acquiretime) {
    if (java.util.Objects.deepEquals(this.acquireTime, Acquiretime)) { return; }
    beforeChange(this, 6, this.acquireTime, (entry, old) -> entry.acquireTime = old);
    this.acquireTime = Acquiretime;
    autoAddCurVersion();
    markFieldDirty(6);
  }
  public java.time.LocalDateTime getAcquiretime() {
    return acquireTime;
  }
 public void setExpiretime(java.time.LocalDateTime Expiretime) {
    if (java.util.Objects.deepEquals(this.expireTime, Expiretime)) { return; }
    beforeChange(this, 7, this.expireTime, (entry, old) -> entry.expireTime = old);
    this.expireTime = Expiretime;
    autoAddCurVersion();
    markFieldDirty(7);
  }
  public java.time.LocalDateTime getExpiretime() {
    return expireTime;
  }
 public void setItemlevel(Integer Itemlevel) {
    if (java.util.Objects.deepEquals(this.itemLevel, Itemlevel)) { return; }
    beforeChange(this, 8, this.itemLevel, (entry, old) -> entry.itemLevel = old);
    this.itemLevel = Itemlevel;
    autoAddCurVersion();
    markFieldDirty(8);
  }
  public Integer getItemlevel() {
    return itemLevel;
  }
 public void setEnhancecount(Integer Enhancecount) {
    if (java.util.Objects.deepEquals(this.enhanceCount, Enhancecount)) { return; }
    beforeChange(this, 9, this.enhanceCount, (entry, old) -> entry.enhanceCount = old);
    this.enhanceCount = Enhancecount;
    autoAddCurVersion();
    markFieldDirty(9);
  }
  public Integer getEnhancecount() {
    return enhanceCount;
  }

  // @@@@@自定义方法开始区@@@@@

  // @@@@@自定义方法结束区@@@@@

  @Override
  public String toString() {
    return "GameItemEntry{"
+
        ", id="+id+
        ", itemType="+itemType+
        ", itemName="+itemName+
        ", itemDesc="+itemDesc+
        ", quantity="+quantity+
        ", ownerId="+ownerId+
        ", acquireTime="+acquireTime+
        ", expireTime="+expireTime+
        ", itemLevel="+itemLevel+
        ", enhanceCount="+enhanceCount
        + '}';
  }
}
