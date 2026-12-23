package tutorials4j.feature.upms.repository;

import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 菜单数据仓储，提供菜单实体的基础数据访问能力。
 *
 * @author YunJiao Yang
 */
public interface MenuRepository extends BaseRepository<MenuEntity, String> {}
