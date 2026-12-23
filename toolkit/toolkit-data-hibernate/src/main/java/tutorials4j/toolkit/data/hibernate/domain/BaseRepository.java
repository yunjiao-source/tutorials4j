package tutorials4j.toolkit.data.hibernate.domain;

import java.io.Serializable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;
import tutorials4j.toolkit.data.domain.Entity;

/**
 * 通用 JPA 仓储接口，聚合 Spring Data JPA 与自定义查询能力。
 *
 * <p>继承 {@link JpaRepository} 提供基础增删改查与分页能力，{@link JpaSpecificationExecutor} 提供基于 {@code
 * Specification} 的查询能力，并扩展 {@link QueryRepository} 支持按 {@link BaseQuery} 查询。
 *
 * @param <E> 实体类型
 * @param <ID> 主键类型
 * @author YunJiao Yang
 */
@NoRepositoryBean
public interface BaseRepository<E extends Entity, ID extends Serializable>
    extends JpaRepository<E, ID>, JpaSpecificationExecutor<E>, QueryRepository<E> {}
