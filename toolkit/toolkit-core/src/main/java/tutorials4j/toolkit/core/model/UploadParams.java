package tutorials4j.toolkit.core.model;

import lombok.Data;

/**
 * 上传参数。
 *
 * <p>描述文件上传时的平台、业务对象、保存文件名以及图片缩略图等参数， 提供链式构建器与表示空参数的单例 {@link #NOOP}。
 *
 * @author Yun Jiao
 */
@Data
public class UploadParams {
  /** 空上传参数单例 */
  public static final UploadParams NOOP = UploadParams.builder().build();

  /** 所属平台 */
  private String platform;

  /** 关联业务对象 ID */
  private String objectId;

  /** 关联业务对象类型 */
  private String objectType;

  /** 保存文件名 */
  private String saveFilename;

  /** 是否为图片类型 */
  private Boolean isImageType;

  /** 缩略图宽度 */
  private Integer thWidth;

  /** 缩略图高度 */
  private Integer thHeight;

  /** 无参构造 */
  public UploadParams() {}

  /**
   * 使用构建器构造上传参数。
   *
   * @param builder 上传参数构建器
   */
  private UploadParams(Builder builder) {
    this.platform = builder.platform;
    this.objectId = builder.objectId;
    this.objectType = builder.objectType;
    this.saveFilename = builder.saveFilename;
    this.isImageType = builder.isImageType;
    this.thWidth = builder.thWidth;
    this.thHeight = builder.thHeight;
  }

  /**
   * 创建上传参数构建器。
   *
   * @return 上传参数构建器
   */
  public static Builder builder() {
    return new Builder();
  }

  /** 上传参数构建器。 */
  public static class Builder {
    private String platform;
    private String objectId;
    private String objectType;
    private String saveFilename;
    private Boolean isImageType;
    private Integer thWidth;
    private Integer thHeight;

    /**
     * 设置所属平台。
     *
     * @param platform 所属平台
     * @return 当前构建器
     */
    public Builder platform(String platform) {
      this.platform = platform;
      return this;
    }

    /**
     * 设置关联业务对象 ID。
     *
     * @param objectId 业务对象 ID
     * @return 当前构建器
     */
    public Builder objectId(String objectId) {
      this.objectId = objectId;
      return this;
    }

    /**
     * 设置关联业务对象类型。
     *
     * @param objectType 业务对象类型
     * @return 当前构建器
     */
    public Builder objectType(String objectType) {
      this.objectType = objectType;
      return this;
    }

    /**
     * 设置保存文件名。
     *
     * @param saveFilename 保存文件名
     * @return 当前构建器
     */
    public Builder saveFilename(String saveFilename) {
      this.saveFilename = saveFilename;
      return this;
    }

    /**
     * 设置是否为图片类型；为图片时默认缩略图尺寸为 200x150。
     *
     * @param isImageType 是否为图片类型
     * @return 当前构建器
     */
    public Builder isImageType(Boolean isImageType) {
      this.isImageType = isImageType;
      if (this.isImageType) {
        this.thWidth = 200;
        this.thHeight = 150;
      }
      return this;
    }

    /**
     * 设置缩略图宽度。
     *
     * @param thWidth 缩略图宽度
     * @return 当前构建器
     */
    public Builder thWidth(Integer thWidth) {
      this.thWidth = thWidth;
      return this;
    }

    /**
     * 设置缩略图高度。
     *
     * @param thHeight 缩略图高度
     * @return 当前构建器
     */
    public Builder thHeight(Integer thHeight) {
      this.thHeight = thHeight;
      return this;
    }

    /**
     * 构建上传参数。
     *
     * @return 上传参数
     */
    public UploadParams build() {
      return new UploadParams(this);
    }
  }
}
