package tutorials4j.feature.oss.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tutorials4j.toolkit.data.hibernate.domain.BaseIdEntity;

/**
 * 对象存储文件分片详情实体，映射 {@code oss_file_part_detail} 表，记录分片上传过程中每个分片的信息。
 *
 * @author Yun Jiao
 */
@Data
@Entity
@Table(name = "oss_file_part_detail")
@EqualsAndHashCode(callSuper = false)
public class FilePartDetailEntity extends BaseIdEntity<String> {

  /** 存储平台 */
  @Column private String platform;

  /** 关联的上传ID */
  @Column private String uploadId;

  /** 分片的ETag，用于校验 */
  @Column private String eTag;

  /** 分片编号（通常1~10000） */
  @Column private Integer partNumber;

  /** 分片大小（字节） */
  @Column private Long partSize;

  /** 分片的哈希信息（JSON格式） */
  @Column(columnDefinition = "text")
  private String hashInfo;

  /** 创建时间 */
  @Column private Instant createTime;
}
