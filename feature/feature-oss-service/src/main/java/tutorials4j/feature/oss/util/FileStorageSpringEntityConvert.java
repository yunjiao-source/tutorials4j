package tutorials4j.feature.oss.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Dict;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.hash.HashInfo;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import tools.jackson.core.type.TypeReference;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.feature.oss.entity.FilePartDetailEntity;
import tutorials4j.toolkit.json.util.JacksonUtils;

/**
 * x-file-storage 文件模型与 OSS 持久化实体之间的转换工具。
 *
 * @author Yun Jiao
 */
public class FileStorageSpringEntityConvert {

  /**
   * 将文件信息转换为持久化实体，并将模型中的复杂属性序列化为 JSON 字符串。
   *
   * @param fileInfo 文件信息
   * @return 文件详情实体
   */
  public static FileDetailEntity convert(FileInfo fileInfo) {
    FileDetailEntity entity =
        BeanUtil.copyProperties(
            fileInfo,
            FileDetailEntity.class,
            "metadata",
            "userMetadata",
            "thMetadata",
            "thUserMetadata",
            "attr",
            "hashInfo");

    entity.setMetadata(valueToJson(fileInfo.getMetadata()));
    entity.setUserMetadata(valueToJson(fileInfo.getUserMetadata()));
    entity.setThMetadata(valueToJson(fileInfo.getThMetadata()));
    entity.setThUserMetadata(valueToJson(fileInfo.getThUserMetadata()));
    entity.setAttr(valueToJson(fileInfo.getAttr()));
    entity.setHashInfo(valueToJson(fileInfo.getHashInfo()));
    return entity;
  }

  /**
   * 将文件详情实体转换为文件信息，并将 JSON 字符串反序列化为模型属性。
   *
   * @param entity 文件详情实体
   * @return 文件信息
   */
  public static FileInfo convert(FileDetailEntity entity) {
    FileInfo info =
        BeanUtil.copyProperties(
            entity,
            FileInfo.class,
            "metadata",
            "userMetadata",
            "thMetadata",
            "thUserMetadata",
            "attr",
            "hashInfo");

    info.setMetadata(jsonToMetadata(entity.getMetadata()));
    info.setUserMetadata(jsonToMetadata(entity.getUserMetadata()));
    info.setThMetadata(jsonToMetadata(entity.getThMetadata()));
    info.setThUserMetadata(jsonToMetadata(entity.getThUserMetadata()));
    info.setAttr(jsonToDict(entity.getAttr()));
    info.setHashInfo(jsonToHashInfo(entity.getHashInfo()));
    return info;
  }

  /**
   * 将分片信息转换为持久化实体，并将分片哈希信息序列化为 JSON 字符串。
   *
   * @param filePartInfo 分片信息
   * @return 分片详情实体
   */
  public static FilePartDetailEntity convert(FilePartInfo filePartInfo) {
    FilePartDetailEntity entity =
        BeanUtil.copyProperties(filePartInfo, FilePartDetailEntity.class, "hashInfo");
    entity.setHashInfo(valueToJson(filePartInfo.getHashInfo()));
    return entity;
  }

  /**
   * 将分片详情实体转换为分片信息，并将分片哈希信息反序列化为模型属性。
   *
   * @param entity 分片详情实体
   * @return 分片信息
   */
  public static FilePartInfo convert(FilePartDetailEntity entity) {
    FilePartInfo info = BeanUtil.copyProperties(entity, FilePartInfo.class, "hashInfo");
    info.setHashInfo(jsonToHashInfo(entity.getHashInfo()));
    return info;
  }

  private static String valueToJson(Object o) {
    if (o == null) {
      return null;
    }
    return JacksonUtils.instance.toJson(o);
  }

  private static Map<String, String> jsonToMetadata(String json) {
    if (StringUtils.isBlank(json)) return null;
    return JacksonUtils.instance.toObject(json, new TypeReference<Map<String, String>>() {});
  }

  private static Dict jsonToDict(String json) {
    if (StringUtils.isBlank(json)) return null;
    return JacksonUtils.instance.toObject(json, Dict.class);
  }

  private static HashInfo jsonToHashInfo(String json) {
    if (StringUtils.isBlank(json)) return null;
    return JacksonUtils.instance.toObject(json, HashInfo.class);
  }
}
