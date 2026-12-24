package tutorials4j.feature.oss.service;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(
    description =
        "对象存储文件详情分页查询条件，封装文件名关键字、存储平台、所属对象及创建时间范围等筛选字段。"
            + "当前 addSpec() 为空实现，这些字段尚未被组装为 JPA Specification，不会参与实际过滤。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDetailQuery extends BaseQuery<FileDetailEntity> {
  /** 文件名关键字。 */
  @Schema(description = "文件名关键字，用于对文件名进行模糊匹配。", example = "report")
  private String filename;

  /** 存储平台标识。 */
  @Schema(description = "存储平台标识，用于精确匹配。", example = "aliyun")
  private String platform;

  /** 文件所属对象 ID。 */
  @Schema(description = "文件所属对象 ID，用于精确匹配。", example = "10001")
  private String objectId;

  /** 文件所属对象类型。 */
  @Schema(description = "文件所属对象类型，用于精确匹配。", example = "user-avatar")
  private String objectType;

  /** 创建时间起始（含）。 */
  @Schema(description = "创建时间起始（含），使用 ISO-8601 时间戳。", example = "2025-01-01T00:00:00Z")
  private Instant createTimeBegin;

  /** 创建时间结束。 */
  @Schema(description = "创建时间结束，使用 ISO-8601 时间戳。", example = "2025-01-31T23:59:59Z")
  private Instant createTimeEnd;

  @Override
  protected void addSpec() {}
}
