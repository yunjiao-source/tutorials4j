package tutorials4j.feature.oss.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.time.Instant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.oss.entity.FileDetailEntity;

/**
 * 对象存储文件详情的 JPA {@link org.springframework.data.jpa.domain.Specification} 构造工具，为动态查询提供各类筛选条件。
 *
 * @author Yun Jiao
 */
public class FileDetailSpecification {

  /**
   * 构造文件名模糊匹配条件。
   *
   * @param filename 文件名关键字；为空时返回不限制条件的 Specification
   * @return 文件名模糊匹配条件
   */
  public static Specification<FileDetailEntity> filenameLike(String filename) {
    return (root, query, cb) ->
        StringUtils.isBlank(filename) ? null : cb.like(root.get("filename"), like(filename));
  }

  /**
   * 构造存储平台精确匹配条件。
   *
   * @param platform 存储平台标识；为空时返回不限制条件的 Specification
   * @return 存储平台匹配条件
   */
  public static Specification<FileDetailEntity> platformEqual(String platform) {
    return (root, query, cb) ->
        StringUtils.isBlank(platform) ? null : cb.equal(root.get("platform"), platform);
  }

  /**
   * 构造所属对象 ID 精确匹配条件。
   *
   * @param objectId 所属对象 ID；为空时返回不限制条件的 Specification
   * @return 所属对象 ID 匹配条件
   */
  public static Specification<FileDetailEntity> objectIdEqual(String objectId) {
    return (root, query, cb) ->
        StringUtils.isBlank(objectId) ? null : cb.equal(root.get("objectId"), objectId);
  }

  /**
   * 构造所属对象类型精确匹配条件。
   *
   * @param objectType 所属对象类型；为空时返回不限制条件的 Specification
   * @return 所属对象类型匹配条件
   */
  public static Specification<FileDetailEntity> objectTypeEqual(String objectType) {
    return (root, query, cb) ->
        StringUtils.isBlank(objectType) ? null : cb.equal(root.get("objectType"), objectType);
  }

  /**
   * 构造创建时间起始条件。
   *
   * @param createTimeBegin 创建时间下限；为空时返回不限制条件的 Specification
   * @return 创建时间下限条件
   */
  public static Specification<FileDetailEntity> createTimeBegin(Instant createTimeBegin) {
    return (root, query, cb) ->
        createTimeBegin == null
            ? null
            : cb.greaterThanOrEqualTo(root.get("createTime"), createTimeBegin);
  }

  /**
   * 构造创建时间结束条件。
   *
   * @param createTimeEnd 创建时间界限；为空时返回不限制条件的 Specification
   * @return 创建时间条件
   */
  public static Specification<FileDetailEntity> createTimeEnd(Instant createTimeEnd) {
    return (root, query, cb) ->
        createTimeEnd == null
            ? null
            : cb.greaterThanOrEqualTo(root.get("createTime"), createTimeEnd);
  }
}
