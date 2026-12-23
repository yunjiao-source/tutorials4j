package tutorials4j.toolkit.data.hibernate.support;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;
import tutorials4j.toolkit.core.constant.SymbolConsts;

/**
 * 为物理列名统一追加下划线后缀的命名策略。
 *
 * <p>在默认蛇形命名策略（{@link PhysicalNamingStrategySnakeCaseImpl}）的基础上，仅对物理列名追加下划线后缀，其余标识符保持默认行为。
 *
 * @author Yun Jiao
 */
public class SuffixUnderscoreNamingStrategy implements PhysicalNamingStrategy {
  // 持有默认策略，保留 Spring Boot 原有的驼峰转下划线等行为
  private final PhysicalNamingStrategySnakeCaseImpl delegate =
      new PhysicalNamingStrategySnakeCaseImpl();

  /**
   * 转换物理目录名，委托给默认蛇形命名策略处理。
   *
   * @param name 逻辑名称
   * @param context JDBC 环境
   * @return 物理目录名
   */
  @Override
  public Identifier toPhysicalCatalogName(Identifier name, JdbcEnvironment context) {
    return delegate.toPhysicalCatalogName(name, context);
  }

  /**
   * 转换物理模式名，委托给默认蛇形命名策略处理。
   *
   * @param name 逻辑名称
   * @param context JDBC 环境
   * @return 物理模式名
   */
  @Override
  public Identifier toPhysicalSchemaName(Identifier name, JdbcEnvironment context) {
    return delegate.toPhysicalSchemaName(name, context);
  }

  /**
   * 转换物理表名，委托给默认蛇形命名策略处理。
   *
   * @param name 逻辑名称
   * @param context JDBC 环境
   * @return 物理表名
   */
  @Override
  public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
    return delegate.toPhysicalTableName(name, context);
  }

  /**
   * 转换物理序列名，委托给默认蛇形命名策略处理。
   *
   * @param name 逻辑名称
   * @param context JDBC 环境
   * @return 物理序列名
   */
  @Override
  public Identifier toPhysicalSequenceName(Identifier name, JdbcEnvironment context) {
    return delegate.toPhysicalSequenceName(name, context);
  }

  /**
   * 转换物理列名：先按默认蛇形命名策略转换，再追加下划线后缀。
   *
   * @param name 逻辑名称
   * @param context JDBC 环境
   * @return 追加下划线后的物理列名
   */
  @Override
  public Identifier toPhysicalColumnName(Identifier name, JdbcEnvironment context) {
    Identifier defaultName = delegate.toPhysicalColumnName(name, context);
    return Identifier.toIdentifier(defaultName.getText() + SymbolConsts.UNDERLINE);
  }
}
