package tutorials4j.feature.oss.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.time.Instant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.oss.entity.FileDetailEntity;

/**
 * TODO
 *
 * @author Yun Jiao
 */
public class FileDetailSpecification {

  public static Specification<FileDetailEntity> filenameLike(String filename) {
    return (root, query, cb) ->
        StringUtils.isBlank(filename) ? null : cb.like(root.get("filename"), like(filename));
  }

  public static Specification<FileDetailEntity> platformEqual(String platform) {
    return (root, query, cb) ->
        StringUtils.isBlank(platform) ? null : cb.equal(root.get("platform"), platform);
  }

  public static Specification<FileDetailEntity> objectIdEqual(String objectId) {
    return (root, query, cb) ->
        StringUtils.isBlank(objectId) ? null : cb.equal(root.get("objectId"), objectId);
  }

  public static Specification<FileDetailEntity> objectTypeEqual(String objectType) {
    return (root, query, cb) ->
        StringUtils.isBlank(objectType) ? null : cb.equal(root.get("objectType"), objectType);
  }

  public static Specification<FileDetailEntity> createTimeBegin(Instant createTimeBegin) {
    return (root, query, cb) ->
        createTimeBegin == null
            ? null
            : cb.greaterThanOrEqualTo(root.get("createTime"), createTimeBegin);
  }

  public static Specification<FileDetailEntity> createTimeEnd(Instant createTimeEnd) {
    return (root, query, cb) ->
        createTimeEnd == null
            ? null
            : cb.greaterThanOrEqualTo(root.get("createTime"), createTimeEnd);
  }
}
