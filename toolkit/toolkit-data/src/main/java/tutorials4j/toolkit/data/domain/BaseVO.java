package tutorials4j.toolkit.data.domain;

import java.io.Serializable;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 视图对象基类，在主键之外补充创建与最后修改的审计信息。
 *
 * @param <ID> 主键类型
 * @author Yun Jiao
 */
@Getter
@Setter
@ToString(callSuper = true)
public class BaseVO<ID extends Serializable> extends BaseIdVO<ID> {
  private Instant createdDate;
  private String createdBy;

  private Instant lastModifiedDate;
  private String lastModifiedBy;
}
