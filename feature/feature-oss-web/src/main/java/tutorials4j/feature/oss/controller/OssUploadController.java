package tutorials4j.feature.oss.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tutorials4j.feature.oss.exception.OssFeatureErrorCode;
import tutorials4j.feature.oss.model.UploadParams;
import tutorials4j.toolkit.oss.autoconfigure.OssProperties;
import tutorials4j.toolkit.oss.component.SimpleProgressListener;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Slf4j
@RestController
@RequestMapping("/oss/upload")
@RequiredArgsConstructor
public class OssUploadController {
  private final FileStorageService fileStorageService;
  private final OssProperties properties;

  @PostMapping("/single")
  public FileInfo upload(MultipartFile file, @ModelAttribute UploadParams params) {

    // 构建上传请求，设置路径（随机生成目录）、平台、对象关联、保存文件名、进度监听
    FileInfo fileInfo =
        fileStorageService
            .of(file)
            .setPath(properties.getRandomFolder().randomPath("/")) // 随机生成目录
            .setPlatform(StringUtils.isNotBlank(params.platform()), params.platform())
            .setObjectId(StringUtils.isNotBlank(params.objectId()), params.objectId())
            .setObjectType(StringUtils.isNotBlank(params.objectType()), params.objectType())
            .setSaveFilename(StringUtils.isNotBlank(params.saveFilename()), params.saveFilename())
            .setProgressListener(log.isDebugEnabled(), SimpleProgressListener.uploadListener())
            .thumbnail(
                Boolean.TRUE.equals(params.isImageType()),
                th -> th.size(200, 200)) // 图片类型生成200x200缩略图
            .upload();

    assertFile(fileInfo);
    return fileInfo;
  }

  /**
   * 校验文件上传结果，若失败则抛出异常。
   *
   * @param fileInfo 上传结果
   */
  private void assertFile(FileInfo fileInfo) {
    if (fileInfo == null) {
      throw OssFeatureErrorCode.FILE_UPLOAD_OSS_FAIL.throwed();
    }
  }
}
