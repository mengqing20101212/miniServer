package ly.db.entry;

import ly.db.AbstractEntry;
import ly.db.DbMeta;

/*
 * 自动生成的代码, 如需改动需要在 @@@@@自定义区修改@@@@@
 */
@DbMeta.DbTable(name = "share_month")
public class ShareMonthEntry extends AbstractEntry {
  private static final String[] DIRTY_FIELDS = {
      "id", "code", "daily_time", "open", "high", "low", "close", "preclose", "volume", "amount", "adjustflag", "turn", "pctChg"
  };

  @DbMeta.DbMasterKey(name="id", autoIncrement=true)
  @DbMeta.DbField(name="id")
  private Long id;
  @DbMeta.DbField(name="code")
  private String code;

  /**交易所行情日期*/
  @DbMeta.DbField(name="daily_time")
  private java.time.LocalDate daily_time;

  /**开盘价*/
  @DbMeta.DbField(name="open")
  private String open;

  /**最高价*/
  @DbMeta.DbField(name="high")
  private String high;

  /**最低价*/
  @DbMeta.DbField(name="low")
  private String low;

  /**收盘价*/
  @DbMeta.DbField(name="close")
  private String close;

  /**前收盘价*/
  @DbMeta.DbField(name="preclose")
  private String preclose;

  /**成交量（累计 单位：股）*/
  @DbMeta.DbField(name="volume")
  private Long volume;

  /**成交额（单位：人民币元）*/
  @DbMeta.DbField(name="amount")
  private Long amount;

  /**复权状态(1：后复权， 2：前复权，3：不复权）*/
  @DbMeta.DbField(name="adjustflag")
  private Integer adjustflag;

  /**换手率	[指定交易日的成交量(股)/指定交易日的股票的流通股总股数(股)]*100%*/
  @DbMeta.DbField(name="turn")
  private String turn;

  /**涨跌幅（百分比）	日涨跌幅=[(指定交易日的收盘价-指定交易日前收盘价)/指定交易日前收盘价]*100%*/
  @DbMeta.DbField(name="pctChg")
  private String pctChg;
  public ShareMonthEntry() {
    initDirtyState(DIRTY_FIELDS.length);
  }

  @Override
  protected String[] allDirtyFieldNames() {
    return DIRTY_FIELDS;
  }
  public void save() {
    ShareMonthEntryHelper.save(this);
  }

  public void update() {
    ShareMonthEntryHelper.update(this);
  }

  public void delete() {
    ShareMonthEntryHelper.delete(this);
  }

  public void asyncSave() {
    ShareMonthEntryHelper.asyncSave(this);
  }

  public void asyncUpdate() {
    ShareMonthEntryHelper.asyncUpdate(this);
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
 public void setCode(String Code) {
    if (java.util.Objects.deepEquals(this.code, Code)) { return; }
    beforeChange(this, 1, this.code, (entry, old) -> entry.code = old);
    this.code = Code;
    autoAddCurVersion();
    markFieldDirty(1);
  }
  public String getCode() {
    return code;
  }
 public void setDailyTime(java.time.LocalDate DailyTime) {
    if (java.util.Objects.deepEquals(this.daily_time, DailyTime)) { return; }
    beforeChange(this, 2, this.daily_time, (entry, old) -> entry.daily_time = old);
    this.daily_time = DailyTime;
    autoAddCurVersion();
    markFieldDirty(2);
  }
  public java.time.LocalDate getDailyTime() {
    return daily_time;
  }
 public void setOpen(String Open) {
    if (java.util.Objects.deepEquals(this.open, Open)) { return; }
    beforeChange(this, 3, this.open, (entry, old) -> entry.open = old);
    this.open = Open;
    autoAddCurVersion();
    markFieldDirty(3);
  }
  public String getOpen() {
    return open;
  }
 public void setHigh(String High) {
    if (java.util.Objects.deepEquals(this.high, High)) { return; }
    beforeChange(this, 4, this.high, (entry, old) -> entry.high = old);
    this.high = High;
    autoAddCurVersion();
    markFieldDirty(4);
  }
  public String getHigh() {
    return high;
  }
 public void setLow(String Low) {
    if (java.util.Objects.deepEquals(this.low, Low)) { return; }
    beforeChange(this, 5, this.low, (entry, old) -> entry.low = old);
    this.low = Low;
    autoAddCurVersion();
    markFieldDirty(5);
  }
  public String getLow() {
    return low;
  }
 public void setClose(String Close) {
    if (java.util.Objects.deepEquals(this.close, Close)) { return; }
    beforeChange(this, 6, this.close, (entry, old) -> entry.close = old);
    this.close = Close;
    autoAddCurVersion();
    markFieldDirty(6);
  }
  public String getClose() {
    return close;
  }
 public void setPreclose(String Preclose) {
    if (java.util.Objects.deepEquals(this.preclose, Preclose)) { return; }
    beforeChange(this, 7, this.preclose, (entry, old) -> entry.preclose = old);
    this.preclose = Preclose;
    autoAddCurVersion();
    markFieldDirty(7);
  }
  public String getPreclose() {
    return preclose;
  }
 public void setVolume(Long Volume) {
    if (java.util.Objects.deepEquals(this.volume, Volume)) { return; }
    beforeChange(this, 8, this.volume, (entry, old) -> entry.volume = old);
    this.volume = Volume;
    autoAddCurVersion();
    markFieldDirty(8);
  }
  public Long getVolume() {
    return volume;
  }
 public void setAmount(Long Amount) {
    if (java.util.Objects.deepEquals(this.amount, Amount)) { return; }
    beforeChange(this, 9, this.amount, (entry, old) -> entry.amount = old);
    this.amount = Amount;
    autoAddCurVersion();
    markFieldDirty(9);
  }
  public Long getAmount() {
    return amount;
  }
 public void setAdjustflag(Integer Adjustflag) {
    if (java.util.Objects.deepEquals(this.adjustflag, Adjustflag)) { return; }
    beforeChange(this, 10, this.adjustflag, (entry, old) -> entry.adjustflag = old);
    this.adjustflag = Adjustflag;
    autoAddCurVersion();
    markFieldDirty(10);
  }
  public Integer getAdjustflag() {
    return adjustflag;
  }
 public void setTurn(String Turn) {
    if (java.util.Objects.deepEquals(this.turn, Turn)) { return; }
    beforeChange(this, 11, this.turn, (entry, old) -> entry.turn = old);
    this.turn = Turn;
    autoAddCurVersion();
    markFieldDirty(11);
  }
  public String getTurn() {
    return turn;
  }
 public void setPctchg(String Pctchg) {
    if (java.util.Objects.deepEquals(this.pctChg, Pctchg)) { return; }
    beforeChange(this, 12, this.pctChg, (entry, old) -> entry.pctChg = old);
    this.pctChg = Pctchg;
    autoAddCurVersion();
    markFieldDirty(12);
  }
  public String getPctchg() {
    return pctChg;
  }

  // @@@@@自定义方法开始区@@@@@

  // @@@@@自定义方法结束区@@@@@

  @Override
  public String toString() {
    return "ShareMonthEntry{"
+
        ", id="+id+
        ", code="+code+
        ", daily_time="+daily_time+
        ", open="+open+
        ", high="+high+
        ", low="+low+
        ", close="+close+
        ", preclose="+preclose+
        ", volume="+volume+
        ", amount="+amount+
        ", adjustflag="+adjustflag+
        ", turn="+turn+
        ", pctChg="+pctChg
        + '}';
  }
}
