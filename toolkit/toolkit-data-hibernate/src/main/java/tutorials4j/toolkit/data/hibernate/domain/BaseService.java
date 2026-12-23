package tutorials4j.toolkit.data.hibernate.domain;

import java.io.Serializable;
import tutorials4j.toolkit.data.domain.Entity;

/**
 * 通用实体服务接口，提供实体的读写操作。
 *
 * <p>继承 {@link WriteableService}，同时具备读取与写入能力；实现类只需提供底层 Repository。
 *
 * @param <E> 实体类型
 * @param <ID> 主键类型
 * @author YunJiao Yang
 */
public interface BaseService<E extends Entity, ID extends Serializable>
    extends WriteableService<E, ID> {}
