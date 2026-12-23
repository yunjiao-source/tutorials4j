package tutorials4j.toolkit.data.domain;

import java.io.Serializable;
import lombok.Data;

/**
 * 仅包含主键的视图对象基类。
 *
 * @param <ID> 主键类型
 * @author Yun Jiao
 */
@Data
public class BaseIdVO<ID extends Serializable> {
  private ID id;
}
