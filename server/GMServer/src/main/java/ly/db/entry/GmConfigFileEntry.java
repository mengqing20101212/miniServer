package ly.db.entry;

import java.time.LocalDateTime;
import ly.db.AbstractEntry;
import ly.db.DbMeta;

/** GM 上传的单个配表文件内容。 */
@DbMeta.DbTable(name = "gm_config_file")
public class GmConfigFileEntry extends AbstractEntry {
  private static final String[] DIRTY_FIELDS = {
    "id", "version", "file_name", "content", "content_md5", "file_size", "create_time", "update_time"
  };

  @DbMeta.DbMasterKey(name = "id", autoIncrement = true)
  @DbMeta.DbField(name = "id")
  private Long id;

  @DbMeta.DbField(name = "version")
  private String version;

  @DbMeta.DbField(name = "file_name")
  private String file_name;

  @DbMeta.DbField(name = "content", columnType = "LONGTEXT")
  private String content;

  @DbMeta.DbField(name = "content_md5")
  private String content_md5;

  @DbMeta.DbField(name = "file_size")
  private Integer file_size;

  @DbMeta.DbField(name = "create_time")
  private LocalDateTime create_time;

  @DbMeta.DbField(name = "update_time")
  private LocalDateTime update_time;

  public GmConfigFileEntry() {
    initDirtyState(DIRTY_FIELDS.length);
  }

  @Override
  protected String[] allDirtyFieldNames() {
    return DIRTY_FIELDS;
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

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    if (java.util.Objects.deepEquals(this.version, version)) { return; }
    beforeChange(this, 1, this.version, (entry, old) -> entry.version = old);
    this.version = version;
    autoAddCurVersion();
    markFieldDirty(1);
  }

  public String getFileName() {
    return file_name;
  }

  public void setFileName(String fileName) {
    if (java.util.Objects.deepEquals(this.file_name, fileName)) { return; }
    beforeChange(this, 2, this.file_name, (entry, old) -> entry.file_name = old);
    this.file_name = fileName;
    autoAddCurVersion();
    markFieldDirty(2);
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    if (java.util.Objects.deepEquals(this.content, content)) { return; }
    beforeChange(this, 3, this.content, (entry, old) -> entry.content = old);
    this.content = content;
    autoAddCurVersion();
    markFieldDirty(3);
  }

  public String getContentMd5() {
    return content_md5;
  }

  public void setContentMd5(String contentMd5) {
    if (java.util.Objects.deepEquals(this.content_md5, contentMd5)) { return; }
    beforeChange(this, 4, this.content_md5, (entry, old) -> entry.content_md5 = old);
    this.content_md5 = contentMd5;
    autoAddCurVersion();
    markFieldDirty(4);
  }

  public Integer getFileSize() {
    return file_size;
  }

  public void setFileSize(Integer fileSize) {
    if (java.util.Objects.deepEquals(this.file_size, fileSize)) { return; }
    beforeChange(this, 5, this.file_size, (entry, old) -> entry.file_size = old);
    this.file_size = fileSize;
    autoAddCurVersion();
    markFieldDirty(5);
  }

  public LocalDateTime getCreateTime() {
    return create_time;
  }

  public void setCreateTime(LocalDateTime createTime) {
    if (java.util.Objects.deepEquals(this.create_time, createTime)) { return; }
    beforeChange(this, 6, this.create_time, (entry, old) -> entry.create_time = old);
    this.create_time = createTime;
    autoAddCurVersion();
    markFieldDirty(6);
  }

  public LocalDateTime getUpdateTime() {
    return update_time;
  }

  public void setUpdateTime(LocalDateTime updateTime) {
    if (java.util.Objects.deepEquals(this.update_time, updateTime)) { return; }
    beforeChange(this, 7, this.update_time, (entry, old) -> entry.update_time = old);
    this.update_time = updateTime;
    autoAddCurVersion();
    markFieldDirty(7);
  }
}
