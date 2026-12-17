package tutorials4j.feature.oss.model;

import lombok.Builder;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Builder
public record UploadParams(
    String platform,
    String objectId,
    String objectType,
    String saveFilename,
    Boolean isImageType) {}
