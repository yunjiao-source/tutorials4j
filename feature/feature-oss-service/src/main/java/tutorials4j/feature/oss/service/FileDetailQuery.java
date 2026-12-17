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
 * TODO
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDetailQuery extends BaseQuery<FileDetailEntity> {
  private String filename;
  private String platform;
  private String objectId;
  private String objectType;
  private Instant createTimeBegin;
  private Instant createTimeEnd;

  @Override
  protected void addSpec() {}
}
