package tutorials4j.feature.oss.service;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 对象存储文件详情分页查询条件，封装文件名、存储平台、所属对象及创建时间范围等筛选字段。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDetailQuery extends BaseQuery<FileDetailEntity> {
  /** 文件名关键字。 */
  private String filename;

  /** 存储平台标识。 */
  private String platform;

  /** 文件所属对象 ID。 */
  private String objectId;

  /** 文件所属对象类型。 */
  private String objectType;

  /** 创建时间起始（含）。 */
  private Instant createTimeBegin;

  /** 创建时间结束。 */
  private Instant createTimeEnd;

  @Override
  protected void addSpec() {}
}
