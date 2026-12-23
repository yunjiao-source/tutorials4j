package tutorials4j.toolkit.data.hibernate.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.Assert;
import tutorials4j.toolkit.core.constant.DefaultConsts;

/**
 * JPA {@link Specification} 查询条件基类。
 *
 * <p>子类在 {@link #addSpec()} 中追加查询条件；构建时所有条件通过 {@code AND} 组合，并可限制最多返回记录数。
 *
 * @param <T> 实体类型
 * @author Yun Jiao
 */
public abstract class BaseQuery<T> {
  @Getter private int maxQueryLimit = DefaultConsts.MAX_JPA_FIND_COUNT_BY_QUERY;

  /** 查询条件列表，由 {@link #addSpec()} 及各重载方法追加。 */
  protected final List<Specification<T>> specList = new ArrayList<>();

  /** 追加子类定义的查询条件，由 {@link #buildSpecification()} 在构建时调用。 */
  protected abstract void addSpec();

  /**
   * 设置单次查询返回的最大记录数。
   *
   * @param limit 最大记录数，必须大于 0
   * @return 当前查询对象，便于链式调用
   * @throws IllegalArgumentException 当 {@code limit} 不大于 0 时抛出
   */
  public BaseQuery<T> queryLimit(int limit) {
    Assert.isTrue(limit > 0, "limit must be greater than zero");
    maxQueryLimit = limit;
    return this;
  }

  /**
   * 取消查询记录数限制。
   *
   * @return 当前查询对象，便于链式调用
   */
  public BaseQuery<T> noQueryLimit() {
    maxQueryLimit = -1;
    return this;
  }

  /**
   * 添加查询条件。
   *
   * @param spec 查询条件
   * @return 当前查询对象，便于链式调用
   * @throws IllegalArgumentException 当 {@code spec} 为 {@code null} 时抛出
   */
  public BaseQuery<T> addSpec(Specification<T> spec) {
    Assert.notNull(spec, "spec must not be null");
    specList.add(spec);
    return this;
  }

  /**
   * 按条件添加查询条件，仅当条件为 {@code true} 时生效。
   *
   * @param condition 是否添加该条件
   * @param spec 查询条件
   * @return 当前查询对象，便于链式调用
   * @throws IllegalArgumentException 当条件为 {@code true} 且 {@code spec} 为 {@code null} 时抛出
   */
  public BaseQuery<T> addSpec(Boolean condition, Specification<T> spec) {
    if (condition == null || !condition) {
      return this;
    }

    Assert.notNull(spec, "spec must not be null");
    specList.add(spec);
    return this;
  }

  /**
   * 构建组合后的查询条件。
   *
   * <p>先调用 {@link #addSpec()} 收集子类条件，再将所有条件以 {@code AND} 组合；无有效条件时返回恒真条件。
   *
   * @return 组合后的查询条件
   */
  public Specification<T> buildSpecification() {
    addSpec();

    return specList.stream()
        .filter(Objects::nonNull)
        .reduce(Specification::and)
        .orElse((root, query, cb) -> cb.conjunction());
  }
}
