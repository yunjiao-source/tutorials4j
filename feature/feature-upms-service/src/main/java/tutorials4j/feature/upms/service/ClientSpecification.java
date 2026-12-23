package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 客户端实体 Specification 工厂，提供客户端标识、名称、主体标识及各开关状态等查询条件。
 *
 * @author YunJiao Yang
 */
public class ClientSpecification {
  /**
   * 按客户端名称模糊匹配。
   *
   * @param clientName 客户端名称
   * @return 查询条件
   */
  public static Specification<ClientEntity> clientNameLike(String clientName) {
    return (root, query, cb) ->
        StringUtils.isBlank(clientName) ? null : cb.like(root.get("clientName"), like(clientName));
  }

  /**
   * 按客户端标识精确匹配。
   *
   * @param clientId 客户端标识
   * @return 查询条件
   */
  public static Specification<ClientEntity> clientIdEqual(String clientId) {
    return (root, query, cb) ->
        StringUtils.isBlank(clientId) ? null : cb.equal(root.get("clientId"), clientId);
  }

  /**
   * 按主体标识精确匹配。
   *
   * @param subjectId 主体标识
   * @return 查询条件
   */
  public static Specification<ClientEntity> subjectIdEqual(String subjectId) {
    return (root, query, cb) ->
        StringUtils.isBlank(subjectId) ? null : cb.equal(root.get("subjectId"), subjectId);
  }

  /**
   * 按是否使用新刷新令牌标识精确匹配。
   *
   * @param isNewRefresh 是否使用新刷新令牌
   * @return 查询条件
   */
  public static Specification<ClientEntity> isNewRefreshEqual(YesNoEnum isNewRefresh) {
    return (root, query, cb) ->
        isNewRefresh == null ? null : cb.equal(root.get("isNewRefresh"), isNewRefresh);
  }

  /**
   * 按是否自动确认标识精确匹配。
   *
   * @param isAutoConfirm 是否自动确认
   * @return 查询条件
   */
  public static Specification<ClientEntity> isAutoConfirmEqual(YesNoEnum isAutoConfirm) {
    return (root, query, cb) ->
        isAutoConfirm == null ? null : cb.equal(root.get("isAutoConfirm"), isAutoConfirm);
  }

  /**
   * 按启用状态精确匹配客户端。
   *
   * @param enabled 启用状态
   * @return 查询条件
   */
  public static Specification<ClientEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }

  /**
   * 按保留标识精确匹配客户端。
   *
   * @param reserved 保留标识
   * @return 查询条件
   */
  public static Specification<ClientEntity> reservedEqual(YesNoEnum reserved) {
    return (root, query, cb) -> reserved == null ? null : cb.equal(root.get("reserved"), reserved);
  }
}
