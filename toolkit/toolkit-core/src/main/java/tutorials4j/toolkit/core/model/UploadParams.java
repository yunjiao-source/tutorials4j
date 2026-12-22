package tutorials4j.toolkit.core.model;

import lombok.Data;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Data
public class UploadParams {
  public static final UploadParams NOOP = UploadParams.builder().build();

  private String platform;
  private String objectId;
  private String objectType;
  private String saveFilename;
  private Boolean isImageType;
  private Integer thWidth;
  private Integer thHeight;

  public UploadParams() {}

  private UploadParams(Builder builder) {
    this.platform = builder.platform;
    this.objectId = builder.objectId;
    this.objectType = builder.objectType;
    this.saveFilename = builder.saveFilename;
    this.isImageType = builder.isImageType;
    this.thWidth = builder.thWidth;
    this.thHeight = builder.thHeight;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static class Builder {
    private String platform;
    private String objectId;
    private String objectType;
    private String saveFilename;
    private Boolean isImageType;
    private Integer thWidth;
    private Integer thHeight;

    public Builder platform(String platform) {
      this.platform = platform;
      return this;
    }

    public Builder objectId(String objectId) {
      this.objectId = objectId;
      return this;
    }

    public Builder objectType(String objectType) {
      this.objectType = objectType;
      return this;
    }

    public Builder saveFilename(String saveFilename) {
      this.saveFilename = saveFilename;
      return this;
    }

    public Builder isImageType(Boolean isImageType) {
      this.isImageType = isImageType;
      if (this.isImageType) {
        this.thWidth = 200;
        this.thHeight = 150;
      }
      return this;
    }

    public Builder thWidth(Integer thWidth) {
      this.thWidth = thWidth;
      return this;
    }

    public Builder thHeight(Integer thHeight) {
      this.thHeight = thHeight;
      return this;
    }

    public UploadParams build() {
      return new UploadParams(this);
    }
  }
}
