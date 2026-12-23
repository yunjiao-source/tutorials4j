package tutorials4j.toolkit.oss.component;

import java.nio.charset.StandardCharsets;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;
import tutorials4j.toolkit.core.model.UploadParams;
import tutorials4j.toolkit.oss.OssErrorCode;
import tutorials4j.toolkit.oss.autoconfigure.OssProperties;

/**
 * OSS 文件上传组件，基于 {@link FileStorageService} 完成文件上传并返回文件信息。
 *
 * @author Yun Jiao
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OssComponent {
  @Getter private final FileStorageService fileStorageService;
  private final OssProperties properties;

  /**
   * 使用默认上传参数上传文件。
   *
   * @param file 待上传文件
   * @return 上传后的文件信息
   * @throws IllegalArgumentException 文件为 {@code null} 时
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 上传失败时
   */
  public FileInfo upload(MultipartFile file) {
    return upload(file, UploadParams.NOOP);
  }

  /**
   * 按指定上传参数上传文件，并在需要时生成图片缩略图。
   *
   * @param file 待上传文件
   * @param uploadParams 上传参数
   * @return 上传后的文件信息
   * @throws IllegalArgumentException 文件或上传参数为 {@code null} 时
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 上传失败时
   */
  public FileInfo upload(MultipartFile file, UploadParams uploadParams) {
    Assert.notNull(file, "file must not be null");
    Assert.notNull(uploadParams, "uploadParams must not be null");

    // 构建上传请求，设置路径（随机生成目录）、平台、对象关联、保存文件名、进度监听
    FileInfo fileInfo =
        fileStorageService
            .of(file)
            .setPath(properties.getRandomFolder().randomPath("/")) // 随机生成目录
            .setPlatform(
                StringUtils.isNotBlank(uploadParams.getPlatform()), uploadParams.getPlatform())
            .setObjectId(
                StringUtils.isNotBlank(uploadParams.getObjectId()), uploadParams.getObjectId())
            .setObjectType(
                StringUtils.isNotBlank(uploadParams.getObjectType()), uploadParams.getObjectType())
            .setSaveFilename(
                StringUtils.isNotBlank(uploadParams.getSaveFilename()),
                uploadParams.getSaveFilename())
            .setProgressListener(log.isDebugEnabled(), SimpleProgressListener.uploadListener())
            .thumbnail(
                Boolean.TRUE.equals(uploadParams.getIsImageType()),
                th ->
                    th.size(
                        uploadParams.getThWidth(), uploadParams.getThHeight())) // 图片类型生成200x200缩略图
            .upload();

    assertFile(fileInfo);
    return fileInfo;
  }

  public ResponseEntity<?> download(FileInfo fileInfo, boolean preview) {
    Assert.notNull(fileInfo, "fileInfo must not be null");

    byte[] data =
        fileStorageService
            .download(fileInfo)
            .setProgressListener(log.isDebugEnabled(), SimpleProgressListener.downloadListener())
            .bytes();

    // 4. 设置响应头
    HttpHeaders headers = new HttpHeaders();
    MediaType mediaType = MediaType.parseMediaType(fileInfo.getContentType());
    MediaType utf8MediaType = new MediaType(mediaType, StandardCharsets.UTF_8);
    headers.setContentType(utf8MediaType);

    String filename = fileInfo.getOriginalFilename();
    ContentDisposition disposition;
    if (preview) {
      // 预览模式：inline，浏览器尝试直接渲染
      disposition =
          ContentDisposition.builder("inline").filename(filename, StandardCharsets.UTF_8).build();
    } else {
      // 下载模式：attachment，强制下载
      disposition =
          ContentDisposition.builder("attachment")
              .filename(filename, StandardCharsets.UTF_8)
              .build();
    }
    headers.setContentDisposition(disposition);

    return ResponseEntity.ok().headers(headers).body(data);
  }

  private void assertFile(FileInfo fileInfo) {
    if (fileInfo == null) {
      throw OssErrorCode.FILE_UPLOAD_OSS_FAIL.throwed();
    }
  }
}
