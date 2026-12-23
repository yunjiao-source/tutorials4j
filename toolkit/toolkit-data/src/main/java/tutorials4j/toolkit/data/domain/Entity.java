package tutorials4j.toolkit.data.domain;

import java.io.Serializable;

/**
 * 实体标记接口，标识可参与数据持久化的领域对象。
 *
 * <p>实现类需可序列化，通常由具体的实体基类实现主键、版本与审计等通用能力。
 *
 * @author YunJiao Yang
 */
public interface Entity extends Serializable {}
