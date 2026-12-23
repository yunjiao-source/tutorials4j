package tutorials4j.feature.oss.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tutorials4j.toolkit.data.hibernate.domain.BaseEntity;

/**
 * 对象存储文件详情实体，映射 {@code oss_file_detail} 表，保存上传文件及其缩略图的元数据。
 *
 * @author Yun Jiao
 */
@Data
@Entity
@Table(name = "oss_file_detail")
@EqualsAndHashCode(callSuper = false)
public class FileDetailEntity extends BaseEntity<String> {

  /** 文件访问地址（URL） */
  @Column(nullable = false)
  private String url;

  /** 文件大小（字节） */
  @Column private Long size;

  /** 存储时的文件名 */
  @Column private String filename;

  /** 原始上传文件名 */
  @Column private String originalFilename;

  /** 基础存储路径（如bucket下的目录） */
  @Column private String basePath;

  /** 存储路径（相对basePath） */
  @Column private String path;

  /** 文件扩展名（不含点） */
  @Column private String ext;

  /** MIME类型 */
  @Column private String contentType;

  /** 存储平台标识（如aliyun、qiniu等） */
  @Column private String platform;

  /** 缩略图访问地址 */
  @Column private String thUrl;

  /** 缩略图文件名 */
  @Column private String thFilename;

  /** 缩略图大小（字节） */
  @Column private Long thSize;

  /** 缩略图MIME类型 */
  @Column private String thContentType;

  /** 文件所属对象ID（如用户ID、订单ID等） */
  @Column private String objectId;

  /** 文件所属对象类型（如用户头像、评价图片等） */
  @Column private String objectType;

  /** 文件元数据（JSON格式） */
  @Column(columnDefinition = "text")
  private String metadata;

  /** 用户自定义元数据（JSON格式） */
  @Column(columnDefinition = "text")
  private String userMetadata;

  /** 缩略图元数据（JSON格式） */
  @Column(columnDefinition = "text")
  private String thMetadata;

  /** 缩略图用户自定义元数据（JSON格式） */
  @Column(columnDefinition = "text")
  private String thUserMetadata;

  /** 附加属性（扩展字段，JSON格式） */
  @Column(columnDefinition = "text")
  private String attr;

  /** 文件访问控制列表（ACL） */
  @Column private String fileAcl;

  /** 缩略图ACL */
  @Column private String thFileAcl;

  /** 哈希信息（如MD5、SHA1等，JSON格式） */
  @Column(columnDefinition = "text")
  private String hashInfo;

  /** 上传ID（用于手动分片上传场景） */
  @Column private String uploadId;

  /** 上传状态：1-初始化完成，2-上传完成（手动分片上传使用） */
  @Column private Integer uploadStatus;

  /** 创建时间 */
  @Column private Instant createTime;
}
