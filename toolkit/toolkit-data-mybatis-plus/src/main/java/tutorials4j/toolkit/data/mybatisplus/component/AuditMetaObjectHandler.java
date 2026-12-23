package tutorials4j.toolkit.data.mybatisplus.component;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import java.time.Instant;
import org.apache.ibatis.reflection.MetaObject;
import tutorials4j.toolkit.core.util.SecurityUtils;

/**
 * MyBatis-Plus 审计字段自动填充处理器。
 *
 * <p>插入时填充创建人、创建时间与最后修改时间，更新时填充最后修改人与最后修改时间；审计人取自 {@link SecurityUtils} 的当前登录账号。
 *
 * @author YunJiao Yang
 */
public class AuditMetaObjectHandler implements MetaObjectHandler {
  /**
   * 插入时填充创建人、创建时间与最后修改时间。
   *
   * @param metaObject 实体元对象
   */
  @Override
  public void insertFill(MetaObject metaObject) {
    this.strictInsertFill(metaObject, "createdBy", String.class, SecurityUtils.getAccount());
    this.strictInsertFill(metaObject, "createdDate", Instant.class, Instant.now());
    this.strictUpdateFill(metaObject, "lastModifiedDate", Instant.class, Instant.now());
  }

  /**
   * 更新时填充最后修改人与最后修改时间。
   *
   * @param metaObject 实体元对象
   */
  @Override
  public void updateFill(MetaObject metaObject) {
    this.strictInsertFill(metaObject, "lastModifiedBy", String.class, SecurityUtils.getAccount());
    this.strictUpdateFill(metaObject, "lastModifiedDate", Instant.class, Instant.now());
  }
}
